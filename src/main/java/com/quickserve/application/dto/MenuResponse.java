package com.quickserve.application.dto;

import java.util.List;

public class MenuResponse {

    private final String subcategoryId;
    private final List<MenuOfferingDto> offerings;

    public MenuResponse(String subcategoryId, List<MenuOfferingDto> offerings) {
        this.subcategoryId = subcategoryId;
        this.offerings = offerings;
    }

    public String getSubcategoryId() { return subcategoryId; }
    public List<MenuOfferingDto> getOfferings() { return offerings; }
}