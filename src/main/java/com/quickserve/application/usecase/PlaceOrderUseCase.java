package com.quickserve.application.usecase;

import com.quickserve.application.dto.PlaceOrderRequest;
import com.quickserve.application.dto.PlaceOrderResponse;

import java.util.UUID;

public interface PlaceOrderUseCase {

    /**
     * Saves the order to MySQL, marks it DISPATCHING,
     * publishes the SQS dispatch message, and returns.
     *
     * All partner matching, Redis caching, and Firestore updates
     * are handled downstream by AWS Lambda.
     */
    PlaceOrderResponse execute(PlaceOrderRequest request, UUID customerId);
}