package com.quickserve.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Core domain entity representing an end user of the QuickServe platform.
 * This is a pure domain object — no JPA or framework annotations.
 */
public class EndUser {

    private final UUID id;
    private final String mobileNumber;
    private String name;

    // OTP state
    private String otp;
    private LocalDateTime otpExpiresAt;
    private boolean otpVerified;

    // Device info
    private String fcmToken;
    private String deviceId;
    private String platform;

    // Account state
    private boolean active;
    private LocalDateTime lastLoginAt;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** Full constructor used by mapper when loading from persistence. */
    public EndUser(UUID id, String mobileNumber, String name,
                   String otp, LocalDateTime otpExpiresAt, boolean otpVerified,
                   String fcmToken, String deviceId, String platform,
                   boolean active, LocalDateTime lastLoginAt,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.mobileNumber = mobileNumber;
        this.name = name;
        this.otp = otp;
        this.otpExpiresAt = otpExpiresAt;
        this.otpVerified = otpVerified;
        this.fcmToken = fcmToken;
        this.deviceId = deviceId;
        this.platform = platform;
        this.active = active;
        this.lastLoginAt = lastLoginAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Factory method for creating a brand-new user during OTP request. */
    public static EndUser createNew(String mobileNumber) {
        LocalDateTime now = LocalDateTime.now();
        return new EndUser(
                UUID.randomUUID(), mobileNumber, null,
                null, null, false,
                null, null, null,
                true, null,
                now, now
        );
    }

    // ── Domain behaviour ──────────────────────────────────────────────────────

    /** Stamps a freshly generated OTP and its expiry onto the user. */
    public void applyOtp(String otp, LocalDateTime expiresAt) {
        this.otp = otp;
        this.otpExpiresAt = expiresAt;
        this.otpVerified = false;
        this.updatedAt = LocalDateTime.now();
    }

    /** Marks the OTP as verified and records the login timestamp. */
    public void markOtpVerified() {
        this.otpVerified = true;
        this.lastLoginAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.otp = null;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public UUID getId()                       { return id; }
    public String getMobileNumber()           { return mobileNumber; }
    public String getName()                   { return name; }
    public String getOtp()                    { return otp; }
    public LocalDateTime getOtpExpiresAt()    { return otpExpiresAt; }
    public boolean isOtpVerified()            { return otpVerified; }
    public String getFcmToken()               { return fcmToken; }
    public String getDeviceId()               { return deviceId; }
    public String getPlatform()               { return platform; }
    public boolean isActive()                 { return active; }
    public LocalDateTime getLastLoginAt()     { return lastLoginAt; }
    public LocalDateTime getCreatedAt()       { return createdAt; }
    public LocalDateTime getUpdatedAt()       { return updatedAt; }
}