package com.quickserve.infrastructure.persistence.mapper;

import com.quickserve.domain.entity.EntityType;
import com.quickserve.domain.entity.ServiceAvailability;
import com.quickserve.infrastructure.persistence.entity.ServiceAvailabilityEntity;

public class ServiceAvailabilityMapper {

    public static ServiceAvailability toDomain(ServiceAvailabilityEntity entity) {
        return new ServiceAvailability(
                bytesToHex(entity.getEntityId()),
                EntityType.valueOf(entity.getEntityType()),
                entity.getPincode(),
                isAvailable(entity.getIsAvailable())
        );
    }

    private static boolean isAvailable(byte[] value) {
        return value != null && value.length > 0 && (value[0] == '1' || value[0] == 1);
    }
    private static String bytesToHex(byte[] bytes) {
        if (bytes == null) return null;

        StringBuilder hex = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}