package com.quickserve.infrastructure.persistence.jpa;

import com.quickserve.infrastructure.persistence.entity.ServiceAvailabilityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceAvailabilityJpaRepository
        extends JpaRepository<ServiceAvailabilityEntity, byte[]> {

    List<ServiceAvailabilityEntity> findByPincode(String pincode);
}