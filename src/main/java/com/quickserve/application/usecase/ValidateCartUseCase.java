package com.quickserve.application.usecase;

import com.quickserve.application.dto.CartItemRequest;
import com.quickserve.domain.entity.CartSummary;

import java.util.List;

public interface ValidateCartUseCase {

    /**
     * Validates cart items and returns pricing summary
     *
     * @param items    list of cart items (offeringId + extra + quantity)
     * @param city     city (needed for offering cache)
     * @param pincode  pincode (needed for availability)
     * @return CartSummary with item-level tax + total tax
     */
    CartSummary execute(List<CartItemRequest> items, String city, String pincode);
}