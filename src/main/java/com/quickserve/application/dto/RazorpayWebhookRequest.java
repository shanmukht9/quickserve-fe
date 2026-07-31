package com.quickserve.application.dto;

public class RazorpayWebhookRequest {


    private String razorpayOrderId;

    private String razorpayPaymentId;

    private String razorpaySignature;

    public RazorpayWebhookRequest() {
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public void setRazorpayOrderId(
            String razorpayOrderId
    ) {
        this.razorpayOrderId =
                razorpayOrderId;
    }

    public String getRazorpayPaymentId() {
        return razorpayPaymentId;
    }

    public void setRazorpayPaymentId(
            String razorpayPaymentId
    ) {
        this.razorpayPaymentId =
                razorpayPaymentId;
    }

    public String getRazorpaySignature() {
        return razorpaySignature;
    }

    public void setRazorpaySignature(
            String razorpaySignature
    ) {
        this.razorpaySignature =
                razorpaySignature;
    }


}
