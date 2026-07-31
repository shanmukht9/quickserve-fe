package com.quickserve.application.usecase;

import com.quickserve.application.dto.VerifyOtpRequest;
import com.quickserve.application.dto.VerifyOtpResponse;

public interface VerifyOtpUseCase {

    VerifyOtpResponse execute(VerifyOtpRequest request);
}