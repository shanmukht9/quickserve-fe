package com.quickserve.infrastructure.persistence.jpa;

import com.quickserve.infrastructure.persistence.entity.PaymentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentJpaRepository
        extends JpaRepository<PaymentJpaEntity, String> {

    Optional<PaymentJpaEntity>
    findByRazorpayOrderId(String razorpayOrderId);

    Optional<PaymentJpaEntity>
    findByOrderId(String orderId);
}