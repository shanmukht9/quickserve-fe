package com.quickserve.application.usecase;

import com.quickserve.application.dto.HomepageResponse;

/**
 * Driving port — the entry point into the application layer.
 * HomepageController depends on this interface, not the implementation.
 */
public interface GetHomepageUseCase {

    /**
     * Returns the fully assembled homepage response for the given city.
     * Cache-first: skeleton from Redis, offerings enriched via pipeline, all filtered inline.
     *
     * @param city city identifier (e.g. "Bangalore")
     * @return     assembled, enriched, filtered HomepageResponse — never null
     */
    HomepageResponse execute(String city, String pincode);
}
