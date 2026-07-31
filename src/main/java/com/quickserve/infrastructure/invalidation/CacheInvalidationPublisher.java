package com.quickserve.infrastructure.invalidation;

import com.quickserve.infrastructure.invalidation.event.*;
import com.quickserve.infrastructure.invalidation.event.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Convenience wrapper around Spring's ApplicationEventPublisher.
 *
 * Any service (admin endpoints, batch jobs, etc.) that needs to trigger
 * cache invalidation calls this publisher — not the listener directly.
 *
 * No Kafka needed at this stage. Spring's built-in event bus is synchronous
 * within the same JVM and sufficient for the current architecture.
 */
@Component
public class CacheInvalidationPublisher {

    private final ApplicationEventPublisher eventPublisher;

    public CacheInvalidationPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publishOfferingPriceUpdated(String offeringId) {
        eventPublisher.publishEvent(new OfferingPriceUpdatedEvent(offeringId));
    }

    public void publishOfferingStatusChanged(String offeringId, String subCategoryId, boolean active) {
        eventPublisher.publishEvent(new OfferingStatusChangedEvent(offeringId, subCategoryId, active));
    }

    public void publishSectionUpdated(String city) {
        eventPublisher.publishEvent(new SectionUpdatedEvent(city));
    }

    public void publishBannerUpdated(String city) {
        eventPublisher.publishEvent(new BannerUpdatedEvent(city));
    }

    public void publishCategoryStatusChanged(String categoryId, boolean active) {
        eventPublisher.publishEvent(new CategoryStatusChangedEvent(categoryId, active));
    }

    public void publishSubCategoryStatusChanged(String subCategoryId, boolean active) {
        eventPublisher.publishEvent(new SubCategoryStatusChangedEvent(subCategoryId, active));
    }
}
