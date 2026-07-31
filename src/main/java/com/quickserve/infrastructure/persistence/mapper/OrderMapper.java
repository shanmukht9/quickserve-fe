package com.quickserve.infrastructure.persistence.mapper;

import com.quickserve.domain.entity.Order;
import com.quickserve.infrastructure.persistence.entity.OrderJpaEntity;

/**
 * Maps between Order domain entity and OrderJpaEntity.
 * Pure functions — no Spring dependencies.
 */
public class OrderMapper {

    private OrderMapper() {}

    public static OrderJpaEntity toJpa(Order o) {

        OrderJpaEntity e = new OrderJpaEntity();

        e.setId(o.getId());
        e.setCustomerId(o.getCustomerId());
        e.setPincode(o.getPincode());
        e.setCity(o.getCity());

        e.setOrderItems(o.getOrderItems());

        e.setFinalAmount(o.getFinalAmount());

        e.setScheduledTime(o.getScheduledTime());

        e.setPartnerId(o.getPartnerId());
        e.setAssignedAt(o.getAssignedAt());

        e.setStatus(o.getStatus().name());
        e.setPaymentStatus(o.getPaymentStatus().name());

        e.setPaymentRef(o.getPaymentRef());

        e.setCreatedAt(o.getCreatedAt());

        e.setAutoAssign(o.getAutoAssign());

        e.setEventStatusHistory(
                o.getEventStatusHistory()
        );

        return e;
    }

    public static Order toDomain(
            OrderJpaEntity e
    ) {

        return new Order(

                e.getId(),

                e.getCustomerId(),

                e.getPincode(),

                e.getCity(),

                e.getOrderItems(),

                e.getFinalAmount(),

                e.getScheduledTime(),

                Order.Status.valueOf(
                        e.getStatus()
                ),

                Order.PaymentStatus.valueOf(
                        e.getPaymentStatus()
                ),

                e.getPaymentRef(),

                e.getPartnerId(),

                e.getAssignedAt(),

                e.getCreatedAt(),

                e.getAutoAssign(),

                e.getEventStatusHistory()
        );
    }
}