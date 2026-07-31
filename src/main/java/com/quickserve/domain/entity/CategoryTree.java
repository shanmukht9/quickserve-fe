package com.quickserve.domain.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public class CategoryTree {

    private final List<Category> categories;

    @JsonCreator
    public CategoryTree(@JsonProperty("categories") List<Category> categories) {
        this.categories = categories;
    }

    public List<Category> getCategories() { return categories; }

    public static class Category {

        private final String id;
        private final String name;
        private final String imageUrl;
        private final String status;
        private final int sortOrder;
        private final List<SubCategory> subcategories;

        @JsonCreator
        public Category(
                @JsonProperty("id")            String id,
                @JsonProperty("name")          String name,
                @JsonProperty("imageUrl")      String imageUrl,
                @JsonProperty("status")        String status,
                @JsonProperty("sortOrder")     int sortOrder,
                @JsonProperty("subcategories") List<SubCategory> subcategories) {
            this.id = id;
            this.name = name;
            this.imageUrl = imageUrl;
            this.status = status;
            this.sortOrder = sortOrder;
            // Must be mutable ArrayList so CategoryMapper can add subcategories row by row
            this.subcategories = subcategories != null ? new ArrayList<>(subcategories) : new ArrayList<>();
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getImageUrl() { return imageUrl; }
        public String getStatus() { return status; }
        public int getSortOrder() { return sortOrder; }
        public List<SubCategory> getSubcategories() { return subcategories; }
    }

    public static class SubCategory {

        private final String id;
        private final String name;
        private final String imageUrl;
        private final String status;
        private final int sortOrder;

        @JsonCreator
        public SubCategory(
                @JsonProperty("id")        String id,
                @JsonProperty("name")      String name,
                @JsonProperty("imageUrl")  String imageUrl,
                @JsonProperty("status")    String status,
                @JsonProperty("sortOrder") int sortOrder) {
            this.id = id;
            this.name = name;
            this.imageUrl = imageUrl;
            this.status = status;
            this.sortOrder = sortOrder;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getImageUrl() { return imageUrl; }
        public String getStatus() { return status; }
        public int getSortOrder() { return sortOrder; }
    }
}