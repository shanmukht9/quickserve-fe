package com.quickserve.application.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Full offering DTO returned by the Menu API.
 * Includes all pricing options (extras) and offering_content (FAQs etc).
 */
public class MenuOfferingDto {

    private final String id;
    private final String name;
    private final String description;
    private final String imageUrl;
    private final BigDecimal rating;
    private final int bookingCount;
    private final String bookingLabel;
    private final List<Map<String, Object>> extras;
    private final Map<String, Object> offeringContent;

    public MenuOfferingDto(String id,
                           String name,
                           String description,
                           String imageUrl,
                           BigDecimal rating,
                           int bookingCount,
                           String bookingLabel,
                           List<Map<String, Object>> extras,
                           Map<String, Object> offeringContent) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.rating = rating;
        this.bookingCount = bookingCount;
        this.bookingLabel = bookingLabel;
        this.extras = extras;
        this.offeringContent = offeringContent;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public BigDecimal getRating() { return rating; }
    public int getBookingCount() { return bookingCount; }
    public String getBookingLabel() { return bookingLabel; }
    public List<Map<String, Object>> getExtras() { return extras; }
    public Map<String, Object> getOfferingContent() { return offeringContent; }
}