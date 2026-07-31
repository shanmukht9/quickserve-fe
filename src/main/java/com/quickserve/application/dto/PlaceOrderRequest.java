package com.quickserve.application.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Request body for POST /api/v1/orders/place
 */
public class PlaceOrderRequest {


    @NotBlank(message = "pincode is required")
    private String pincode;

    @NotBlank(message = "city is required")
    private String city;


    @NotNull(message = "items are required")
    @Valid
    private List<OrderItemRequest> items;

    /**
     * Grand total after summing all items.
     */
    @NotNull(message = "finalAmount is required")
    private Integer finalAmount;

    @NotNull(message = "scheduledTime is required")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime scheduledTime;

    @NotBlank(message = "paymentMethod is required")
    private String paymentMethod;

    private Boolean autoAssign;

    // ── Getters / Setters ─────────────────────────────


    public String getPincode() {
        return pincode;
    }

    public void setPincode(
            String pincode
    ) {
        this.pincode = pincode;
    }

    public String getCity() {
        return city;
    }

    public void setCity(
            String city
    ) {
        this.city = city;
    }


    public List<OrderItemRequest> getItems() {
        return items;
    }

    public void setItems(
            List<OrderItemRequest> items
    ) {
        this.items = items;
    }

    public Integer getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(
            Integer finalAmount
    ) {
        this.finalAmount = finalAmount;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(
            LocalDateTime scheduledTime
    ) {
        this.scheduledTime = scheduledTime;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(
            String paymentMethod
    ) {
        this.paymentMethod = paymentMethod;
    }

    public Boolean getAutoAssign() {
        return autoAssign;
    }

    public void setAutoAssign(
            Boolean autoAssign
    ) {
        this.autoAssign = autoAssign;
    }
}