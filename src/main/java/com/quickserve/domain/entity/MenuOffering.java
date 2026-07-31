package com.quickserve.domain.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Full offering entity for the Menu API (subcat:{id}:offerings cache).
 * Contains ALL pricing options (extras), description, and offering_content.
 * Different from OfferingCacheEntry which only has starting_price for the homepage card.
 */
public class MenuOffering {

    private final String id;
    private final String name;
    private final String description;
    private final String imageUrl;
    private final BigDecimal ratingAvg;
    private final int bookingCount;
    private final String bookingLabel;
    private final String status;
    private final String subCategoryId;
    private final int sortOrder;

    /** All pricing options e.g. [{"label":"1BHK Floor Cleaning","price":250}] */
    private final List<Map<String, Object>> extras;

    /** FAQs, inclusions, exclusions etc from offering_content JSON */
    private final Map<String, Object> offeringContent;

    @JsonCreator
    public MenuOffering(
            @JsonProperty("id")              String id,
            @JsonProperty("name")            String name,
            @JsonProperty("description")     String description,
            @JsonProperty("imageUrl")        String imageUrl,
            @JsonProperty("ratingAvg")       BigDecimal ratingAvg,
            @JsonProperty("bookingCount")    int bookingCount,
            @JsonProperty("bookingLabel")    String bookingLabel,
            @JsonProperty("status")          String status,
            @JsonProperty("subCategoryId")   String subCategoryId,
            @JsonProperty("sortOrder")       int sortOrder,
            @JsonProperty("extras")          List<Map<String, Object>> extras,
            @JsonProperty("offeringContent") Map<String, Object> offeringContent) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.ratingAvg = ratingAvg;
        this.bookingCount = bookingCount;
        this.bookingLabel = bookingLabel;
        this.status = status;
        this.subCategoryId = subCategoryId;
        this.sortOrder = sortOrder;
        this.extras = extras;
        this.offeringContent = offeringContent;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public BigDecimal getRatingAvg() { return ratingAvg; }
    public int getBookingCount() { return bookingCount; }
    public String getBookingLabel() { return bookingLabel; }
    public String getStatus() { return status; }
    public String getSubCategoryId() { return subCategoryId; }
    public int getSortOrder() { return sortOrder; }
    public List<Map<String, Object>> getExtras() { return extras; }
    public Map<String, Object> getOfferingContent() { return offeringContent; }
}