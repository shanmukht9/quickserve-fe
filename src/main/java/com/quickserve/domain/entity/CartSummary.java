package com.quickserve.domain.entity;

import java.util.List;

public class CartSummary {

    private final List<CartItemValidated> items;
    private final int itemTotal;
    private final int totalTax;
    private final int finalAmount;

    public CartSummary(List<CartItemValidated> items,
                       int itemTotal,
                       int totalTax,
                       int finalAmount) {
        this.items = items;
        this.itemTotal = itemTotal;
        this.totalTax = totalTax;
        this.finalAmount = finalAmount;
    }

    public List<CartItemValidated> getItems() { return items; }
    public int getItemTotal() { return itemTotal; }
    public int getTotalTax() { return totalTax; }
    public int getFinalAmount() { return finalAmount; }
}