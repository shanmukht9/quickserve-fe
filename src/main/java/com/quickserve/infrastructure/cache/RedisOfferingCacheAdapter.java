package com.quickserve.infrastructure.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickserve.domain.entity.MenuOffering;
import com.quickserve.domain.entity.OfferingCacheEntry;
import com.quickserve.domain.port.CatalogRepositoryPort;
import com.quickserve.domain.port.OfferingCachePort;
import com.quickserve.infrastructure.async.OfferingRebuildService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Redis implementation of OfferingCachePort.
 *
 * TWO separate cache structures:
 *
 * 1. offering:{id}  — simple string key per offering, TTL 30min
 *    Used for homepage section enrichment (starting_price, rating, visibility).
 *    Fetched via Redis pipeline (one round trip for all ids).
 *    On nil → synchronous DB bulk fetch on first load, async rebuild thereafter.
 *
 * 2. subcat:{id}:offerings  — simple string key per subcategory, TTL 30min
 *    Used for Menu API. Contains full offering list with all extras + offering_content.
 *    Fetched as one key (the whole list is stored as JSON).
 *
 * RESILIENCE: All Redis calls wrapped in try/catch. Redis down → DB fallback.
 */
@Component
public class RedisOfferingCacheAdapter implements OfferingCachePort {

    private static final Logger log = LoggerFactory.getLogger(RedisOfferingCacheAdapter.class);
    private static final TypeReference<List<MenuOffering>> MENU_LIST_TYPE = new TypeReference<>() {};

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final OfferingRebuildService offeringRebuildService;
    private final CatalogRepositoryPort catalogRepositoryPort;

