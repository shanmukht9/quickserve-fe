package com.quickserve.application.usecase;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickserve.application.dto.RazorpayWebhookRequest;
import com.quickserve.application.dto.PaymentWebhookResponse;
import com.quickserve.domain.entity.AppException;
import com.quickserve.domain.entity.Order;
import com.quickserve.domain.entity.Payment;
import com.quickserve.domain.port.FirebaseDispatchPort;
import com.quickserve.domain.port.OrderRepositoryPort;
import com.quickserve.domain.port.PaymentRepositoryPort;
import com.quickserve.infrastructure.payment.RazorpayService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.util.HashMap;
import java.util.Map;

@Service
public class HandleRazorpayWebhookUseCaseImpl
        implements HandleRazorpayWebhookUseCase {

    private static final Logger log =
            LoggerFactory.getLogger(
                    HandleRazorpayWebhookUseCaseImpl.class
            );

    private final PaymentRepositoryPort
            paymentRepository;

    private final OrderRepositoryPort
            orderRepository;

    private final RazorpayService
            razorpayService;

    private final SqsClient
            sqsClient;

    private final ObjectMapper
            objectMapper;

    private final FirebaseDispatchPort firebaseDispatchPort;

    @Value("${quickserve.sqs.dispatch-queue-url}")
    private String dispatchQueueUrl;

    public HandleRazorpayWebhookUseCaseImpl(
            PaymentRepositoryPort paymentRepository,
            OrderRepositoryPort orderRepository,
            RazorpayService razorpayService,
            SqsClient sqsClient,
            ObjectMapper objectMapper,
            FirebaseDispatchPort firebaseDispatchPort

    ) {

        this.paymentRepository =
                paymentRepository;

        this.orderRepository =
                orderRepository;

        this.razorpayService =
                razorpayService;

        this.sqsClient =
                sqsClient;

        this.objectMapper =
                objectMapper;
        this.firebaseDispatchPort = firebaseDispatchPort;
    }

    @Override
    public PaymentWebhookResponse execute(
            RazorpayWebhookRequest request
    ) {

        Payment payment =
                paymentRepository
                        .fetchByRazorpayOrderId(
                                request.getRazorpayOrderId()
                        )
                        .orElseThrow(() ->
                                new AppException(
                                        "PAYMENT_NOT_FOUND",
                                        "Payment not found",
                                        request.getRazorpayOrderId()
                                )
                        );

        // ── Idempotency Check ─────────────────────────────────────────────

        if ("PAID".equals(payment.getPaymentStatus())) {

            log.info(
                    "Webhook already processed for razorpayOrderId={}",
                    request.getRazorpayOrderId()
            );

            return new PaymentWebhookResponse(
                    true,
                    "Webhook already processed",
                    payment.getOrderId(),
                    payment.getRazorpayPaymentId()
            );
        }

        // ── Update Payment ────────────────────────────────────────────────

        payment.setPaymentStatus("PAID");

        payment.setWebhookReceived(true);

        payment.setRazorpayPaymentId(
                request.getRazorpayPaymentId()
        );

        payment.setRazorpaySignature(
                request.getRazorpaySignature()
        );

        paymentRepository.save(payment);

        // ── Fetch Order ───────────────────────────────────────────────────

        Order order =
                orderRepository
                        .findById(
                                payment.getOrderId()
                        )
                        .orElseThrow(() ->
                                new AppException(
                                        "ORDER_NOT_FOUND",
                                        "Order not found",
                                        payment.getOrderId()
                                )
                        );

        // ── Move Order To Dispatching ─────────────────────────────────────

        order.markDispatching();

        orderRepository.updateStatus(
                order.getId(),
                Order.Status.DISPATCHING
        );

        // ── Firebase Realtime Update ──────────────────────────────────────

        firebaseDispatchPort.updatePaymentStatus(
                order.getId(),
                "PAID"
        );

        // ── Dispatch Event ────────────────────────────────────────────────

        // publishDispatchMessage(order);

        log.info(
                "Webhook processed successfully orderId={}",
                order.getId()
        );

        return new PaymentWebhookResponse(
                true,
                "Webhook processed successfully",
                order.getId(),
                request.getRazorpayPaymentId()
        );
    }



    private void publishDispatchMessage(
            Order order
    ) {

        Map<String, Object> message =
                new HashMap<>();

        message.put(
                "jobId",
                "JOB-" + order.getId()
        );

        message.put(
                "orderId",
                order.getId()
        );

        message.put(
                "customerId",
                order.getCustomerId()
        );

        message.put(
                "subcategoryId",
                ""
        );

        message.put(
                "offeringId",
                ""
        );

        message.put(
                "offeringName",
                "Deep Cleaning"
        );

        message.put(
                "pincode",
                order.getPincode()
        );

        message.put(
                "city",
                order.getCity()
        );

        message.put(
                "requestedTime",
                order.getScheduledTime().toString()
        );

        message.put(
                "finalAmount",
                order.getFinalAmount()
        );

        message.put(
                "autoAssignRequested",
                false
        );

        try {

            String body =
                    objectMapper
                            .writeValueAsString(
                                    message
                            );

            SendMessageRequest request =
                    SendMessageRequest
                            .builder()
                            .queueUrl(
                                    dispatchQueueUrl
                            )
                            .messageBody(body)
                            .build();

            sqsClient.sendMessage(request);

        } catch (Exception ex) {

            throw new AppException(
                    "SQS_PUBLISH_FAILED",
                    "Dispatch queue unavailable",
                    order.getId()
            );
        }
    }
}