package com.quickserve.domain.entity;

public class RazorpayOrderData {


    private String razorpayOrderId;

    private Integer amount;

    private String currency;

    public RazorpayOrderData() {
    }

    public RazorpayOrderData(
            String razorpayOrderId,
            Integer amount,
            String currency
    ) {
        this.razorpayOrderId = razorpayOrderId;
        this.amount = amount;
        this.currency = currency;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public void setRazorpayOrderId(
            String razorpayOrderId
    ) {
        this.razorpayOrderId = razorpayOrderId;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }


}
