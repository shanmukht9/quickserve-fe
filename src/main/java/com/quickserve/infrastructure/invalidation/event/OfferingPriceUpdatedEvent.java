package com.quickserve.infrastructure.invalidation.event;

/**
 * Published when an offering's price is updated.
 * Only offering:{id} cache is invalidated — homepage skeleton is NOT rebuilt.
 */
public class OfferingPriceUpdatedEvent {

    private final String offeringId;

    public OfferingPriceUpdatedEvent(String offeringId) {
        this.offeringId = offeringId;
    }

    public String getOfferingId() {
        return offeringId;
    }
}
