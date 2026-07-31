package com.quickserve.application.dto;

import java.util.List;

/**
 * Final API response shape.
 * Contains: banners, sections (with enriched offerings), categories.
 * mostBooked is removed — it is now a section in the sections list itself.
 */
public class HomepageResponse {

    private final List<BannerDto> banners;
    private final List<SectionDto> sections;
    private final List<CategoryTreeDto.CategoryDto> categories;

    public HomepageResponse(List<BannerDto> banners,
                            List<SectionDto> sections,
                            List<CategoryTreeDto.CategoryDto> categories) {
        this.banners = banners;
        this.sections = sections;
        this.categories = categories;
    }

    public List<BannerDto> getBanners() { return banners; }
    public List<SectionDto> getSections() { return sections; }
    public List<CategoryTreeDto.CategoryDto> getCategories() { return categories; }
}