package com.quickserve.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "partners")
public class PartnerJpaEntity {

    @Id
    @Column(name = "partner_id", length = 10, nullable = false)
    private String partnerId;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "phone_number", nullable = false, length = 10)
    private String phoneNumber;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "gender", nullable = false, length = 1)
    private String gender;

    @Column(name = "dob")
    private LocalDate dob;

    @Column(name = "city", length = 50)
    private String city;

    @Column(name = "area", length = 100)
    private String area;

    @Column(name = "pincode", length = 6)
    private String pincode;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "pincodes_serving", length = 255)
    private String pincodesServing;

    @Column(name = "subcategory_ids", columnDefinition = "TEXT")
    private String subcategoryIds;

    @Column(name = "experience_years")
    private Integer experienceYears;

    @Column(name = "onboarding_date")
    private LocalDate onboardingDate;

    @Column(name = "verification_status", length = 10)
    private String verificationStatus;

    @Column(name = "background_check", length = 10)
    private String backgroundCheck;

    @Column(name = "active_status", length = 10)
    private String activeStatus;

    @Column(name = "emergency_contact", length = 10)
    private String emergencyContact;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "rating", precision = 3, scale = 2)
    private BigDecimal rating;

    @Column(name = "composite_score", precision = 3, scale = 2)
    private BigDecimal compositeScore;

    public String getPartnerId() { return partnerId; }
    public void setPartnerId(String partnerId) { this.partnerId = partnerId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPincodesServing() { return pincodesServing; }
    public void setPincodesServing(String pincodesServing) { this.pincodesServing = pincodesServing; }

    public String getSubcategoryIds() { return subcategoryIds; }
    public void setSubcategoryIds(String subcategoryIds) { this.subcategoryIds = subcategoryIds; }

    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }

    public LocalDate getOnboardingDate() { return onboardingDate; }
    public void setOnboardingDate(LocalDate onboardingDate) { this.onboardingDate = onboardingDate; }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }

    public String getBackgroundCheck() { return backgroundCheck; }
    public void setBackgroundCheck(String backgroundCheck) { this.backgroundCheck = backgroundCheck; }

    public String getActiveStatus() { return activeStatus; }
    public void setActiveStatus(String activeStatus) { this.activeStatus = activeStatus; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }

    public BigDecimal getCompositeScore() { return compositeScore; }
    public void setCompositeScore(BigDecimal compositeScore) { this.compositeScore = compositeScore; }
}