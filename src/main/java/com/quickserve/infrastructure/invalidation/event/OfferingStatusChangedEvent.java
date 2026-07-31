package com.quickserve.infrastructure.invalidation.event;

/**
 * Published when an offering is activated or deactivated.
 * Updates is_visible in offering:{id} + evicts subcat:{id}:offerings.
 * Homepage skeleton is NOT rebuilt — the inline filter handles visibility at request time.
 */
public class OfferingStatusChangedEvent {

    private final String offeringId;
    private final String subCategoryId;
    private final boolean active;

    public OfferingStatusChangedEvent(String offeringId, String subCategoryId, boolean active) {
        this.offeringId = offeringId;
        this.subCategoryId = subCategoryId;
        this.active = active;
    }

    public String getOfferingId() { return offeringId; }
    public String getSubCategoryId() { return subCategoryId; }
    public boolean isActive() { return active; }
}
