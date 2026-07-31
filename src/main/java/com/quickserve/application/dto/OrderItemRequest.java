package com.quickserve.application.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class OrderItemRequest {

    @NotBlank(message = "subcategoryId is required")
    private String subcategoryId;

    @NotBlank(message = "offeringId is required")
    private String offeringId;

    @NotBlank(message = "priceId is required")
    private String priceId;

    @NotBlank(message = "label is required")
    private String label;

    @Min(
            value = 1,
            message = "quantity must be at least 1"
    )
    private int quantity;

    @NotNull
    private Integer unitPrice;

    @NotNull
    private Integer totalPrice;

    @NotNull
    private Integer tax;

    @NotNull
    private Integer finalPrice;

    public String getSubcategoryId() {
        return subcategoryId;
    }

    public void setSubcategoryId(
            String subcategoryId
    ) {
        this.subcategoryId = subcategoryId;
    }

    public String getOfferingId() {
        return offeringId;
    }

    public void setOfferingId(
            String offeringId
    ) {
        this.offeringId = offeringId;
    }

    public String getPriceId() {
        return priceId;
    }

    public void setPriceId(
            String priceId
    ) {
        this.priceId = priceId;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(
            String label
    ) {
        this.label = label;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(
            int quantity
    ) {
        this.quantity = quantity;
    }

    public Integer getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(
            Integer unitPrice
    ) {
        this.unitPrice = unitPrice;
    }

    public Integer getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(
            Integer totalPrice
    ) {
        this.totalPrice = totalPrice;
    }

    public Integer getTax() {
        return tax;
    }

    public void setTax(
            Integer tax
    ) {
        this.tax = tax;
    }

    public Integer getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(
            Integer finalPrice
    ) {
        this.finalPrice = finalPrice;
    }
}