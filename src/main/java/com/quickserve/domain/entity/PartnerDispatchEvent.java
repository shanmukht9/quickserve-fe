package com.quickserve.domain.entity;

import java.time.LocalDateTime;

public class PartnerDispatchEvent {

    public enum EventType {
        NOTIFIED,
        ACCEPTED,
        REJECTED,
        IGNORED,
        ASSIGNED,
        LOST
    }

    private final String eventId;
    private final String jobId;
    private final String partnerId;
    private final EventType eventType;
    private final String eventPayload;
    private final LocalDateTime createdAt;

    public PartnerDispatchEvent(
            String eventId,
            String jobId,
            String partnerId,
            EventType eventType,
            String eventPayload,
            LocalDateTime createdAt
    ) {
        this.eventId = eventId;
        this.jobId = jobId;
        this.partnerId = partnerId;
        this.eventType = eventType;
        this.eventPayload = eventPayload;
        this.createdAt = createdAt;
    }

    public String getEventId() {
        return eventId;
    }

    public String getJobId() {
        return jobId;
    }

    public String getPartnerId() {
        return partnerId;
    }

    public EventType getEventType() {
        return eventType;
    }

    public String getEventPayload() {
        return eventPayload;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}