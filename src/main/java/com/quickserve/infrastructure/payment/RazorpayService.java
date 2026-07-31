package com.quickserve.infrastructure.payment;

import com.quickserve.domain.entity.RazorpayOrderData;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RazorpayService {

    private final RazorpayClient razorpayClient;

    @Value("${razorpay.key.secret}")
    private String razorpaySecret;

    @Value("${razorpay.webhook.secret}")
    private String webhookSecret;

    public RazorpayService(
            RazorpayClient razorpayClient
    ) {
        this.razorpayClient = razorpayClient;
    }

    public RazorpayOrderData createOrder(
            Integer amount,
            String currency,
            String receipt
    ) {

        try {

            JSONObject options =
                    new JSONObject();

            options.put(
                    "amount",
                    amount * 100
            );

            options.put(
                    "currency",
                    currency
            );

            options.put(
                    "receipt",
                    receipt
            );

            Order razorpayOrder =
                    razorpayClient
                            .orders
                            .create(options);

            return new RazorpayOrderData(
                    razorpayOrder.get("id"),
                    amount,
                    currency
            );

        } catch (Exception ex) {

            throw new RuntimeException(
                    "Failed to create Razorpay order",
                    ex
            );
        }
    }

    public boolean verifyCheckoutSignature(
            String razorpayOrderId,
            String razorpayPaymentId,
            String razorpaySignature
    ) {

        try {

            String payload =
                    razorpayOrderId
                            + "|"
                            + razorpayPaymentId;

            return Utils.verifySignature(
                    payload,
                    razorpaySignature,
                    razorpaySecret
            );

        } catch (Exception ex) {

            return false;
        }
    }

    public boolean verifyWebhookSignature(
            String requestBody,
            String webhookSignature
    ) {

        try {

            return Utils.verifyWebhookSignature(
                    requestBody,
                    webhookSignature,
                    webhookSecret
            );

        } catch (Exception ex) {

            return false;
        }
    }
}