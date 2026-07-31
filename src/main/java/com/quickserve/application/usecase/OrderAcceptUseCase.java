package com.quickserve.application.usecase;

import com.quickserve.application.dto.OrderAcceptRequest;
import com.quickserve.application.dto.OrderAcceptResponse;

public interface OrderAcceptUseCase {

    OrderAcceptResponse execute(
            OrderAcceptRequest request
    );
}