package com.quickserve.application.dto;

import java.util.List;

public class SectionDto {

    private final String id;
    private final String title;
    private final String subtitle;
    private final int displayOrder;
    private final List<OfferingDto> offerings;

    public SectionDto(String id,
                      String title,
                      String subtitle,
                      int displayOrder,
                      List<OfferingDto> offerings) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.displayOrder = displayOrder;
        this.offerings = offerings;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public int getDisplayOrder() { return displayOrder; }
    public List<OfferingDto> getOfferings() { return offerings; }
}