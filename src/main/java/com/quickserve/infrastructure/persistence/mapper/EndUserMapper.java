package com.quickserve.infrastructure.persistence.mapper;

import com.quickserve.domain.entity.EndUser;
import com.quickserve.infrastructure.persistence.entity.EndUserJpaEntity;
import org.springframework.stereotype.Component;

/**
 * Translates between the pure domain {@link EndUser} and the JPA
 * {@link EndUserJpaEntity}.  No framework logic leaks into the domain.
 */
@Component
public class EndUserMapper {

    /** Domain → JPA (for saves). */
    public EndUserJpaEntity toJpa(EndUser domain) {
        EndUserJpaEntity jpa = new EndUserJpaEntity();
        jpa.setId(domain.getId().toString());
        jpa.setMobileNumber(domain.getMobileNumber());
        jpa.setName(domain.getName());
        jpa.setOtp(domain.getOtp());
        jpa.setOtpExpiresAt(domain.getOtpExpiresAt());
        jpa.setOtpVerified(domain.isOtpVerified());
        jpa.setFcmToken(domain.getFcmToken());
        jpa.setDeviceId(domain.getDeviceId());
        jpa.setPlatform(domain.getPlatform());
        jpa.setActive(domain.isActive());
        jpa.setLastLoginAt(domain.getLastLoginAt());
        jpa.setCreatedAt(domain.getCreatedAt());
        jpa.setUpdatedAt(domain.getUpdatedAt());
        return jpa;
    }

    /** JPA → Domain (for reads). */
    public EndUser toDomain(EndUserJpaEntity jpa) {
        return new EndUser(
                java.util.UUID.fromString(jpa.getId()),
                jpa.getMobileNumber(),
                jpa.getName(),
                jpa.getOtp(),
                jpa.getOtpExpiresAt(),
                jpa.isOtpVerified(),
                jpa.getFcmToken(),
                jpa.getDeviceId(),
                jpa.getPlatform(),
                jpa.isActive(),
                jpa.getLastLoginAt(),
                jpa.getCreatedAt(),
                jpa.getUpdatedAt()
        );
    }
}