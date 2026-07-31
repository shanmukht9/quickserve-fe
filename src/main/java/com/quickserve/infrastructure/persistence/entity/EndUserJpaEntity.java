package com.quickserve.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * JPA entity that maps to the {@code end_users} table.
 * Kept entirely in the infrastructure layer — the domain never sees this class.
 */
@Entity
@Table(name = "end_users")
public class EndUserJpaEntity {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "mobile_number", length = 15, nullable = false, unique = true)
    private String mobileNumber;

    @Column(name = "name", length = 255)
    private String name;

    @Column(name = "otp", length = 10)
    private String otp;

    @Column(name = "otp_expires_at")
    private LocalDateTime otpExpiresAt;

    @Column(name = "otp_verified", nullable = false)
    private boolean otpVerified;

    @Column(name = "fcm_token", columnDefinition = "TEXT")
    private String fcmToken;

    @Column(name = "device_id", length = 255)
    private String deviceId;

    @Column(name = "platform", length = 20)
    private String platform;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // ── JPA requires a no-arg constructor ────────────────────────────────────
    public EndUserJpaEntity() {}

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public String getId()                          { return id; }
    public void setId(String id)                   { this.id = id; }

    public String getMobileNumber()                { return mobileNumber; }
    public void setMobileNumber(String v)          { this.mobileNumber = v; }

    public String getName()                        { return name; }
    public void setName(String v)                  { this.name = v; }

    public String getOtp()                         { return otp; }
    public void setOtp(String v)                   { this.otp = v; }

    public LocalDateTime getOtpExpiresAt()         { return otpExpiresAt; }
    public void setOtpExpiresAt(LocalDateTime v)   { this.otpExpiresAt = v; }

    public boolean isOtpVerified()                 { return otpVerified; }
    public void setOtpVerified(boolean v)          { this.otpVerified = v; }

    public String getFcmToken()                    { return fcmToken; }
    public void setFcmToken(String v)              { this.fcmToken = v; }

    public String getDeviceId()                    { return deviceId; }
    public void setDeviceId(String v)              { this.deviceId = v; }

    public String getPlatform()                    { return platform; }
    public void setPlatform(String v)              { this.platform = v; }

    public boolean isActive()                      { return active; }
    public void setActive(boolean v)               { this.active = v; }

    public LocalDateTime getLastLoginAt()          { return lastLoginAt; }
    public void setLastLoginAt(LocalDateTime v)    { this.lastLoginAt = v; }

    public LocalDateTime getCreatedAt()            { return createdAt; }
    public void setCreatedAt(LocalDateTime v)      { this.createdAt = v; }

    public LocalDateTime getUpdatedAt()            { return updatedAt; }
    public void setUpdatedAt(LocalDateTime v)      { this.updatedAt = v; }
}