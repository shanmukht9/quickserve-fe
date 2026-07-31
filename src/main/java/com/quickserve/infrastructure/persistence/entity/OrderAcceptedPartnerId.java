package com.quickserve.infrastructure.persistence.entity;

import java.io.Serializable;
import java.util.Objects;

public class OrderAcceptedPartnerId implements Serializable {

    private String orderId;
    private String partnerId;

    public OrderAcceptedPartnerId() {
    }

    public OrderAcceptedPartnerId(
            String orderId,
            String partnerId
    ) {
        this.orderId = orderId;
        this.partnerId = partnerId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderAcceptedPartnerId that)) return false;

        return Objects.equals(orderId, that.orderId)
                && Objects.equals(partnerId, that.partnerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, partnerId);
    }
}