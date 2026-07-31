package com.quickserve.infrastructure.persistence.mapper;

import com.quickserve.domain.entity.Payment;
import com.quickserve.infrastructure.persistence.entity.PaymentJpaEntity;

public class PaymentMapper {

    private PaymentMapper() {
    }

    public static Payment toDomain(
            PaymentJpaEntity entity
    ) {

        if (entity == null) {
            return null;
        }

        Payment payment = new Payment();

        payment.setPaymentId(entity.getPaymentId());
        payment.setOrderId(entity.getOrderId());
        payment.setRazorpayOrderId(
                entity.getRazorpayOrderId()
        );
        payment.setRazorpayPaymentId(
                entity.getRazorpayPaymentId()
        );
        payment.setRazorpaySignature(
                entity.getRazorpaySignature()
        );
        payment.setPaymentMethod(
                entity.getPaymentMethod()
        );
        payment.setAmount(entity.getAmount());
        payment.setCurrency(entity.getCurrency());
        payment.setPaymentStatus(
                entity.getPaymentStatus()
        );
        payment.setGatewayName(
                entity.getGatewayName()
        );
        payment.setWebhookReceived(
                entity.getWebhookReceived()
        );
        payment.setFailureReason(
                entity.getFailureReason()
        );
        payment.setCreatedAt(
                entity.getCreatedAt()
        );
        payment.setUpdatedAt(
                entity.getUpdatedAt()
        );

        return payment;
    }

    public static PaymentJpaEntity toJpa(
            Payment payment
    ) {

        if (payment == null) {
            return null;
        }

        PaymentJpaEntity entity =
                new PaymentJpaEntity();

        entity.setPaymentId(
                payment.getPaymentId()
        );
        entity.setOrderId(
                payment.getOrderId()
        );
        entity.setRazorpayOrderId(
                payment.getRazorpayOrderId()
        );
        entity.setRazorpayPaymentId(
                payment.getRazorpayPaymentId()
        );
        entity.setRazorpaySignature(
                payment.getRazorpaySignature()
        );
        entity.setPaymentMethod(
                payment.getPaymentMethod()
        );
        entity.setAmount(
                payment.getAmount()
        );
        entity.setCurrency(
                payment.getCurrency()
        );
        entity.setPaymentStatus(
                payment.getPaymentStatus()
        );
        entity.setGatewayName(
                payment.getGatewayName()
        );
        entity.setWebhookReceived(
                payment.getWebhookReceived()
        );
        entity.setFailureReason(
                payment.getFailureReason()
        );
        entity.setCreatedAt(
                payment.getCreatedAt()
        );
        entity.setUpdatedAt(
                payment.getUpdatedAt()
        );

        return entity;
    }
}