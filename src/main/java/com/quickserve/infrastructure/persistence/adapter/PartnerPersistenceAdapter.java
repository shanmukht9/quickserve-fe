package com.quickserve.infrastructure.persistence.adapter;

import com.quickserve.domain.entity.Partner;
import com.quickserve.domain.port.PartnerRepositoryPort;
import com.quickserve.infrastructure.persistence.jpa.PartnerJpaRepository;
import com.quickserve.infrastructure.persistence.mapper.PartnerMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class PartnerPersistenceAdapter implements PartnerRepositoryPort {

    private final PartnerJpaRepository jpa;

    public PartnerPersistenceAdapter(PartnerJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Partner> findByPartnerId(String partnerId) {
        return jpa.findByPartnerId(partnerId)
                .map(PartnerMapper::toDomain);
    }

    @Override
    public List<Partner> findBySubcategoryIds(String subcategoryId) {
        return jpa.findBySubcategoryIds(subcategoryId)
                .stream()
                .map(PartnerMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Partner> findByPincodesServing(String pincode) {
        return jpa.findByPincodesServing(pincode)
                .stream()
                .map(PartnerMapper::toDomain)
                .collect(Collectors.toList());
    }
}