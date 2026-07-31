-- ============================================================
-- QuickServe Homepage — One-time DB migration script
-- Run this ONCE manually in MySQL Workbench or CLI:
--   mysql -u root -p quickserve < migration.sql
--
-- Safe to run multiple times — all statements use IF NOT EXISTS
-- or ADD COLUMN IF NOT EXISTS (MySQL 8+)
-- ============================================================

USE quickserve;

-- ============================================================
-- 1. ALTER existing tables — add new columns needed by homepage
--    IF NOT EXISTS guards prevent errors on re-run
-- ============================================================

-- service_offerings — add 6 new columns
ALTER TABLE service_offerings
    ADD COLUMN IF NOT EXISTS is_featured   TINYINT(1)     NOT NULL DEFAULT 0      COMMENT 'Pinned/featured offering flag',
    ADD COLUMN IF NOT EXISTS sort_order    INT            NOT NULL DEFAULT 0      COMMENT 'Display order within subcategory',
    ADD COLUMN IF NOT EXISTS rating_avg    DECIMAL(3,2)   NOT NULL DEFAULT 0.00   COMMENT 'Rolling 30-day average rating, updated nightly',
    ADD COLUMN IF NOT EXISTS booking_count INT            NOT NULL DEFAULT 0      COMMENT 'Rolling 30-day booking count, updated nightly',
    ADD COLUMN IF NOT EXISTS booking_label VARCHAR(50)    NULL                    COMMENT 'Human-readable label e.g. "2.3k bookings"',
    ADD COLUMN IF NOT EXISTS image_url     VARCHAR(255)   NULL                    COMMENT 'Hero image for the offering card';

-- service_categories — add sort_order
ALTER TABLE service_categories
    ADD COLUMN IF NOT EXISTS sort_order INT NOT NULL DEFAULT 0 COMMENT 'Display order in category grid';

-- service_sub_categories — add sort_order
ALTER TABLE service_sub_categories
    ADD COLUMN IF NOT EXISTS sort_order INT NOT NULL DEFAULT 0 COMMENT 'Display order within category';

-- ============================================================
-- 2. CREATE new tables — banners and sections (Velocity CMS)
-- ============================================================

CREATE TABLE IF NOT EXISTS sections (
    id            BINARY(16)                  NOT NULL,
    city          VARCHAR(100)                NOT NULL  COMMENT 'e.g. Bangalore, Mumbai',
    title         VARCHAR(255)                NOT NULL  COMMENT 'Section heading shown on homepage',
    subtitle      VARCHAR(255)                NULL      COMMENT 'Optional subheading',
    offering_ids  JSON                        NOT NULL  COMMENT 'Ordered array of offering UUIDs curated by admin',
    max_items     INT                         NOT NULL DEFAULT 10 COMMENT 'Cap on offerings shown in this section',
    display_order INT                         NOT NULL DEFAULT 0  COMMENT 'Section position on homepage',
    status        ENUM('ACTIVE','INACTIVE')   NOT NULL DEFAULT 'ACTIVE',
    created_at    DATETIME(6)                 NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6)                 NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX idx_sections_city_status (city, status, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS banners (
    id                   BINARY(16)               NOT NULL,
    city                 VARCHAR(100)             NOT NULL  COMMENT 'e.g. Bangalore, Mumbai',
    image_url            VARCHAR(255)             NOT NULL  COMMENT 'Banner image CDN URL',
    title                VARCHAR(255)             NULL,
    subtitle             VARCHAR(255)             NULL,
    cta_label            VARCHAR(100)             NULL      COMMENT 'Button text e.g. Book Now',
    navigate_type        ENUM('SUBCATEGORY','URL') NULL     COMMENT 'Where the banner tap navigates',
    navigate_value       VARCHAR(255)             NULL      COMMENT 'subcategory UUID or full URL',
    scroll_to_offering_id VARCHAR(255)            NULL      COMMENT 'Optional: scroll to specific offering after navigation',
    display_order        INT                      NOT NULL DEFAULT 0,
    status               ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at           DATETIME(6)              NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at           DATETIME(6)              NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX idx_banners_city_status (city, status, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 3. Verification — check everything landed correctly
-- ============================================================

SELECT 'service_offerings columns:' AS check_label;
SHOW COLUMNS FROM service_offerings;

SELECT 'service_categories columns:' AS check_label;
SHOW COLUMNS FROM service_categories;

SELECT 'service_sub_categories columns:' AS check_label;
SHOW COLUMNS FROM service_sub_categories;

SELECT 'sections columns:' AS check_label;
SHOW COLUMNS FROM sections;

SELECT 'banners columns:' AS check_label;
SHOW COLUMNS FROM banners;

SELECT 'Migration complete.' AS result;
