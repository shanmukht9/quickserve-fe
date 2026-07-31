package com.quickserve.infrastructure.persistence.adapter;

import com.quickserve.domain.entity.OrderAcceptedPartner;
import com.quickserve.domain.port.OrderAcceptedPartnerRepositoryPort;
import com.quickserve.infrastructure.persistence.jpa.OrderAcceptedPartnerJpaRepository;
import com.quickserve.infrastructure.persistence.mapper.OrderAcceptedPartnerMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class OrderAcceptedPartnerPersistenceAdapter
        implements OrderAcceptedPartnerRepositoryPort {

    private final OrderAcceptedPartnerJpaRepository jpa;

    public OrderAcceptedPartnerPersistenceAdapter(
            OrderAcceptedPartnerJpaRepository jpa
    ) {
        this.jpa = jpa;
    }

    @Override
    public OrderAcceptedPartner save(
            OrderAcceptedPartner acceptedPartner
    ) {
        return OrderAcceptedPartnerMapper.toDomain(
                jpa.save(
                        OrderAcceptedPartnerMapper.toJpa(acceptedPartner)
                )
        );
    }

    @Override
    public List<OrderAcceptedPartner> findByOrderId(
            String orderId
    ) {
        return jpa.findByOrderIdOrderByAcceptedAtAsc(orderId)
                .stream()
                .map(OrderAcceptedPartnerMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<OrderAcceptedPartner> findFirstAcceptedPartner(
            String orderId
    ) {
        return jpa.findFirstByOrderIdOrderByAcceptedAtAsc(orderId)
                .map(OrderAcceptedPartnerMapper::toDomain);
    }
}