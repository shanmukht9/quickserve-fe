package com.quickserve.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_availability")
public class ServiceAvailabilityEntity {

    @Id
    private byte[] id;

    @Column(name = "entity_id", nullable = false)
    private byte[] entityId;

    @Column(name = "entity_type", nullable = false)
    private String entityType;

    @Column(name = "is_available", nullable = false)
    private byte[] isAvailable;

    @Column(name = "pincode", nullable = false)
    private String pincode;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ---- Getters & Setters ----

    public byte[] getId() {
        return id;
    }

    public void setId(byte[] id) {
        this.id = id;
    }

    public byte[] getEntityId() {
        return entityId;
    }

    public void setEntityId(byte[] entityId) {
        this.entityId = entityId;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public byte[] getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(byte[] isAvailable) {
        this.isAvailable = isAvailable;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}