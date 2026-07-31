package com.quickserve.domain.port;

import com.quickserve.domain.entity.OrderAcceptedPartner;

import java.util.List;
import java.util.Optional;

public interface OrderAcceptedPartnerRepositoryPort {

    OrderAcceptedPartner save(OrderAcceptedPartner acceptedPartner);

    List<OrderAcceptedPartner> findByOrderId(String orderId);

    Optional<OrderAcceptedPartner> findFirstAcceptedPartner(String orderId);
}