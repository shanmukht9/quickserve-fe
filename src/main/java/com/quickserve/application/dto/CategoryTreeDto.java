package com.quickserve.application.dto;

import java.util.List;

public class CategoryTreeDto {

    private final List<CategoryDto> categories;

    public CategoryTreeDto(List<CategoryDto> categories) {
        this.categories = categories;
    }

    public List<CategoryDto> getCategories() { return categories; }

    public static class CategoryDto {

        private final String id;
        private final String name;
        private final String imageUrl;
        private final int sortOrder;
        private final List<SubCategoryDto> subcategories;

        public CategoryDto(String id,
                           String name,
                           String imageUrl,
                           int sortOrder,
                           List<SubCategoryDto> subcategories) {
            this.id = id;
            this.name = name;
            this.imageUrl = imageUrl;
            this.sortOrder = sortOrder;
            this.subcategories = subcategories;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getImageUrl() { return imageUrl; }
        public int getSortOrder() { return sortOrder; }
        public List<SubCategoryDto> getSubcategories() { return subcategories; }
    }

    public static class SubCategoryDto {

        private final String id;
        private final String name;
        private final String imageUrl;
        private final int sortOrder;

        public SubCategoryDto(String id,
                              String name,
                              String imageUrl,
                              int sortOrder) {
            this.id = id;
            this.name = name;
            this.imageUrl = imageUrl;
            this.sortOrder = sortOrder;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getImageUrl() { return imageUrl; }
        public int getSortOrder() { return sortOrder; }
    }
}