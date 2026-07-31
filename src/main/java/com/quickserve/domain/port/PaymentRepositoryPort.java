package com.quickserve.domain.port;

import com.quickserve.domain.entity.Payment;

import java.util.Optional;

public interface PaymentRepositoryPort {

    Payment save(Payment payment);

    Optional<Payment> findByPaymentId(String paymentId);

    Optional<Payment> getByOrderId(String orderId);

    Optional<Payment> fetchByRazorpayOrderId(
            String razorpayOrderId
    );
}