package com.quickserve.infrastructure.persistence.jpa;

import com.quickserve.infrastructure.persistence.entity.EndUserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link EndUserJpaEntity}.
 * Only the infrastructure layer depends on this interface.
 */
public interface EndUserJpaRepository extends JpaRepository<EndUserJpaEntity, String> {

    Optional<EndUserJpaEntity> findByMobileNumber(String mobileNumber);
}