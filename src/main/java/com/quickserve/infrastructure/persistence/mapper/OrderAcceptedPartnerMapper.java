package com.quickserve.infrastructure.persistence.mapper;

import com.quickserve.domain.entity.OrderAcceptedPartner;
import com.quickserve.infrastructure.persistence.entity.OrderAcceptedPartnerJpaEntity;

public final class OrderAcceptedPartnerMapper {

    private OrderAcceptedPartnerMapper() {
    }

    public static OrderAcceptedPartnerJpaEntity toJpa(
            OrderAcceptedPartner domain
    ) {
        OrderAcceptedPartnerJpaEntity entity =
                new OrderAcceptedPartnerJpaEntity();

        entity.setOrderId(domain.getOrderId());
        entity.setPartnerId(domain.getPartnerId());
        entity.setAcceptedAt(domain.getAcceptedAt());

        return entity;
    }

    public static OrderAcceptedPartner toDomain(
            OrderAcceptedPartnerJpaEntity entity
    ) {
        return new OrderAcceptedPartner(
                entity.getOrderId(),
                entity.getPartnerId(),
                entity.getAcceptedAt()
        );
    }
}