package com.quickserve.domain.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Banner {

    private final String id;
    private final String imageUrl;
    private final String title;
    private final String subtitle;
    private final String ctaLabel;
    private final String navigateType;
    private final String navigateValue;
    private final String scrollToOfferingId;
    private final int displayOrder;

    @JsonCreator
    public Banner(
            @JsonProperty("id")                 String id,
            @JsonProperty("imageUrl")           String imageUrl,
            @JsonProperty("title")              String title,
            @JsonProperty("subtitle")           String subtitle,
            @JsonProperty("ctaLabel")           String ctaLabel,
            @JsonProperty("navigateType")       String navigateType,
            @JsonProperty("navigateValue")      String navigateValue,
            @JsonProperty("scrollToOfferingId") String scrollToOfferingId,
            @JsonProperty("displayOrder")       int displayOrder) {
        this.id = id;
        this.imageUrl = imageUrl;
        this.title = title;
        this.subtitle = subtitle;
        this.ctaLabel = ctaLabel;
        this.navigateType = navigateType;
        this.navigateValue = navigateValue;
        this.scrollToOfferingId = scrollToOfferingId;
        this.displayOrder = displayOrder;
    }

    public String getId() { return id; }
    public String getImageUrl() { return imageUrl; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public String getCtaLabel() { return ctaLabel; }
    public String getNavigateType() { return navigateType; }
    public String getNavigateValue() { return navigateValue; }
    public String getScrollToOfferingId() { return scrollToOfferingId; }
    public int getDisplayOrder() { return displayOrder; }
}
