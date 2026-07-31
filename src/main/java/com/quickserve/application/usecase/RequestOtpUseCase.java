package com.quickserve.application.usecase;

import com.quickserve.application.dto.RequestOtpRequest;
import com.quickserve.application.dto.RequestOtpResponse;

public interface RequestOtpUseCase {

    RequestOtpResponse execute(RequestOtpRequest request);
}