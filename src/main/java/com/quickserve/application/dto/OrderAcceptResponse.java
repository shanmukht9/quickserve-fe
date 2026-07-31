package com.quickserve.application.dto;

public class OrderAcceptResponse {

    private boolean success;
    private String result;
    private String message;
    private String orderId;
    private String partnerId;

    public OrderAcceptResponse(
            boolean success,
            String result,
            String message,
            String orderId,
            String partnerId
    ) {
        this.success = success;
        this.result = result;
        this.message = message;
        this.orderId = orderId;
        this.partnerId = partnerId;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getResult() {
        return result;
    }

    public String getMessage() {
        return message;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getPartnerId() {
        return partnerId;
    }
}
