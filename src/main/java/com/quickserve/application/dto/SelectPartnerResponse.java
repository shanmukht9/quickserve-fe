package com.quickserve.application.dto;

public class SelectPartnerResponse {

    private final boolean success;
    private final String result;
    private final String message;
    private final String orderId;
    private final String partnerId;

    public SelectPartnerResponse(
            boolean success,
            String result,
            String message,
            String orderId,
            String partnerId
    ) {
        this.success   = success;
        this.result    = result;
        this.message   = message;
        this.orderId   = orderId;
        this.partnerId = partnerId;
    }

    public boolean isSuccess()   { return success; }
    public String getResult()    { return result; }
    public String getMessage()   { return message; }
    public String getOrderId()   { return orderId; }
    public String getPartnerId() { return partnerId; }
}