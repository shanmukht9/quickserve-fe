package com.quickserve.application.usecase;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.quickserve.application.dto.*;
import com.quickserve.domain.entity.*;
import com.quickserve.domain.port.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class GetHomepageUseCaseImpl implements GetHomepageUseCase {


    private final HomepageCachePort homepageCachePort;
    private final OfferingCachePort offeringCachePort;
    private final CatalogRepositoryPort catalogRepositoryPort;
    private final ServiceAvailabilityPort serviceAvailabilityPort;
    private final GeneralDataRepositoryPort generalDataRepositoryPort;
    private final ObjectMapper objectMapper;

    public GetHomepageUseCaseImpl(
            HomepageCachePort homepageCachePort,
            OfferingCachePort offeringCachePort,
            CatalogRepositoryPort catalogRepositoryPort,
            ServiceAvailabilityPort serviceAvailabilityPort,
            GeneralDataRepositoryPort generalDataRepositoryPort,
            ObjectMapper objectMapper
    ) {
        this.homepageCachePort = homepageCachePort;
        this.offeringCachePort = offeringCachePort;
        this.catalogRepositoryPort = catalogRepositoryPort;
        this.serviceAvailabilityPort = serviceAvailabilityPort;
        this.generalDataRepositoryPort = generalDataRepositoryPort;
        this.objectMapper = objectMapper;
    }

    @Override
    public HomepageResponse execute(String city, String pincode) {
        //Optional<GeneralData> generalData = generalDataRepositoryPort.getGeneralData("pincode");
        validatePincode(pincode);

        // ── Step 1: Get banners ──────────────────────────
        List<Banner> banners = homepageCachePort.getBanners(city,
                () -> catalogRepositoryPort.findBannersByCity(city));

        // ── Step 2: Get sections ─────────────────────────
        List<Section> sections = homepageCachePort.getSections(city,
                () -> catalogRepositoryPort.findSectionsByCity(city));

        // ── Step 3: Get category tree ────────────────────
        CategoryTree categoryTree = homepageCachePort.getCategoryTree(
                () -> catalogRepositoryPort.findCategoryTree());

        // ── Step 3.5: Get availability ───────────────────
        List<ServiceAvailability> availabilityList =
                homepageCachePort.getServiceAvailability(
                        pincode,
                        () -> serviceAvailabilityPort.getByPincode(pincode)
                );

        // 🔥 Build availability map
        Map<String, Boolean> availabilityMap = availabilityList.stream()
                .collect(Collectors.toMap(
                        ServiceAvailability::getKey,
                        ServiceAvailability::isAvailable
                ));

        // 🔥 Filter category tree
        CategoryTree filteredTree = filterCategoryTree(categoryTree, availabilityMap);

        // 🔥 NEW: valid subcategories (CRITICAL FIX)
        Set<String> validSubCategoryIds = filteredTree.getCategories().stream()
                .flatMap(cat -> cat.getSubcategories().stream())
                .map(CategoryTree.SubCategory::getId)
                .collect(Collectors.toSet());

        // ── Step 4: Collect offering ids ─────────────────
        List<String> allOfferingIds = sections.stream()
                .flatMap(s -> s.getOfferingIds().stream())
                .map(String::toUpperCase)
                .distinct()
                .collect(Collectors.toList());

        // ── Step 5: Fetch offering cache ─────────────────
        Map<String, OfferingCacheEntry> offeringMap =
                offeringCachePort.bulkGet(allOfferingIds, city);

        // ── Step 6: Enrich + filter offerings ────────────
        Map<String, OfferingDto> enrichedMap =
                buildEnrichedMap(offeringMap, availabilityMap, validSubCategoryIds);

        // ── Step 7: Build sections ───────────────────────
        List<SectionDto> sectionDtos = buildSections(sections, enrichedMap);

        // ── Step 8: Build response ───────────────────────
        List<BannerDto> bannerDtos = banners.stream()
                .map(this::toBannerDto)
                .collect(Collectors.toList());

        List<CategoryTreeDto.CategoryDto> categoryDtos = toCategoryDtos(filteredTree);

        return new HomepageResponse(bannerDtos, sectionDtos, categoryDtos);
    }

    // 🔥 UPDATED METHOD
    private Map<String, OfferingDto> buildEnrichedMap(
            Map<String, OfferingCacheEntry> offeringMap,
            Map<String, Boolean> availabilityMap,
            Set<String> validSubCategoryIds) {

        Map<String, OfferingDto> result = new HashMap<>();

        for (Map.Entry<String, OfferingCacheEntry> entry : offeringMap.entrySet()) {
            OfferingCacheEntry o = entry.getValue();

            if (!o.isVisible()) continue;
            if (!"ACTIVE".equals(o.getSubcategoryStatus())) continue;
            if (!"ACTIVE".equals(o.getCategoryStatus())) continue;

            // availability check
            if (!availabilityMap.getOrDefault("OFFERING_" + o.getId(), true)) continue;

            // 🔥 CRITICAL FIX: ensure subcategory exists
            if (!validSubCategoryIds.contains(o.getSubCategoryId())) continue;

            result.put(entry.getKey().toUpperCase(), toOfferingDto(o));
        }

        return result;
    }

    private List<SectionDto> buildSections(List<Section> sections,
                                           Map<String, OfferingDto> enrichedMap) {
        List<SectionDto> result = new ArrayList<>();

        for (Section section : sections) {
            List<OfferingDto> offerings = new ArrayList<>();

            for (String id : section.getOfferingIds()) {
                OfferingDto dto = enrichedMap.get(id.toUpperCase());
                if (dto == null) continue;

                offerings.add(dto);

                if (offerings.size() >= section.getMaxItems()) break;
            }

            if (offerings.isEmpty()) continue;

            result.add(new SectionDto(
                    section.getId(),
                    section.getTitle(),
                    section.getSubtitle(),
                    section.getDisplayOrder(),
                    offerings
            ));
        }

        return result;
    }

    private CategoryTree filterCategoryTree(CategoryTree tree,
                                            Map<String, Boolean> availabilityMap) {

        List<CategoryTree.Category> filteredCategories = new ArrayList<>();

        for (CategoryTree.Category category : tree.getCategories()) {

            if (!availabilityMap.getOrDefault("CATEGORY_" + category.getId(), true)) {
                continue;
            }

            List<CategoryTree.SubCategory> filteredSubs = new ArrayList<>();

            for (CategoryTree.SubCategory sub : category.getSubcategories()) {

                if (!availabilityMap.getOrDefault("SUBCATEGORY_" + sub.getId(), true)) {
                    continue;
                }

                filteredSubs.add(sub);
            }

            if (!filteredSubs.isEmpty()) {
                filteredCategories.add(new CategoryTree.Category(
                        category.getId(),
                        category.getName(),
                        category.getImageUrl(),
                        category.getStatus(),
                        category.getSortOrder(),
                        filteredSubs
                ));
            }
        }

        return new CategoryTree(filteredCategories);
    }

    private OfferingDto toOfferingDto(OfferingCacheEntry o) {
        return new OfferingDto(
                o.getId(),
                o.getName(),
                o.getImageUrl(),
                o.getStartingPrice(),
                o.getRatingAvg(),
                o.getBookingLabel(),
                o.getSubCategoryId()
        );
    }

    private BannerDto toBannerDto(Banner b) {
        return new BannerDto(
                b.getId(),
                b.getImageUrl(),
                b.getTitle(),
                b.getSubtitle(),
                b.getCtaLabel(),
                b.getNavigateType(),
                b.getNavigateValue(),
                b.getScrollToOfferingId(),
                b.getDisplayOrder()
        );
    }

    private List<CategoryTreeDto.CategoryDto> toCategoryDtos(CategoryTree tree) {
        return tree.getCategories().stream()
                .map(cat -> {
                    List<CategoryTreeDto.SubCategoryDto> subDtos = cat.getSubcategories().stream()
                            .map(sub -> new CategoryTreeDto.SubCategoryDto(
                                    sub.getId(),
                                    sub.getName(),
                                    sub.getImageUrl(),
                                    sub.getSortOrder()
                            ))
                            .collect(Collectors.toList());

                    return new CategoryTreeDto.CategoryDto(
                            cat.getId(),
                            cat.getName(),
                            cat.getImageUrl(),
                            cat.getSortOrder(),
                            subDtos
                    );
                })
                .collect(Collectors.toList());
    }

    private void validatePincode(
            String pincode
    ) {

        Optional<GeneralData> generalData =
                generalDataRepositoryPort.getGeneralData("pincode");

        if (generalData.isEmpty()) {
            throw new RuntimeException(
                    "Pincode configuration not found"
            );
        }

        try {

            String value =
                    generalData.get().getValue().toString();

            Map<String, List<String>> map =
                    objectMapper.readValue(
                            value,
                            new TypeReference<Map<String, List<String>>>() {
                            }
                    );

            List<String> availablePincodes =
                    map.getOrDefault(
                            "available_pincode",
                            Collections.emptyList()
                    );

            boolean isAvailable = availablePincodes.contains(pincode);

            if (!isAvailable) {
                throw new AppException(
                        "SERVICE_NOT_AVAILABLE",
                        "We aren't serving at your place yet",
                        "Your location is outside the serviceable area, we will be back soon"
                );
            }

        } catch (AppException ex) {
            throw ex; // preserve business exception

        } catch (Exception ex) {
            throw new AppException(
                    "PINCODE_VALIDATION_FAILED",
                    "Unable to validate service availability at the moment",
                    ex.getMessage()
            );
        }


    }
}