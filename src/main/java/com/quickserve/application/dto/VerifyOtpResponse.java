package com.quickserve.application.dto;

public class VerifyOtpResponse {

    private String accessToken;
    private String refreshToken;
    private String userId;

    public VerifyOtpResponse() {}

    public VerifyOtpResponse(String accessToken, String refreshToken) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }

}