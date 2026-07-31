package com.quickserve.domain.port;

import com.quickserve.domain.entity.*;
import com.quickserve.infrastructure.persistence.entity.GeneralDataEntity;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Driven port for the three homepage-level caches:
 *   banners:{city}   — list of active banners for a city
 *   sections:{city}  — list of active sections (with offering_ids) for a city
 *   category_tree    — full category+subcategory hierarchy (city-agnostic)
 *
 * Each method follows the same pattern:
 *   1. Try Redis cache
 *   2. On miss or Redis down → call supplier (DB fetch)
 *   3. Store result back in cache
 *   4. Return result
 */
public interface HomepageCachePort {

    List<Banner> getBanners(String city, Supplier<List<Banner>> dbSupplier);

    List<Section> getSections(String city, Supplier<List<Section>> dbSupplier);

    CategoryTree getCategoryTree(Supplier<CategoryTree> dbSupplier);

    void invalidateBanners(String city);

    void invalidateSections(String city);

    void invalidateCategoryTree();

    List<ServiceAvailability> getServiceAvailability(
            String pincode,
            Supplier<List<ServiceAvailability>> dbSupplier
    );

}