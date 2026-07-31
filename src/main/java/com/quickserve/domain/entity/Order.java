package com.quickserve.domain.entity;

import java.time.LocalDateTime;

public class Order {

    public enum Status {
        PENDING,
        DISPATCHING,
        PARTNER_ASSIGNED,
        PARTNER_CONFIRMED,
        SERVICE_ONGOING,
        COMPLETED,
        CANCELLED
    }

    public enum PaymentStatus {
        PENDING,
        PAID,
        AWAITING,
        FAILED
    }

    private final String id;
    private final String customerId;
    private final String pincode;
    private final String city;

    /**
     * Complete cart snapshot.
     * Stored as JSON in order_items column.
     */
    private final String orderItems;

    private final int finalAmount;

    private final LocalDateTime scheduledTime;

    private String partnerId;
    private Status status;
    private PaymentStatus paymentStatus;
    private String paymentRef;
    private LocalDateTime assignedAt;

    private String eventStatusHistory;

    private final LocalDateTime createdAt;
    private final Boolean autoAssign;

    public Order(
            String id,
            String customerId,
            String pincode,
            String city,
            String orderItems,
            int finalAmount,
            LocalDateTime scheduledTime,
            Status status,
            PaymentStatus paymentStatus,
            String paymentRef,
            String partnerId,
            LocalDateTime assignedAt,
            LocalDateTime createdAt,
            Boolean autoAssign,
            String eventStatusHistory
    ) {

        this.id = id;
        this.customerId = customerId;
        this.pincode = pincode;
        this.city = city;

        this.orderItems = orderItems;

        this.finalAmount = finalAmount;

        this.scheduledTime = scheduledTime;

        this.status = status;
        this.paymentStatus = paymentStatus;
        this.paymentRef = paymentRef;

        this.partnerId = partnerId;
        this.assignedAt = assignedAt;

        this.createdAt = createdAt;
        this.autoAssign = autoAssign;

        this.eventStatusHistory = eventStatusHistory;
    }

    public void markDispatching() {

        if (this.status != Status.PENDING) {
            throw new IllegalStateException(
                    "Order must be PENDING to start dispatching. Current: "
                            + this.status
            );
        }

        this.status = Status.DISPATCHING;
    }

    public void assignPartner(String partnerId) {

        if (this.status != Status.DISPATCHING) {
            throw new IllegalStateException(
                    "Cannot assign partner when order is in state: "
                            + this.status
            );
        }

        this.partnerId = partnerId;
        this.status = Status.PARTNER_ASSIGNED;
    }

    public void confirmByPartner() {

        if (this.status != Status.PARTNER_ASSIGNED) {
            throw new IllegalStateException(
                    "Cannot confirm — partner not yet assigned. Current: "
                            + this.status
            );
        }

        this.status = Status.PARTNER_CONFIRMED;
    }

    public void markOngoing() {

        if (this.status != Status.PARTNER_CONFIRMED) {
            throw new IllegalStateException(
                    "Cannot mark ongoing before partner confirms. Current: "
                            + this.status
            );
        }

        this.status = Status.SERVICE_ONGOING;
    }

    public void complete() {

        if (this.status != Status.SERVICE_ONGOING) {
            throw new IllegalStateException(
                    "Cannot complete — service not yet ongoing. Current: "
                            + this.status
            );
        }

        this.status = Status.COMPLETED;
    }

    public void cancel() {

        if (this.status == Status.COMPLETED) {
            throw new IllegalStateException(
                    "Cannot cancel a completed order."
            );
        }

        this.status = Status.CANCELLED;
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getPincode() {
        return pincode;
    }

    public String getCity() {
        return city;
    }

    public String getOrderItems() {
        return orderItems;
    }

    public int getFinalAmount() {
        return finalAmount;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public String getPartnerId() {
        return partnerId;
    }

    public Status getStatus() {
        return status;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public String getPaymentRef() {
        return paymentRef;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Boolean getAutoAssign() {
        return autoAssign;
    }

    public String getEventStatusHistory() {
        return eventStatusHistory;
    }
}