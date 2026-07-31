package com.quickserve.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * JPA entity for the 'service_offerings' table.
 * Shared DB with Velocity (catalogue-service) — read-only from homepage perspective.
 *
 * Existing columns in your DB:
 *   id, sub_category_id, name, description, extras, offering_content,
 *   status, created_at, updated_at
 *
 * New columns added by ddl-auto:update (homepage needs them for enrichment):
 *   is_featured, sort_order, rating_avg, booking_count, booking_label, image_url
 */
@Entity
@Table(name = "service_offerings")
public class ServiceOfferingJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "BINARY(16)", nullable = false)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_category_id", nullable = false)
    private ServiceSubCategoryJpaEntity subCategory;

    // ── Existing columns ──────────────────────────────────────────────────────

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "extras", columnDefinition = "JSON")
    private String extras;

    @Column(name = "offering_content", columnDefinition = "JSON")
    private String offeringContent;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── New columns — added by Hibernate ddl-auto:update ─────────────────────

    @Column(name = "is_featured", nullable = false)
    private boolean featured = false;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder = 0;

    @Column(name = "rating_avg", precision = 3, scale = 2)
    private BigDecimal ratingAvg = BigDecimal.ZERO;

    @Column(name = "booking_count")
    private int bookingCount = 0;

    @Column(name = "booking_label", length = 50)
    private String bookingLabel;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public ServiceSubCategoryJpaEntity getSubCategory() { return subCategory; }
    public void setSubCategory(ServiceSubCategoryJpaEntity subCategory) { this.subCategory = subCategory; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getExtras() { return extras; }
    public void setExtras(String extras) { this.extras = extras; }

    public String getOfferingContent() { return offeringContent; }
    public void setOfferingContent(String offeringContent) { this.offeringContent = offeringContent; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

    public BigDecimal getRatingAvg() { return ratingAvg; }
    public void setRatingAvg(BigDecimal ratingAvg) { this.ratingAvg = ratingAvg; }

    public int getBookingCount() { return bookingCount; }
    public void setBookingCount(int bookingCount) { this.bookingCount = bookingCount; }

    public String getBookingLabel() { return bookingLabel; }
    public void setBookingLabel(String bookingLabel) { this.bookingLabel = bookingLabel; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
