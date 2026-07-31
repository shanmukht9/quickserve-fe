package com.quickserve.application.usecase;

import com.quickserve.application.dto.RefreshTokenRequest;
import com.quickserve.application.dto.RefreshTokenResponse;

public interface RefreshTokenUseCase {

    RefreshTokenResponse execute(RefreshTokenRequest request);
}