package com.quickserve.infrastructure.persistence.adapter;

import com.quickserve.domain.entity.Order;
import com.quickserve.domain.port.OrderRepositoryPort;
import com.quickserve.infrastructure.persistence.entity.OrderJpaEntity;
import com.quickserve.infrastructure.persistence.jpa.OrderJpaRepository;
import com.quickserve.infrastructure.persistence.mapper.OrderMapper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class OrderPersistenceAdapter implements OrderRepositoryPort {

    private final OrderJpaRepository jpa;

    public OrderPersistenceAdapter(OrderJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    @Transactional
    public Order save(Order order) {
        OrderJpaEntity saved = jpa.save(OrderMapper.toJpa(order));
        return OrderMapper.toDomain(saved);
    }

    @Override
    public Optional<Order> findById(String orderId) {
        return jpa.findById(orderId).map(OrderMapper::toDomain);
    }


    @Override
    @Transactional
    public void updateStatus(String orderId, Order.Status status) {
        jpa.updateStatus(orderId, status.name());
    }


    @Override
    @Transactional
    public int assignPartnerAtomically(
            String orderId,
            String partnerId,
            LocalDateTime scheduledTime
    ) {
        return jpa.assignPartnerAtomically(
                orderId,
                partnerId,
                Order.Status.PARTNER_ASSIGNED.name(),
                scheduledTime,
                LocalDateTime.now()
        );
    }
}


// presentation -- usecase  -- it implements db methods defined in port(interface)
// usecase -- it imports your repository inteface and calls the method
// this method -- would obviosuly be implemented by the adapter -- and within the overriden method it would call
// jpa methods if needed