package com.quickserve.infrastructure.async;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickserve.domain.entity.OfferingCacheEntry;
import com.quickserve.domain.port.CatalogRepositoryPort;
import com.quickserve.infrastructure.cache.CacheKeyConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Async service that rebuilds offering:{id} cache entries from DB.
 *
 * Called by RedisOfferingCacheAdapter when a pipeline fetch returns nil.
 * Runs in a separate thread pool — the HTTP request thread is never blocked.
 *
 * Writes directly to Redis via StringRedisTemplate (NOT via OfferingCachePort)
 * to avoid a circular dependency:
 *   RedisOfferingCacheAdapter → OfferingRebuildService → RedisOfferingCacheAdapter ✗
 *
 * Thread pool configured in AsyncConfig (offeringRebuildExecutor bean).
 */
@Service
public class OfferingRebuildService {

    private static final Logger log = LoggerFactory.getLogger(OfferingRebuildService.class);

    private final CatalogRepositoryPort catalogRepositoryPort;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public OfferingRebuildService(CatalogRepositoryPort catalogRepositoryPort,
                                   StringRedisTemplate redisTemplate,
                                   ObjectMapper objectMapper) {
        this.catalogRepositoryPort = catalogRepositoryPort;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Fetches the offering from DB and stores it directly in Redis.
     * Runs asynchronously — fire and forget.
     * The next request for this offering will find it in cache.
     */
    @Async("offeringRebuildExecutor")
    public void rebuild(String offeringId) {
        try {
            Optional<OfferingCacheEntry> entry = catalogRepositoryPort.findOfferingCacheEntryById(offeringId);
            if (entry.isPresent()) {
                storeDirectly(offeringId, entry.get());
                log.debug("Async rebuild complete for offeringId={}", offeringId);
            } else {
                log.warn("Async rebuild: offering not found in DB for offeringId={}", offeringId);
            }
        } catch (Exception e) {
            log.error("Async rebuild failed for offeringId={}", offeringId, e);
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private void storeDirectly(String offeringId, OfferingCacheEntry entry) {
        String key = CacheKeyConstants.offeringKey(offeringId);
        try {
            String json = objectMapper.writeValueAsString(entry);
            redisTemplate.opsForValue().set(
                    key, json,
                    CacheKeyConstants.OFFERING_TTL_SECONDS, TimeUnit.SECONDS
            );
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize OfferingCacheEntry during rebuild for offeringId={}", offeringId, e);
        }
    }
}
