package com.quickserve.domain.port;

import com.quickserve.domain.entity.OfferingCacheEntry;

import java.util.List;
import java.util.Map;

/**
 * Driven port for per-offering cache (offering:{id} keys).
 *
 * bulkGet uses a Redis pipeline — ONE round trip regardless of how many ids are requested.
 * Nil results (expired / never cached) trigger an async rebuild without blocking the response.
 */
public interface OfferingCachePort {

    /**
     * Fetches multiple offering cache entries in a single Redis pipeline call.
     * Entries that are not cached (nil) will be absent from the returned map.
     * The caller should invoke triggerAsyncRebuild() for any missing ids.
     *
     * @param ids list of offering UUIDs to fetch
     * @return    map of id → OfferingCacheEntry for cache-hit entries only
     */
    Map<String, OfferingCacheEntry> bulkGet(List<String> ids, String city);

    /**
     * Stores a single offering cache entry.
     * TTL is managed internally (30 minutes per architecture spec).
     */
    void store(Map<String, OfferingCacheEntry> offerings, String city);


    /**
     * Triggers a non-blocking async rebuild for the given offering.
     * The rebuild fetches the offering from DB and stores it in offering:{id}.
     * The current request continues without waiting.
     */
    void triggerAsyncRebuild(String id);

    /**
     * Explicitly removes the offering cache entry.
     * Called by invalidation event listeners (e.g. price update, status change).
     */
    void evict(String id);
}
