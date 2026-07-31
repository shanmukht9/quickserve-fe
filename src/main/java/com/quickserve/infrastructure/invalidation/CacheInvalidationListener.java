package com.quickserve.infrastructure.invalidation;

import com.quickserve.domain.port.CatalogRepositoryPort;
import com.quickserve.domain.port.HomepageCachePort;
import com.quickserve.domain.port.OfferingCachePort;
import com.quickserve.infrastructure.cache.CacheKeyConstants;
import com.quickserve.infrastructure.invalidation.event.*;
import com.quickserve.infrastructure.invalidation.event.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CacheInvalidationListener {

    private static final Logger log = LoggerFactory.getLogger(CacheInvalidationListener.class);

    private final HomepageCachePort homepageCachePort;
    private final OfferingCachePort offeringCachePort;
    private final CatalogRepositoryPort catalogRepositoryPort;
    private final StringRedisTemplate redisTemplate;

    public CacheInvalidationListener(HomepageCachePort homepageCachePort,
                                     OfferingCachePort offeringCachePort,
                                     CatalogRepositoryPort catalogRepositoryPort,
                                     StringRedisTemplate redisTemplate) {
        this.homepageCachePort = homepageCachePort;
        this.offeringCachePort = offeringCachePort;
        this.catalogRepositoryPort = catalogRepositoryPort;
        this.redisTemplate = redisTemplate;
    }

    @EventListener
    public void onOfferingPriceUpdated(OfferingPriceUpdatedEvent event) {
        log.info("Invalidating offering cache: id={}", event.getOfferingId());
        offeringCachePort.evict(event.getOfferingId());
    }

    @EventListener
    public void onOfferingStatusChanged(OfferingStatusChangedEvent event) {
        log.info("Invalidating offering cache: id={} active={}", event.getOfferingId(), event.isActive());
        offeringCachePort.evict(event.getOfferingId());
        redisTemplate.delete(CacheKeyConstants.subcatOfferingsKey(event.getSubCategoryId()));
    }

    @EventListener
    public void onSectionUpdated(SectionUpdatedEvent event) {
        log.info("Invalidating sections cache for city={}", event.getCity());
        homepageCachePort.invalidateSections(event.getCity());
    }

    @EventListener
    public void onBannerUpdated(BannerUpdatedEvent event) {
        log.info("Invalidating banners cache for city={}", event.getCity());
        homepageCachePort.invalidateBanners(event.getCity());
    }

    @Async("offeringRebuildExecutor")
    @EventListener
    public void onCategoryStatusChanged(CategoryStatusChangedEvent event) {
        log.info("Invalidating category caches: id={}", event.getCategoryId());
        List<String> offeringIds = catalogRepositoryPort.findOfferingIdsByCategory(event.getCategoryId());
        offeringIds.forEach(offeringCachePort::evict);
        homepageCachePort.invalidateCategoryTree();
    }

    @Async("offeringRebuildExecutor")
    @EventListener
    public void onSubCategoryStatusChanged(SubCategoryStatusChangedEvent event) {
        log.info("Invalidating subcategory caches: id={}", event.getSubCategoryId());
        List<String> offeringIds = catalogRepositoryPort.findOfferingIdsBySubCategory(event.getSubCategoryId());
        offeringIds.forEach(offeringCachePort::evict);
        redisTemplate.delete(CacheKeyConstants.subcatOfferingsKey(event.getSubCategoryId()));
        homepageCachePort.invalidateCategoryTree();
    }
}