package com.quickserve.application.usecase.impl;

import com.quickserve.application.dto.VerifyOtpRequest;
import com.quickserve.application.dto.VerifyOtpResponse;
import com.quickserve.application.usecase.VerifyOtpUseCase;
import com.quickserve.domain.entity.EndUser;
import com.quickserve.domain.port.EndUserRepository;
import com.quickserve.domain.entity.AppException;
import com.quickserve.infrastructure.security.service.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class VerifyOtpUseCaseImpl implements VerifyOtpUseCase {

    private final EndUserRepository endUserRepository;
    private final JwtService jwtService;

    public VerifyOtpUseCaseImpl(
            EndUserRepository endUserRepository,
            JwtService jwtService
    ) {
        this.endUserRepository = endUserRepository;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public VerifyOtpResponse execute(VerifyOtpRequest request) {

        validateMobileNumber(request.getMobileNumber());

        // 1. Find user
        EndUser user = endUserRepository
                .findByMobileNumber(request.getMobileNumber())
                .orElseThrow(() -> new AppException(
                        "USER_NOT_FOUND",
                        "Mobile number not registered",
                        request.getMobileNumber()
                ));

        // 2. Validate OTP value
        if (user.getOtp() == null){
            throw new AppException(
                    "INVALID_SESSION",
                    "Please Generate the OTP first",
                    ""
            );
        }
        if (!user.getOtp().equals(request.getOtp())) {
            throw new AppException(
                    "INVALID_OTP",
                    "Invalid OTP",
                    request.getOtp()
            );
        }

        // 3. Validate OTP expiry
        if (user.getOtpExpiresAt() == null
                || LocalDateTime.now().isAfter(user.getOtpExpiresAt())) {

            throw new AppException(
                    "OTP_EXPIRED",
                    "OTP has expired",
                    request.getOtp()
            );
        }

        // 4. Validate account is active
        if (!user.isActive()) {
            throw new AppException(
                    "ACCOUNT_INACTIVE",
                    "Account is inactive",
                    String.valueOf(user.getId())
            );
        }

        // 5. Mark verified + update last login
        user.markOtpVerified();
        endUserRepository.save(user);

        // 6. Issue token pair
        String accessToken = jwtService.generateAccessToken(user.getId());
        String refreshToken = jwtService.generateRefreshToken(user.getId());

        return new VerifyOtpResponse(
                accessToken,
                refreshToken);
    }

    private void validateMobileNumber(String mobileNumber) {

        if (mobileNumber == null || mobileNumber.isBlank()) {
            throw new AppException(
                    "MOBILE_NUMBER_REQUIRED",
                    "Mobile number is required",
                    null
            );
        }

        if (!mobileNumber.matches("^[6-9]\\d{9}$")) {
            throw new AppException(
                    "INVALID_MOBILE_NUMBER",
                    "Please enter a valid 10-digit mobile number",
                    mobileNumber
            );
        }
    }
}