package com.quickserve.infrastructure.invalidation.event;

/**
 * Published when a banner is added, updated, or deactivated.
 * Both banners:{city} and homepage:{city} are invalidated.
 */
public class BannerUpdatedEvent {

    private final String city;

    public BannerUpdatedEvent(String city) {
        this.city = city;
    }

    public String getCity() {
        return city;
    }
}
