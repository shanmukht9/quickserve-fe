package com.quickserve.infrastructure.persistence.mapper;

import com.quickserve.domain.entity.PartnerDispatchEvent;
import com.quickserve.infrastructure.persistence.entity.PartnerDispatchEventJpaEntity;

public final class PartnerDispatchEventMapper {

    private PartnerDispatchEventMapper() {
    }

    public static PartnerDispatchEventJpaEntity toJpa(PartnerDispatchEvent event) {
        PartnerDispatchEventJpaEntity entity = new PartnerDispatchEventJpaEntity();

        entity.setEventId(event.getEventId());
        entity.setJobId(event.getJobId());
        entity.setPartnerId(event.getPartnerId());
        entity.setEventType(event.getEventType().name());
        entity.setEventPayload(event.getEventPayload());
        entity.setCreatedAt(event.getCreatedAt());

        return entity;
    }

    public static PartnerDispatchEvent toDomain(PartnerDispatchEventJpaEntity entity) {
        return new PartnerDispatchEvent(
                entity.getEventId(),
                entity.getJobId(),
                entity.getPartnerId(),
                PartnerDispatchEvent.EventType.valueOf(entity.getEventType()),
                entity.getEventPayload(),
                entity.getCreatedAt()
        );
    }
}