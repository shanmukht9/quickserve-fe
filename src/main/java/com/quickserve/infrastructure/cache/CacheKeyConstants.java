package com.quickserve.infrastructure.cache;

/**
 * Single source of truth for all Redis key patterns.
 * Always use these constants — never hardcode key strings elsewhere.
 */
public final class CacheKeyConstants {

    private CacheKeyConstants() {}

    /** Skeleton key: section ids, banner ids, most_booked ids. No prices. TTL: 24h */
    public static final String HOMEPAGE_KEY = "homepage:%s";

    /** Per-offering enrichment data. TTL: 30 min */
    public static final String OFFERING_KEY = "offering:%s";

    /** Full category → subcategory hierarchy. ACTIVE entries only. TTL: 24h */
    public static final String CATEGORY_TREE_KEY = "category_tree";

    /** Full banner objects for a city. TTL: 24h */
    public static final String BANNERS_KEY = "banners:%s";

    /** Raw section config for a city. Used for rebuild only. TTL: 24h */
    public static final String SECTIONS_KEY = "sections:%s";

    /** All offerings for a subcategory. TTL: 30 min */
    public static final String SUBCAT_OFFERINGS_KEY = "subcat:%s:offerings";

    /**
     * Distributed build lock. Prevents thundering herd on homepage:{city} miss.
     * Set with SETNX. TTL: 60s (auto-release on crash).
     */
    public static final String BUILD_LOCK_KEY = "build_lock:%s";

    // ── TTLs in seconds ───────────────────────────────────────────────────────

    public static final long HOMEPAGE_TTL_SECONDS       = 24 * 60 * 60;   // 24 hours
    public static final long OFFERING_TTL_SECONDS       = 30 * 60;        // 30 minutes
    public static final long CATEGORY_TREE_TTL_SECONDS  = 24 * 60 * 60;   // 24 hours
    public static final long BANNERS_TTL_SECONDS        = 24 * 60 * 60;   // 24 hours
    public static final long SECTIONS_TTL_SECONDS       = 24 * 60 * 60;   // 24 hours
    public static final long SUBCAT_OFFERINGS_TTL_SECONDS = 30 * 60;      // 30 minutes
    public static final long BUILD_LOCK_TTL_SECONDS     = 60;             // 60 seconds

    // ── Key builders ─────────────────────────────────────────────────────────

    public static String homepageKey(String city) {
        return String.format(HOMEPAGE_KEY, city.toLowerCase());
    }

    public static String offeringKey(String id) {
        return String.format(OFFERING_KEY, id);
    }
    public static String offeringCityKey(String city) {
        return "offerings:" + city.toLowerCase();
    }

    public static String bannersKey(String city) {
        return String.format(BANNERS_KEY, city.toLowerCase());
    }

    public static String sectionsKey(String city) {
        return String.format(SECTIONS_KEY, city.toLowerCase());
    }

    public static String subcatOfferingsKey(String subCategoryId) {
        return String.format(SUBCAT_OFFERINGS_KEY, subCategoryId);
    }

    public static String buildLockKey(String city) {
        return String.format(BUILD_LOCK_KEY, city.toLowerCase());
    }
}
