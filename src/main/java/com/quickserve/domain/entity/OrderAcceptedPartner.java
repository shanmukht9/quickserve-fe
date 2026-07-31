package com.quickserve.domain.entity;

import java.time.LocalDateTime;

public class OrderAcceptedPartner {

    private final String orderId;
    private final String partnerId;
    private final LocalDateTime acceptedAt;

    public OrderAcceptedPartner(
            String orderId,
            String partnerId,
            LocalDateTime acceptedAt
    ) {
        this.orderId = orderId;
        this.partnerId = partnerId;
        this.acceptedAt = acceptedAt;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getPartnerId() {
        return partnerId;
    }

    public LocalDateTime getAcceptedAt() {
        return acceptedAt;
    }
}