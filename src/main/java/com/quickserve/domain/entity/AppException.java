package com.quickserve.domain.entity;

/**
 * Custom business exception for domain-level validation errors.
 * Used to send structured error responses to frontend.
 */
public class AppException extends RuntimeException {

    private final String errorCode;
    private final String details;

    public AppException(String errorCode, String message, String details) {
        super(message);
        this.errorCode = errorCode;
        this.details = details;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getDetails() {
        return details;
    }
}