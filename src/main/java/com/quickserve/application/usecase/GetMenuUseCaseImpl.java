package com.quickserve.application.usecase;

import com.quickserve.application.dto.MenuOfferingDto;
import com.quickserve.application.dto.MenuResponse;
import com.quickserve.domain.entity.MenuOffering;
import com.quickserve.infrastructure.cache.RedisOfferingCacheAdapter;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Menu use case — returns all offerings for a subcategory.
 * Cache: subcat:{id}:offerings (TTL 30min)
 * On miss → DB fetch → cache → return.
 */
@Service
public class GetMenuUseCaseImpl implements GetMenuUseCase {

    private final RedisOfferingCacheAdapter offeringCacheAdapter;

    public GetMenuUseCaseImpl(RedisOfferingCacheAdapter offeringCacheAdapter) {
        this.offeringCacheAdapter = offeringCacheAdapter;
    }

    @Override
    public MenuResponse execute(String subCategoryId) {
        List<MenuOffering> offerings = offeringCacheAdapter.getMenuOfferings(subCategoryId);
        List<MenuOfferingDto> dtos = offerings.stream().map(this::toDto).toList();
        return new MenuResponse(subCategoryId, dtos);
    }

    private MenuOfferingDto toDto(MenuOffering o) {
        return new MenuOfferingDto(
                o.getId(),
                o.getName(),
                o.getDescription(),
                o.getImageUrl(),
                o.getRatingAvg(),
                o.getBookingCount(),
                o.getBookingLabel(),
                o.getExtras(),
                o.getOfferingContent()
        );
    }
}