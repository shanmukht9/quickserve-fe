package com.quickserve.application.usecase;

import com.quickserve.application.dto.RefreshTokenRequest;
import com.quickserve.application.dto.RefreshTokenResponse;
import com.quickserve.application.usecase.RefreshTokenUseCase;
import com.quickserve.infrastructure.security.service.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class RefreshTokenUseCaseImpl implements RefreshTokenUseCase {

    private final JwtService jwtService;

    public RefreshTokenUseCaseImpl(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public RefreshTokenResponse execute(RefreshTokenRequest request) {

        String token = request.getRefreshToken();

        // Validate signature + expiry
        if (!jwtService.validateToken(token)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
        }

        // Must be a refresh token, not an access token
        if (!jwtService.isRefreshToken(token)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Provided token is not a refresh token");
        }

        // Rotate — issue a fresh pair
        UUID userId = jwtService.extractUserId(token);

        return new RefreshTokenResponse(
                jwtService.generateAccessToken(userId),
                jwtService.generateRefreshToken(userId)
        );
    }
}