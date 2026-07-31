package com.quickserve.infrastructure.persistence.adapter;

import com.quickserve.domain.entity.EndUser;
import com.quickserve.domain.port.EndUserRepository;
import com.quickserve.infrastructure.persistence.entity.EndUserJpaEntity;
import com.quickserve.infrastructure.persistence.jpa.EndUserJpaRepository;
import com.quickserve.infrastructure.persistence.mapper.EndUserMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Adapter that satisfies the domain's {@link EndUserRepository} port by
 * delegating to Spring Data JPA.
 *
 * This is the only class that bridges the domain ↔ infrastructure boundary
 * for user persistence.
 */
@Component
public class EndUserRepositoryAdapter implements EndUserRepository {

    private final EndUserJpaRepository jpaRepository;
    private final EndUserMapper        mapper;

    public EndUserRepositoryAdapter(EndUserJpaRepository jpaRepository,
                                    EndUserMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper        = mapper;
    }

    @Override
    public EndUser save(EndUser endUser) {
        EndUserJpaEntity saved = jpaRepository.save(mapper.toJpa(endUser));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<EndUser> findByMobileNumber(String mobileNumber) {
        return jpaRepository.findByMobileNumber(mobileNumber)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<EndUser> findById(UUID id) {
        return jpaRepository.findById(id.toString())
                .map(mapper::toDomain);
    }
}