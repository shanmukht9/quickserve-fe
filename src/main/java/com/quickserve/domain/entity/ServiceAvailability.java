package com.quickserve.domain.entity;

public class ServiceAvailability {

    private final String entityId;
    private final EntityType entityType;
    private final String pincode;
    private final boolean available;

    public ServiceAvailability(String entityId,
                               EntityType entityType,
                               String pincode,
                               boolean available) {
        this.entityId = entityId;
        this.entityType = entityType;
        this.pincode = pincode;
        this.available = available;
    }

    public String getEntityId() {
        return entityId;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public String getPincode() {
        return pincode;
    }

    public boolean isAvailable() {
        return available;
    }

    // Helper for map key
    public String getKey() {
        return entityType.name() + "_" + entityId;
    }
}