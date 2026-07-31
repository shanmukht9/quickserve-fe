package com.quickserve.infrastructure.persistence.jpa;

import com.quickserve.infrastructure.persistence.entity.OrderAcceptedPartnerId;
import com.quickserve.infrastructure.persistence.entity.OrderAcceptedPartnerJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderAcceptedPartnerJpaRepository
        extends JpaRepository<
        OrderAcceptedPartnerJpaEntity,
        OrderAcceptedPartnerId> {

    List<OrderAcceptedPartnerJpaEntity>
    findByOrderIdOrderByAcceptedAtAsc(String orderId);

    Optional<OrderAcceptedPartnerJpaEntity>
    findFirstByOrderIdOrderByAcceptedAtAsc(String orderId);
}