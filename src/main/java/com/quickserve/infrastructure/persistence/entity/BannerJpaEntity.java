package com.quickserve.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * JPA entity for the 'banners' table (managed by Velocity CMS).
 */
@Entity
@Table(name = "banners")
public class BannerJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "BINARY(16)", nullable = false)
    private String id;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "image_url", nullable = false, length = 255)
    private String imageUrl;

    @Column(name = "title", length = 255)
    private String title;

    @Column(name = "subtitle", length = 255)
    private String subtitle;

    @Column(name = "cta_label", length = 100)
    private String ctaLabel;

    /**
     * Navigation type: SUBCATEGORY or URL
     */
    @Column(name = "navigate_type", length = 20)
    private String navigateType;

    /**
     * subcategory_id UUID or full URL depending on navigate_type
     */
    @Column(name = "navigate_value", length = 255)
    private String navigateValue;

    /**
     * Optional: scroll to a specific offering after navigation
     */
    @Column(name = "scroll_to_offering_id", length = 255)
    private String scrollToOfferingId;

    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

    public String getCtaLabel() { return ctaLabel; }
    public void setCtaLabel(String ctaLabel) { this.ctaLabel = ctaLabel; }

    public String getNavigateType() { return navigateType; }
    public void setNavigateType(String navigateType) { this.navigateType = navigateType; }

    public String getNavigateValue() { return navigateValue; }
    public void setNavigateValue(String navigateValue) { this.navigateValue = navigateValue; }

    public String getScrollToOfferingId() { return scrollToOfferingId; }
    public void setScrollToOfferingId(String scrollToOfferingId) { this.scrollToOfferingId = scrollToOfferingId; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
