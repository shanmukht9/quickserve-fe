package com.quickserve.application.usecase;

import com.quickserve.application.dto.CartItemRequest;
import com.quickserve.domain.entity.*;
import com.quickserve.domain.port.OfferingCachePort;
import com.quickserve.domain.port.ServiceAvailabilityPort;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ValidateCartUseCaseImpl implements ValidateCartUseCase {

    private final OfferingCachePort offeringCachePort;
    private final ServiceAvailabilityPort serviceAvailabilityPort;

    public ValidateCartUseCaseImpl(OfferingCachePort offeringCachePort,
                                   ServiceAvailabilityPort serviceAvailabilityPort) {
        this.offeringCachePort = offeringCachePort;
        this.serviceAvailabilityPort = serviceAvailabilityPort;
    }

    @Override
    public CartSummary execute(List<CartItemRequest> items, String city, String pincode) {

        if (items == null || items.isEmpty()) {
            return new CartSummary(Collections.emptyList(), 0, 0, 0);
        }

        // ─────────────────────────────────────────────
        // 🔥 Step 1: Availability Map
        // ─────────────────────────────────────────────
        List<ServiceAvailability> availabilityList =
                serviceAvailabilityPort.getByPincode(pincode);

        Map<String, Boolean> availabilityMap = new HashMap<>();
        for (ServiceAvailability sa : availabilityList) {
            availabilityMap.put(sa.getKey(), sa.isAvailable());
        }

        // ─────────────────────────────────────────────
        // 🔥 Step 2: Normalize offering IDs
        // ─────────────────────────────────────────────
        List<String> offeringIds = items.stream()
                .map(CartItemRequest::getOfferingId)
                .filter(Objects::nonNull)
                .map(String::toLowerCase)
                .toList();

        // ─────────────────────────────────────────────
        // 🔥 Step 3: Fetch offerings from cache
        // ─────────────────────────────────────────────
        Map<String, OfferingCacheEntry> offeringMap =
                offeringCachePort.bulkGet(offeringIds, city);

        List<CartItemValidated> validatedItems = new ArrayList<>();

        int itemTotal = 0;
        int totalTax = 0;

        // ─────────────────────────────────────────────
        // 🔥 Step 4: Validate each item
        // ─────────────────────────────────────────────
        for (CartItemRequest item : items) {

            String key = item.getOfferingId().toLowerCase();

            OfferingCacheEntry o = offeringMap.get(key);

            if (o == null) {
                throw new AppException(
                        "INVALID_OFFERING",
                        "Offering not found",
                        item.getOfferingId()
                );
            }

            // ── visibility checks ──────────────────────
            if (!o.isVisible()) {
                throw new AppException(
                        "NOT_VISIBLE",
                        "Service is currently not active",
                        o.getId()
                );
            }

            if (!"ACTIVE".equals(o.getCategoryStatus())) {
                throw new AppException(
                        "CATEGORY_INACTIVE",
                        "Category inactive",
                        o.getCategoryId()
                );
            }

            if (!"ACTIVE".equals(o.getSubcategoryStatus())) {
                throw new AppException(
                        "SUBCATEGORY_INACTIVE",
                        "Subcategory inactive",
                        o.getSubCategoryId()
                );
            }

            // ── availability checks ────────────────────
            if (!availabilityMap.getOrDefault("OFFERING_" + o.getId(), true)) {
                throw new AppException(
                        "NOT_AVAILABLE",
                        "Offering not available in this location",
                        o.getId()
                );
            }

            if (!availabilityMap.getOrDefault("SUBCATEGORY_" + o.getSubCategoryId(), true)) {
                throw new AppException(
                        "NOT_AVAILABLE",
                        "Subcategory not available in this location",
                        o.getSubCategoryId()
                );
            }

            // ── pricing logic ──────────────────────────
            Extra selectedExtra;
            int unitPrice;

            if (o.getExtras() == null || o.getExtras().isEmpty()) {

                if (item.getExtraId() != null) {
                    throw new AppException(
                            "EXTRA_NOT_ALLOWED",
                            "This service does not support options",
                            o.getId()
                    );
                }

                unitPrice = o.getStartingPrice().intValue();
                selectedExtra = null;

            } else {

                selectedExtra = o.getExtras().get(item.getExtraId());

                if (selectedExtra == null) {
                    throw new AppException(
                            "INVALID_EXTRA",
                            "Invalid option selected",
                            item.getExtraId()
                    );
                }

                unitPrice = selectedExtra.getPrice();
            }

            // ── price + tax calculation ────────────────
            int quantity = item.getQuantity() <= 0 ? 1 : item.getQuantity();

            int totalPrice = unitPrice * quantity;
            int tax = (int) Math.round(totalPrice * 0.18);
            int finalPrice = totalPrice + tax;

            itemTotal += totalPrice;
            totalTax += tax;

            validatedItems.add(new CartItemValidated(
                    o.getId(),
                    item.getOfferingName(),
                    item.getOfferingExtraLabel(),
                    item.getExtraId(),
                    quantity,
                    unitPrice,
                    totalPrice,
                    tax,
                    finalPrice
            ));
        }

        int finalAmount = itemTotal + totalTax;

        return new CartSummary(validatedItems, itemTotal, totalTax, finalAmount);
    }
}