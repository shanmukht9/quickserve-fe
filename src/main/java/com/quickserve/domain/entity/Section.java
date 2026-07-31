package com.quickserve.domain.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class Section {

    private final String id;
    private final String title;
    private final String subtitle;
    private final List<String> offeringIds;
    private final int maxItems;
    private final int displayOrder;

    @JsonCreator
    public Section(
            @JsonProperty("id")           String id,
            @JsonProperty("title")        String title,
            @JsonProperty("subtitle")     String subtitle,
            @JsonProperty("offeringIds")  List<String> offeringIds,
            @JsonProperty("maxItems")     int maxItems,
            @JsonProperty("displayOrder") int displayOrder) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.offeringIds = offeringIds;
        this.maxItems = maxItems;
        this.displayOrder = displayOrder;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public List<String> getOfferingIds() { return offeringIds; }
    public int getMaxItems() { return maxItems; }
    public int getDisplayOrder() { return displayOrder; }
}
