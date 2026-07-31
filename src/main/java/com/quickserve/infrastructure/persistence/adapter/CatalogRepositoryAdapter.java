package com.quickserve.infrastructure.persistence.adapter;

import com.quickserve.domain.entity.*;
import com.quickserve.infrastructure.persistence.jpa.BannerJpaRepository;
import com.quickserve.infrastructure.persistence.jpa.SectionJpaRepository;
import com.quickserve.infrastructure.persistence.jpa.ServiceCategoryJpaRepository;
import com.quickserve.infrastructure.persistence.jpa.ServiceOfferingJpaRepository;
import com.quickserve.infrastructure.persistence.mapper.*;
import com.quickserve.domain.entity.*;
import com.quickserve.domain.port.CatalogRepositoryPort;
import com.quickserve.infrastructure.persistence.jpa.*;
import com.quickserve.infrastructure.persistence.mapper.*;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class CatalogRepositoryAdapter implements CatalogRepositoryPort {

    private final SectionJpaRepository sectionRepo;
    private final ServiceSubCategoryJpaRepository subCategoryRepo;
    private final BannerJpaRepository bannerRepo;
    private final ServiceCategoryJpaRepository categoryRepo;
    private final ServiceOfferingJpaRepository offeringRepo;

    private final ServiceAvailabilityJpaRepository serviceAvailabilityJpaRepository;

    private final SectionMapper sectionMapper;
    private final BannerMapper bannerMapper;
    private final CategoryMapper categoryMapper;
    private final OfferingCacheEntryMapper offeringCacheEntryMapper;
    private final MenuOfferingMapper menuOfferingMapper;


    public CatalogRepositoryAdapter(SectionJpaRepository sectionRepo,
                                    ServiceSubCategoryJpaRepository subCategoryRepo,
                                    BannerJpaRepository bannerRepo,
                                    ServiceCategoryJpaRepository categoryRepo,
                                    ServiceOfferingJpaRepository offeringRepo,
                                    ServiceAvailabilityJpaRepository serviceAvailabilityJpaRepository,
                                    SectionMapper sectionMapper,
                                    BannerMapper bannerMapper,
                                    CategoryMapper categoryMapper,
                                    OfferingCacheEntryMapper offeringCacheEntryMapper,
                                    MenuOfferingMapper menuOfferingMapper) {
        this.sectionRepo = sectionRepo;
        this.subCategoryRepo = subCategoryRepo;
        this.bannerRepo = bannerRepo;
        this.categoryRepo = categoryRepo;
        this.offeringRepo = offeringRepo;
        this.serviceAvailabilityJpaRepository = serviceAvailabilityJpaRepository;
        this.sectionMapper = sectionMapper;
        this.bannerMapper = bannerMapper;
        this.categoryMapper = categoryMapper;
        this.offeringCacheEntryMapper = offeringCacheEntryMapper;
        this.menuOfferingMapper = menuOfferingMapper;
    }

    @Override
    public List<Section> findSectionsByCity(String city) {
        return sectionMapper.toDomainList(sectionRepo.findActiveSectionsByCity(city));
    }

    @Override
    public List<Banner> findBannersByCity(String city) {
        return bannerMapper.toDomainList(bannerRepo.findActiveBannersByCity(city));
    }

    @Override
    public CategoryTree findCategoryTree() {
        return categoryMapper.toDomain(categoryRepo.findAllActiveWithSubcategories());
    }

    @Override
    public Optional<OfferingCacheEntry> findOfferingCacheEntryById(String offeringId) {
        return offeringRepo.findOfferingWithCategoryChain(offeringId)
                .map(offeringCacheEntryMapper::toCacheEntry);
    }

    /**
     * Bulk fetch for homepage enrichment.
     *
     * MySQL's IN clause does exact string matching — LOWER() on the left side
     * of the WHERE only lowercases the DB value, not the parameter values.
     * So we MUST lowercase all ids here before passing to the query.
     * This ensures "FB45C751..." and "fb45c751..." both match correctly.
     */
    @Override
    public Map<String, OfferingCacheEntry> findOfferingCacheEntriesByIds(List<String> offeringIds) {
        if (offeringIds == null || offeringIds.isEmpty()) return new HashMap<>();

        // Lowercase all ids so they match LOWER(HEX(o.id)) in the query
        List<String> lowercasedIds = offeringIds.stream()
                .distinct()
                .toList();

        List<Object[]> rows = offeringRepo.findOfferingsWithCategoryChainByIds(lowercasedIds);
        Map<String, OfferingCacheEntry> result = new HashMap<>();
        for (Object[] row : rows) {
            OfferingCacheEntry entry = offeringCacheEntryMapper.toCacheEntry(row);
            // key is already lowercase (LOWER(HEX(o.id)) in query)
            result.put(entry.getId(), entry);
        }
        return result;
    }

    @Override
    public List<MenuOffering> findMenuOfferingsBySubCategory(String subCategoryId) {
        String commonContentJson = Optional.ofNullable(
                subCategoryRepo.findCommonOfferingContentById(subCategoryId)
        ).orElse("{}");

        return menuOfferingMapper.toDomainList(
                offeringRepo.findActiveOfferingsBySubCategory(subCategoryId),
                commonContentJson
        );
//        return menuOfferingMapper.toDomainList(
//                offeringRepo.findActiveOfferingsBySubCategory(subCategoryId));
    }

    @Override
    public List<String> findOfferingIdsByCategory(String categoryId) {
        return offeringRepo.findIdsByCategoryId(categoryId);
    }

    @Override
    public List<String> findOfferingIdsBySubCategory(String subCategoryId) {
        return offeringRepo.findIdsBySubCategoryId(subCategoryId);
    }

    @Override
    public List<ServiceAvailability> getServiceAvailabilityByPincode(String pincode) {
        return serviceAvailabilityJpaRepository.findByPincode(pincode)
                .stream()
                .map(ServiceAvailabilityMapper::toDomain)
                .toList();
    }
}