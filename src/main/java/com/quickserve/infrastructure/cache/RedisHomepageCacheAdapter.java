package com.quickserve.infrastructure.cache;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickserve.domain.entity.*;
import com.quickserve.domain.port.HomepageCachePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Redis implementation of HomepageCachePort.
 *
 * Three separate caches:
 *   banners:{city}   TTL 24h  — full banner objects
 *   sections:{city}  TTL 24h  — section skeletons with offering_ids
 *   category_tree    TTL 24h  — full category+subcategory tree
 *
 * RESILIENCE: Every Redis call is wrapped in try/catch.
 * Redis down → supplier (DB) is called directly → result returned without caching.
 * App never crashes due to Redis being unavailable.
 */
@Component
public class RedisHomepageCacheAdapter implements HomepageCachePort {

    private static final Logger log = LoggerFactory.getLogger(RedisHomepageCacheAdapter.class);

    private static final TypeReference<List<Banner>> BANNER_LIST_TYPE = new TypeReference<>() {};
    private static final TypeReference<List<Section>> SECTION_LIST_TYPE = new TypeReference<>() {};

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisHomepageCacheAdapter(StringRedisTemplate redisTemplate,
                                     ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    // ── Banners ───────────────────────────────────────────────────────────────

    @Override
    public List<Banner> getBanners(String city, Supplier<List<Banner>> dbSupplier) {
        String key = CacheKeyConstants.bannersKey(city);
        List<Banner> cached = safeGet(key, BANNER_LIST_TYPE);
        if (cached != null) {
            log.debug("Cache HIT banners for city={}", city);
            return cached;
        }
        log.debug("Cache MISS banners for city={} — fetching from DB", city);
        List<Banner> banners = dbSupplier.get();
        safeSet(key, banners, CacheKeyConstants.BANNERS_TTL_SECONDS);
        return banners;
    }

    @Override
    public void invalidateBanners(String city) {
        safeDelete(CacheKeyConstants.bannersKey(city));
    }

    // ── Sections ──────────────────────────────────────────────────────────────

    @Override
    public List<Section> getSections(String city, Supplier<List<Section>> dbSupplier) {
        String key = CacheKeyConstants.sectionsKey(city);
        List<Section> cached = safeGet(key, SECTION_LIST_TYPE);
        if (cached != null) {
            log.debug("Cache HIT sections for city={}", city);
            return cached;
        }
        log.debug("Cache MISS sections for city={} — fetching from DB", city);
        List<Section> sections = dbSupplier.get();
        safeSet(key, sections, CacheKeyConstants.SECTIONS_TTL_SECONDS);
        return sections;
    }

    @Override
    public void invalidateSections(String city) {
        safeDelete(CacheKeyConstants.sectionsKey(city));
    }

    // ── Category tree ─────────────────────────────────────────────────────────

    @Override
    public CategoryTree getCategoryTree(Supplier<CategoryTree> dbSupplier) {
        String key = CacheKeyConstants.CATEGORY_TREE_KEY;
        CategoryTree cached = safeGet(key, CategoryTree.class);
        if (cached != null) {
            log.debug("Cache HIT category_tree");
            return cached;
        }
        log.debug("Cache MISS category_tree — fetching from DB");
        CategoryTree tree = dbSupplier.get();
        safeSet(key, tree, CacheKeyConstants.CATEGORY_TREE_TTL_SECONDS);
        return tree;
    }

    @Override
    public void invalidateCategoryTree() {
        safeDelete(CacheKeyConstants.CATEGORY_TREE_KEY);
    }

    // ── Safe Redis helpers — never throw ──────────────────────────────────────

    private <T> T safeGet(String key, TypeReference<T> type) {
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json == null) return null;
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            log.warn("Redis GET failed for key={} — treating as cache miss", key, e);
            return null;
        }
    }

    private <T> T safeGet(String key, Class<T> type) {
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json == null) return null;
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            log.warn("Redis GET failed for key={} — treating as cache miss", key, e);
            return null;
        }
    }
    private void safeSet(String key, Object value, long ttlSeconds) {
        try {
            String json = objectMapper.writeValueAsString(value);
            redisTemplate.opsForValue().set(key, json, ttlSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Redis SET failed for key={} — data not cached", key, e);
        }
    }

    private void safeDelete(String key) {
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("Redis DEL failed for key={} — ignoring", key, e);
        }
    }

    @Override
    public List<ServiceAvailability> getServiceAvailability(
            String pincode,
            Supplier<List<ServiceAvailability>> dbSupplier) {

        String key = "service_availability:" + pincode;

        try {
            String cached = redisTemplate.opsForValue().get(key);

            if (cached != null) {
                return objectMapper.readValue(
                        cached,
                        objectMapper.getTypeFactory()
                                .constructCollectionType(List.class, ServiceAvailability.class)
                );
            }
        } catch (Exception e) {
            // fallback
        }

        List<ServiceAvailability> data = dbSupplier.get();

        try {
            String json = objectMapper.writeValueAsString(data);

            // ✅ Using TimeUnit.SECONDS
            redisTemplate.opsForValue().set(key, json, 300, TimeUnit.SECONDS);

        } catch (Exception e) {
            // ignore cache failure
        }

        return data;
    }
}