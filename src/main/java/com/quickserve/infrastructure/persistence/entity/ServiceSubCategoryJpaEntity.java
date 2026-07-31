package com.quickserve.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * JPA entity for the 'service_sub_categories' table.
 * Shared DB with Velocity — read-only from homepage perspective.
 *
 * Existing columns in your DB:
 *   id, category_id, name, image_url, description, extras,
 *   common_offering_content, status, created_at, updated_at
 *
 * New columns added by ddl-auto:update:
 *   sort_order
 */
@Entity
@Table(name = "service_sub_categories")
public class ServiceSubCategoryJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "BINARY(16)", nullable = false)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private ServiceCategoryJpaEntity category;

    // ── Existing columns ──────────────────────────────────────────────────────

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "extras", columnDefinition = "JSON")
    private String extras;

    @Column(name = "common_offering_content", columnDefinition = "JSON")
    private String commonOfferingContent;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── New columns — added by Hibernate ddl-auto:update ─────────────────────

    @Column(name = "sort_order", nullable = false)
    private int sortOrder = 0;

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public ServiceCategoryJpaEntity getCategory() { return category; }
    public void setCategory(ServiceCategoryJpaEntity category) { this.category = category; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getExtras() { return extras; }
    public void setExtras(String extras) { this.extras = extras; }

    public String getCommonOfferingContent() { return commonOfferingContent; }
    public void setCommonOfferingContent(String commonOfferingContent) { this.commonOfferingContent = commonOfferingContent; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
