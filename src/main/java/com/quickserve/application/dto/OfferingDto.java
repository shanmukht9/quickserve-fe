package com.quickserve.application.dto;

import java.math.BigDecimal;

/**
 * Offering as it appears inside a SectionDto.
 * Field names match the agreed API response spec.
 */
public class OfferingDto {

    private final String offeringId;
    private final String name;
    private final String imageUrl;
    private final BigDecimal displayPrice;
    private final BigDecimal rating;
    private final String bookingLabel;
    private final String subcategoryId;

    public OfferingDto(String offeringId,
                       String name,
                       String imageUrl,
                       BigDecimal displayPrice,
                       BigDecimal rating,
                       String bookingLabel,
                       String subcategoryId) {
        this.offeringId = offeringId;
        this.name = name;
        this.imageUrl = imageUrl;
        this.displayPrice = displayPrice;
        this.rating = rating;
        this.bookingLabel = bookingLabel;
        this.subcategoryId = subcategoryId;
    }

    public String getOfferingId() { return offeringId; }
    public String getName() { return name; }
    public String getImageUrl() { return imageUrl; }
    public BigDecimal getDisplayPrice() { return displayPrice; }
    public BigDecimal getRating() { return rating; }
    public String getBookingLabel() { return bookingLabel; }
    public String getSubcategoryId() { return subcategoryId; }
}