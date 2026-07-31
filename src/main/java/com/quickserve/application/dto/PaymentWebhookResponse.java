package com.quickserve.application.dto;

public class PaymentWebhookResponse {

    private final boolean success;

    private final String message;

    private final String orderId;

    private final String paymentId;

    public PaymentWebhookResponse(
            boolean success,
            String message,
            String orderId,
            String paymentId
    ) {

        this.success = success;
        this.message = message;
        this.orderId = orderId;
        this.paymentId = paymentId;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getPaymentId() {
        return paymentId;
    }
}