package com.quickserve.application.usecase;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickserve.application.dto.PlaceOrderRequest;
import com.quickserve.application.dto.PlaceOrderResponse;
import com.quickserve.domain.entity.AppException;
import com.quickserve.domain.entity.Order;
import com.quickserve.domain.entity.Payment;
import com.quickserve.domain.entity.RazorpayOrderData;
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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**

 * Place Order use case.
 *
 * Responsibilities:
 *
 * COD:
 * * create order
 * * dispatch immediately
 *
 * ONLINE:
 * * create order
 * * create payment row
 * * create Razorpay order
 * * webhook later triggers dispatch
 */
@Service
public class PlaceOrderUseCaseImpl
        implements PlaceOrderUseCase {

    private static final Logger log =
            LoggerFactory.getLogger(
                    PlaceOrderUseCaseImpl.class
            );

    private final OrderRepositoryPort
            orderRepository;

    private final PaymentRepositoryPort
            paymentRepository;

    private final RazorpayService
            razorpayService;

    private final SqsClient
            sqsClient;

    private final ObjectMapper
            objectMapper;

    private final FirebaseDispatchPort firebaseDispatchPort;

    @Value("${quickserve.sqs.dispatch-queue-url}")
    private String dispatchQueueUrl;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    public PlaceOrderUseCaseImpl(
            OrderRepositoryPort orderRepository,
            PaymentRepositoryPort paymentRepository,
            RazorpayService razorpayService,
            SqsClient sqsClient,
            ObjectMapper objectMapper,
            FirebaseDispatchPort firebaseDispatchPort
    ) {


        this.orderRepository =
                orderRepository;

        this.paymentRepository =
                paymentRepository;

        this.razorpayService =
                razorpayService;

        this.sqsClient =
                sqsClient;

        this.objectMapper =
                objectMapper;
        this.firebaseDispatchPort = firebaseDispatchPort;


    }

    @Override
    public PlaceOrderResponse execute(
            PlaceOrderRequest req, UUID customerId
    ) {


        String orderId =
                generateOrderId(req.getPincode());

        LocalDateTime now =
                LocalDateTime.now();

        boolean onlinePayment =
                !req.getPaymentMethod()
                        .equalsIgnoreCase("COD");

        // ── Create Order ─────────────────────────────────────────────────────

        String orderItemsJson;

        try {

            orderItemsJson =
                    objectMapper.writeValueAsString(
                            req.getItems()
                    );

        } catch (Exception ex) {

            throw new RuntimeException(
                    "Unable to serialize order items",
                    ex
            );
        }

        Order order = new Order(

                orderId,

                customerId.toString(),

                req.getPincode(),

                req.getCity(),

                orderItemsJson,

                req.getFinalAmount(),

                req.getScheduledTime(),

                onlinePayment
                        ? Order.Status.PENDING
                        : Order.Status.DISPATCHING,

                onlinePayment
                        ? Order.PaymentStatus.PENDING
                        : Order.PaymentStatus.PAID,

                null,

                null,

                null,

                now,

                req.getAutoAssign(),

                null
        );
        order = orderRepository.save(order);

        log.info(
                "Order saved — orderId={}",
                orderId
        );

        // ── ONLINE PAYMENT FLOW ─────────────────────────────────────────────

        if (onlinePayment) {

            RazorpayOrderData razorpayOrder =
                    razorpayService.createOrder(
                            req.getFinalAmount(),
                            "INR",
                            orderId
                    );

            Payment payment =
                    new Payment();

            payment.setPaymentId(
                    UUID.randomUUID().toString()
            );

            payment.setOrderId(orderId);

            payment.setRazorpayOrderId(
                    razorpayOrder
                            .getRazorpayOrderId()
            );

            payment.setPaymentMethod(
                    req.getPaymentMethod()
            );

            payment.setAmount(
                    req.getFinalAmount()
            );

            payment.setCurrency("INR");

            payment.setPaymentStatus(
                    "PENDING"
            );

            payment.setGatewayName(
                    "RAZORPAY"
            );

            payment.setWebhookReceived(
                    false
            );

            payment.setCreatedAt(now);

            payment.setUpdatedAt(now);

            paymentRepository.save(payment);

            firebaseDispatchPort.updatePaymentStatus(
                    orderId,
                    "PENDING"
            );

            return new PlaceOrderResponse(

                    orderId,

                    Order.Status.PENDING.name(),

                    req.getFinalAmount(),

                    true,

                    "PENDING",

                    razorpayOrder
                            .getRazorpayOrderId(),

                    razorpayKeyId,

                    req.getScheduledTime(),

                    now
            );
        }

        // ── COD FLOW ────────────────────────────────────────────────────────

//        publishDispatchMessage(order);

        log.info(
                "Dispatch message published — orderId={}",
                orderId
        );

        return new PlaceOrderResponse(

                orderId,

                Order.Status.DISPATCHING.name(),

                req.getFinalAmount(),

                false,

                "PAID",

                null,

                null,

                req.getScheduledTime(),

                now
        );


    }

    private String generateOrderId(String pincode) {
        String suffix = UUID.randomUUID()
                .toString()
                .substring(0, 6)
                .toUpperCase();

        return "QS-ORD-" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) +
                "-" +
                pincode +
                "-" +
                suffix;
    }

    // ── Private ─────────────────────────────────────────────────────────────

    private void publishDispatchMessage(
            Order order
    ) {


        Map<String, Object> message =
                new HashMap<>();

        message.put(
                "jobId",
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

            log.error(
                    "SQS publish failed orderId={}",
                    order.getId(),
                    ex
            );

            throw new AppException(
                    "SQS_PUBLISH_FAILED",
                    "Dispatch queue unavailable",
                    order.getId()
            );
        }


    }
}