    public RedisOfferingCacheAdapter(StringRedisTemplate redisTemplate,
                                     ObjectMapper objectMapper,
                                     OfferingRebuildService offeringRebuildService,
                                     CatalogRepositoryPort catalogRepositoryPort) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.offeringRebuildService = offeringRebuildService;
        this.catalogRepositoryPort = catalogRepositoryPort;
    }

    // ── Homepage offering cache: offering:{id} ────────────────────────────────

    /**
     * Bulk fetch via Redis pipeline (single round trip).
     * On nil entries:
     *   - If ALL are nil (first ever request) → bulk DB fetch synchronously + populate cache
     *   - If SOME are nil → trigger async rebuild per missing id
     * On Redis failure → full DB fallback.
     */
    @Override
    public Map<String, OfferingCacheEntry> bulkGet(List<String> ids, String city) {
        if (ids == null || ids.isEmpty()) return Collections.emptyMap();
        try {
            return bulkGetFromRedis(ids, city);
        } catch (Exception e) {
            log.warn("Redis pipeline failed — falling back to DB for {} offerings", ids.size(), e);
            Map<String, OfferingCacheEntry> offeringEntry = bulkGetFromDb(ids);
            store(offeringEntry, city);

            return offeringEntry;
        }
    }

    @Override
    public void store(Map<String, OfferingCacheEntry> offerings, String city) {

        String key = CacheKeyConstants.offeringCityKey(city);

        try {
            // Normalize keys to uppercase
            Map<String, OfferingCacheEntry> normalizedMap = offerings.entrySet().stream()
                    .collect(Collectors.toMap(
                            e -> e.getKey().toUpperCase(),
                            Map.Entry::getValue
                    ));

            String json = objectMapper.writeValueAsString(normalizedMap);

            redisTemplate.opsForValue().set(
                    key,
                    json,
                    CacheKeyConstants.OFFERING_TTL_SECONDS,
                    TimeUnit.SECONDS
            );

        } catch (JsonProcessingException e) {
            log.warn("Serialize failed for city={}", city, e);
        } catch (Exception e) {
            log.warn("Redis SET failed for city={}", city, e);
        }
    }


    @Override
    public void triggerAsyncRebuild(String id) {
        offeringRebuildService.rebuild(id);
    }

    @Override
    public void evict(String id) {
        try {
            redisTemplate.delete(CacheKeyConstants.offeringKey(id));
            log.debug("Evicted offering:{}", id);
        } catch (Exception e) {
            log.warn("Redis DEL failed for offering id={}", id, e);
        }
    }

    // ── Menu cache: subcat:{id}:offerings ─────────────────────────────────────

    /**
     * Returns the full list of offerings for a subcategory from cache.
     * Cache miss → fetch from DB → store → return.
     * Redis down → fetch from DB directly.
     */
    public List<MenuOffering> getMenuOfferings(String subCategoryId) {
        String key = CacheKeyConstants.subcatOfferingsKey(subCategoryId);
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json != null) {
                log.debug("Cache HIT subcat:{}:offerings", subCategoryId);
                return objectMapper.readValue(json, MENU_LIST_TYPE);
            }
        } catch (Exception e) {
            log.warn("Redis GET failed for subcat:{}:offerings — fetching from DB", subCategoryId, e);
        }

        log.debug("Cache MISS subcat:{}:offerings — fetching from DB", subCategoryId);
        List<MenuOffering> offerings = catalogRepositoryPort.findMenuOfferingsBySubCategory(subCategoryId);
        storeMenuOfferings(subCategoryId, offerings);
        return offerings;
    }

    public void evictMenuOfferings(String subCategoryId) {
        try {
            redisTemplate.delete(CacheKeyConstants.subcatOfferingsKey(subCategoryId));
        } catch (Exception e) {
            log.warn("Redis DEL failed for subcat:{}:offerings", subCategoryId, e);
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────
    public Map<String, OfferingCacheEntry> bulkGetFromRedis(List<String> ids, String city) {

        String key = CacheKeyConstants.offeringCityKey(city);

        // Step 1: Fetch full offerings map from Redis
        String json = redisTemplate.opsForValue().get(key);

        if (json == null) {
            throw new RuntimeException("Offerings cache missing for city: " + city);
        }

        Map<String, OfferingCacheEntry> offeringsMap;

        try {
            offeringsMap = objectMapper.readValue(
                    json,
                    new TypeReference<Map<String, OfferingCacheEntry>>() {}
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize offerings cache", e);
        }

        // Step 2: Filter only required IDs
        Map<String, OfferingCacheEntry> result = new HashMap<>();

        for (String id : ids) {
            OfferingCacheEntry entry = offeringsMap.get(id);
            if (entry != null) {
                result.put(id, entry);
            }
        }

        return result;
    }

////
////        if (!missingIds.isEmpty()) {
////            if (result.isEmpty()) {
////                // ALL nil — first ever request, populate synchronously
////                log.info("All {} offerings are cache-miss — bulk loading from DB", missingIds.size());
////                Map<String, OfferingCacheEntry> fromDb = bulkGetFromDb(missingIds);
////                fromDb.forEach((id, entry) -> {
////                    store(id, entry);    // populate cache for next request
////                    result.put(id, entry);
////                });
////            } else {
////                // SOME nil — async rebuild per missing id, skip for this response
////                missingIds.forEach(this::triggerAsyncRebuild);
////            }
////        }
////
////        return result;
//    }

    private Map<String, OfferingCacheEntry> bulkGetFromDb(List<String> ids) {
        try {
            return catalogRepositoryPort.findOfferingCacheEntriesByIds(ids);
        } catch (Exception e) {
            log.error("DB bulk fetch failed for {} offerings", ids.size(), e);
            return Collections.emptyMap();
        }
    }

    private void storeMenuOfferings(String subCategoryId, List<MenuOffering> offerings) {
        String key = CacheKeyConstants.subcatOfferingsKey(subCategoryId);
        try {
            String json = objectMapper.writeValueAsString(offerings);
            redisTemplate.opsForValue().set(key, json,
                    CacheKeyConstants.SUBCAT_OFFERINGS_TTL_SECONDS, TimeUnit.SECONDS);
            log.debug("Cached {} offerings for subcat:{}", offerings.size(), subCategoryId);
        } catch (Exception e) {
            log.warn("Redis SET failed for subcat:{}:offerings — not cached", subCategoryId, e);
        }
    }
}