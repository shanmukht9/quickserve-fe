package com.quickserve.infrastructure.persistence.adapter;

import com.quickserve.domain.entity.Payment;
import com.quickserve.domain.port.PaymentRepositoryPort;
import com.quickserve.infrastructure.persistence.entity.PaymentJpaEntity;
import com.quickserve.infrastructure.persistence.jpa.PaymentJpaRepository;
import com.quickserve.infrastructure.persistence.mapper.PaymentMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PaymentPersistenceAdapter
        implements PaymentRepositoryPort {

    private final PaymentJpaRepository
            paymentJpaRepository;

    public PaymentPersistenceAdapter(
            PaymentJpaRepository paymentJpaRepository
    ) {
        this.paymentJpaRepository =
                paymentJpaRepository;
    }

    @Override
    public Payment save(Payment payment) {

        PaymentJpaEntity entity =
                PaymentMapper.toJpa(payment);

        PaymentJpaEntity saved =
                paymentJpaRepository.save(entity);

        return PaymentMapper.toDomain(saved);
    }

    @Override
    public Optional<Payment> findByPaymentId(
            String paymentId
    ) {

        return paymentJpaRepository
                .findById(paymentId)
                .map(PaymentMapper::toDomain);
    }

    @Override
    public Optional<Payment> getByOrderId(
            String orderId
    ) {

        return paymentJpaRepository
                .findByOrderId(orderId)
                .map(PaymentMapper::toDomain);
    }

    @Override
    public Optional<Payment>
    fetchByRazorpayOrderId(
            String razorpayOrderId
    ) {

        return paymentJpaRepository
                .findByRazorpayOrderId(
                        razorpayOrderId
                )
                .map(PaymentMapper::toDomain);
    }
}