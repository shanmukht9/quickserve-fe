package com.quickserve.presentation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickserve.application.dto.PaymentWebhookResponse;
import com.quickserve.application.dto.RazorpayWebhookRequest;
import com.quickserve.application.usecase.HandleRazorpayWebhookUseCase;
import com.quickserve.infrastructure.payment.RazorpayService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class PaymentWebhookController {

    private final HandleRazorpayWebhookUseCase
            handleRazorpayWebhookUseCase;

    private final ObjectMapper
            objectMapper;

    private final RazorpayService
            razorpayService;

    public PaymentWebhookController(

            HandleRazorpayWebhookUseCase
                    handleRazorpayWebhookUseCase,

            ObjectMapper objectMapper,

            RazorpayService razorpayService
    ) {

        this.handleRazorpayWebhookUseCase =
                handleRazorpayWebhookUseCase;

        this.objectMapper =
                objectMapper;

        this.razorpayService =
                razorpayService;
    }

    @PostMapping("/payments/webhook")
    public ResponseEntity<PaymentWebhookResponse> webhook(

            @RequestBody
            String body,

            @RequestHeader(
                    value = "X-Razorpay-Signature",
                    required = false
            )
            String signature
    ) {

        try {

            boolean valid =
                    razorpayService
                            .verifyWebhookSignature(
                                    body,
                                    signature
                            );

            if (!valid) {

                return ResponseEntity
                        .badRequest()
                        .build();
            }

            JsonNode root =
                    objectMapper
                            .readTree(body);

            String event =
                    root.get("event")
                            .asText();

            if (!"payment.captured"
                    .equals(event)) {

                return ResponseEntity
                        .ok()
                        .build();
            }

            JsonNode paymentEntity =
                    root
                            .get("payload")
                            .get("payment")
                            .get("entity");

            RazorpayWebhookRequest request =
                    new RazorpayWebhookRequest();

            request.setRazorpayOrderId(

                    paymentEntity
                            .get("order_id")
                            .asText()
            );

            request.setRazorpayPaymentId(

                    paymentEntity
                            .get("id")
                            .asText()
            );

            request.setRazorpaySignature(
                    signature
            );

            PaymentWebhookResponse response =
                    handleRazorpayWebhookUseCase
                            .execute(request);

            return ResponseEntity
                    .ok(response);


        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity
                    .internalServerError()
                    .build();
        }
    }
}