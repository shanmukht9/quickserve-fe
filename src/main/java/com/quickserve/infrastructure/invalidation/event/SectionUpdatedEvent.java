package com.quickserve.infrastructure.invalidation.event;

/**
 * Published when a section is created, updated (title, order, offering list), or deactivated.
 * Both sections:{city} and homepage:{city} are invalidated and rebuilt.
 */
public class SectionUpdatedEvent {

    private final String city;

    public SectionUpdatedEvent(String city) {
        this.city = city;
    }

    public String getCity() {
        return city;
    }
}
