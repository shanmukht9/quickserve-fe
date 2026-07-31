package com.quickserve.infrastructure.persistence.mapper;

import com.quickserve.domain.entity.Partner;
import com.quickserve.infrastructure.persistence.entity.PartnerJpaEntity;

public final class PartnerMapper {

    private PartnerMapper() {}

    public static Partner toDomain(PartnerJpaEntity e) {
        return new Partner(
                e.getPartnerId(),
                e.getFullName(),
                e.getPhoneNumber(),
                e.getEmail(),
                e.getGender(),
                e.getDob(),
                e.getCity(),
                e.getArea(),
                e.getPincode(),
                e.getAddress(),
                e.getPincodesServing(),
                e.getSubcategoryIds(),
                e.getExperienceYears(),
                e.getOnboardingDate(),
                e.getVerificationStatus(),
                e.getBackgroundCheck(),
                e.getActiveStatus(),
                e.getEmergencyContact(),
                e.getCreatedAt(),
                e.getRating(),
                e.getCompositeScore()
        );
    }
}