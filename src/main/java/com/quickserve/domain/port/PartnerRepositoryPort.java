package com.quickserve.domain.port;

import com.quickserve.domain.entity.Partner;

import java.util.List;
import java.util.Optional;

/**
 * Persistence port for partners.
 * Implemented by PartnerPersistenceAdapter (JPA).
 */
public interface PartnerRepositoryPort {

    /** Fetch partner by ID. */
    Optional<Partner> findByPartnerId(String partnerId);

    List<Partner> findBySubcategoryIds (String subcategoryIds);

    List<Partner> findByPincodesServing (String pincodesServing);
}