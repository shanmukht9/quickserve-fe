package com.quickserve.application.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**

 * Response returned by POST /api/v1/orders/place.
 *
 * For COD:
 * * dispatch starts immediately
 *
 * For ONLINE payments:
 * * frontend opens Razorpay checkout
 * * webhook later confirms payment
 */
public class PlaceOrderResponse {

    private final String orderId;

    private final String status;

    private final int finalAmount;

    private final Boolean paymentRequired;

    private final String paymentStatus;

    private final String razorpayOrderId;

    private final String razorpayKey;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime scheduledTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime createdAt;

    public PlaceOrderResponse(
            String orderId,
            String status,
            int finalAmount,
            Boolean paymentRequired,
            String paymentStatus,
            String razorpayOrderId,
            String razorpayKey,
            LocalDateTime scheduledTime,
            LocalDateTime createdAt
    ) {


        this.orderId = orderId;
        this.status = status;
        this.finalAmount = finalAmount;
        this.paymentRequired = paymentRequired;
        this.paymentStatus = paymentStatus;
        this.razorpayOrderId = razorpayOrderId;
        this.razorpayKey = razorpayKey;
        this.scheduledTime = scheduledTime;
        this.createdAt = createdAt;


    }

    public String getOrderId() {
        return orderId;
    }

    public String getStatus() {
        return status;
    }

    public int getFinalAmount() {
        return finalAmount;
    }

    public Boolean getPaymentRequired() {
        return paymentRequired;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public String getRazorpayKey() {
        return razorpayKey;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
