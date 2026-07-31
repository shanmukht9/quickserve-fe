package com.quickserve.domain.port;

import com.quickserve.domain.entity.PartnerDispatchEvent;

import java.util.Optional;

/**
 * Persistence port for partner dispatch events.
 * Implemented by PartnerDispatchEventPersistenceAdapter (JPA).
 */
public interface PartnerDispatchEventRepositoryPort {

    /** Persist a dispatch event. */
    PartnerDispatchEvent save(PartnerDispatchEvent event);

    /** Fetch a specific event for validation. */
    Optional<PartnerDispatchEvent> findByJobIdAndPartnerIdAndEventType(
            String jobId,
            String partnerId,
            PartnerDispatchEvent.EventType eventType
    );
    void updateEventType(
            String jobId,
            String partnerId,
            PartnerDispatchEvent.EventType currentType,
            PartnerDispatchEvent.EventType newType
    );
}