package com.quickserve.domain.port;

import com.quickserve.domain.entity.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CatalogRepositoryPort {

    List<Section> findSectionsByCity(String city);

    List<Banner> findBannersByCity(String city);

    CategoryTree findCategoryTree();

    /** Single offering lookup — used by async rebuild */
    Optional<OfferingCacheEntry> findOfferingCacheEntryById(String offeringId);

    /**
     * Bulk lookup — used on first request to synchronously populate
     * offering caches for all ids in the sections skeleton at once.
     * Returns a map of lowercase id → OfferingCacheEntry.
     */
    Map<String, OfferingCacheEntry> findOfferingCacheEntriesByIds(List<String> offeringIds);

    /**
     * Full offering data for a subcategory — used by Menu API.
     * Returns all extras (pricing options) and offering_content (FAQs etc).
     */
    List<MenuOffering> findMenuOfferingsBySubCategory(String subCategoryId);

    List<String> findOfferingIdsByCategory(String categoryId);

    List<String> findOfferingIdsBySubCategory(String subCategoryId);

    List<ServiceAvailability> getServiceAvailabilityByPincode(String pincode); // ✅ this
}