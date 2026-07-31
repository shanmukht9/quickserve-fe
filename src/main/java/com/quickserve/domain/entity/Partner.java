package com.quickserve.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Partner {

    private final String partnerId;
    private final String fullName;
    private final String phoneNumber;
    private final String email;
    private final String gender;
    private final LocalDate dob;
    private final String city;
    private final String area;
    private final String pincode;
    private final String address;
    private final String pincodesServing;
    private final String subcategoryIds;
    private final Integer experienceYears;
    private final LocalDate onboardingDate;
    private final String verificationStatus;
    private final String backgroundCheck;
    private final String activeStatus;
    private final String emergencyContact;
    private final LocalDateTime createdAt;
    private final BigDecimal rating;
    private final BigDecimal compositeScore;

    public Partner(
            String partnerId,
            String fullName,
            String phoneNumber,
            String email,
            String gender,
            LocalDate dob,
            String city,
            String area,
            String pincode,
            String address,
            String pincodesServing,
            String subcategoryIds,
            Integer experienceYears,
            LocalDate onboardingDate,
            String verificationStatus,
            String backgroundCheck,
            String activeStatus,
            String emergencyContact,
            LocalDateTime createdAt,
            BigDecimal rating,
            BigDecimal compositeScore
    ) {
        this.partnerId = partnerId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.gender = gender;
        this.dob = dob;
        this.city = city;
        this.area = area;
        this.pincode = pincode;
        this.address = address;
        this.pincodesServing = pincodesServing;
        this.subcategoryIds = subcategoryIds;
        this.experienceYears = experienceYears;
        this.onboardingDate = onboardingDate;
        this.verificationStatus = verificationStatus;
        this.backgroundCheck = backgroundCheck;
        this.activeStatus = activeStatus;
        this.emergencyContact = emergencyContact;
        this.createdAt = createdAt;
        this.rating = rating;
        this.compositeScore = compositeScore;
    }

    public String getPartnerId() { return partnerId; }
    public String getFullName() { return fullName; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail() { return email; }
    public String getGender() { return gender; }
    public LocalDate getDob() { return dob; }
    public String getCity() { return city; }
    public String getArea() { return area; }
    public String getPincode() { return pincode; }
    public String getAddress() { return address; }
    public String getPincodesServing() { return pincodesServing; }
    public String getSubcategoryIds() { return subcategoryIds; }
    public Integer getExperienceYears() { return experienceYears; }
    public LocalDate getOnboardingDate() { return onboardingDate; }
    public String getVerificationStatus() { return verificationStatus; }
    public String getBackgroundCheck() { return backgroundCheck; }
    public String getActiveStatus() { return activeStatus; }
    public String getEmergencyContact() { return emergencyContact; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public BigDecimal getRating() { return rating; }
    public BigDecimal getCompositeScore() { return compositeScore; }
}