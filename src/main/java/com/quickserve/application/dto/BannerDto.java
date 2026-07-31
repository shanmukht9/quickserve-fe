package com.quickserve.application.dto;

public class BannerDto {

    private final String id;
    private final String imageUrl;
    private final String title;
    private final String subtitle;
    private final String ctaLabel;
    private final String navigateType;
    private final String navigateValue;
    private final String scrollToOfferingId;
    private final int displayOrder;

    public BannerDto(String id,
                     String imageUrl,
                     String title,
                     String subtitle,
                     String ctaLabel,
                     String navigateType,
                     String navigateValue,
                     String scrollToOfferingId,
                     int displayOrder) {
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