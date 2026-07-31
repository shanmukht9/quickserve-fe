package com.quickserve.application.dto;

public class RequestOtpResponse {

    private String message;

    public RequestOtpResponse() {}

    public RequestOtpResponse(String message) {
        this.message = message;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}