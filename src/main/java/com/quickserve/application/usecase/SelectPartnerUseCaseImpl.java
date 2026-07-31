package com.quickserve.application.usecase;

import com.quickserve.application.dto.SelectPartnerRequest;
import com.quickserve.application.dto.SelectPartnerResponse;
import com.quickserve.domain.entity.AppException;
import com.quickserve.domain.entity.Order;
import com.quickserve.domain.entity.PartnerDispatchEvent;
import com.quickserve.domain.port.FirebaseDispatchPort;
import com.quickserve.domain.port.OrderAcceptedPartnerRepositoryPort;
import com.quickserve.domain.port.OrderRepositoryPort;
import com.quickserve.domain.port.PartnerDispatchEventRepositoryPort;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SelectPartnerUseCaseImpl implements SelectPartnerUseCase {

    private final OrderRepositoryPort                 orderRepository;
    private final OrderAcceptedPartnerRepositoryPort  acceptedPartnerRepository;
    private final PartnerDispatchEventRepositoryPort  dispatchEventRepository;
    private final FirebaseDispatchPort                firebaseDispatchPort;

    public SelectPartnerUseCaseImpl(
            OrderRepositoryPort orderRepository,
            OrderAcceptedPartnerRepositoryPort acceptedPartnerRepository,
            PartnerDispatchEventRepositoryPort dispatchEventRepository,
            FirebaseDispatchPort firebaseDispatchPort
    ) {
        this.orderRepository          = orderRepository;
        this.acceptedPartnerRepository = acceptedPartnerRepository;
        this.dispatchEventRepository  = dispatchEventRepository;
        this.firebaseDispatchPort     = firebaseDispatchPort;
    }

    @Override
    @Transactional
    public SelectPartnerResponse execute(SelectPartnerRequest request) {

        // ── 1. Validate request fields ────────────────────────────────────────
        validateRequest(request);

        String orderId   = request.getOrderId();
        String partnerId = request.getPartnerId();

        // ── 2. Load and validate the order ────────────────────────────────────
        Order order = loadAndValidateOrder(orderId);

        // ── 3. Confirm the chosen partner actually accepted this order ─────────
        validatePartnerAccepted(orderId, partnerId);

        // ── 4. Atomically assign the partner to the order ─────────────────────
        //      Uses the same UPDATE ... WHERE partner_id IS NULL guard already
        //      in place, so concurrent customer taps can't double-assign.
        int updatedRows = orderRepository.assignPartnerAtomically(
                orderId,
                partnerId,
                LocalDateTime.now()
        );

        if (updatedRows != 1) {
            // Another request already assigned a partner between our validation
            // and the UPDATE — treat it as a conflict.
            throw new AppException(
                    "ORDER_ALREADY_ASSIGNED",
                    "Order has already been assigned to a partner",
                    "Concurrent assignment conflict for orderId=" + orderId
            );
        }

        // ── 5. Update dispatch event log: ACCEPTED → ASSIGNED ─────────────────
        dispatchEventRepository.updateEventType(
                orderId,
                partnerId,
                PartnerDispatchEvent.EventType.ACCEPTED,
                PartnerDispatchEvent.EventType.ASSIGNED
        );

        // ── 6. Update Firebase so the customer app reflects the assignment ─────
        firebaseDispatchPort.updatePartnerStatus(
                orderId,
                partnerId,
                "ASSIGNED"
        );
        return new SelectPartnerResponse(
                true,
                "ASSIGNED",
                "Partner assigned successfully",
                orderId,
                partnerId
        );
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void validateRequest(SelectPartnerRequest request) {
        if (request.getOrderId() == null || request.getOrderId().isBlank()) {
            throw new AppException(
                    "ORDER_ID_REQUIRED",
                    "Order ID is required",
                    "Request payload missing orderId"
            );
        }

        if (request.getPartnerId() == null || request.getPartnerId().isBlank()) {
            throw new AppException(
                    "PARTNER_ID_REQUIRED",
                    "Partner ID is required",
                    "Request payload missing partnerId"
            );
        }
    }

    private Order loadAndValidateOrder(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(
                        "ORDER_NOT_FOUND",
                        "Order not found",
                        "No order exists for id: " + orderId
                ));

        // Must still be in DISPATCHING — no partner locked yet
        if (order.getStatus() != Order.Status.DISPATCHING) {
            throw new AppException(
                    "ORDER_NOT_DISPATCHING",
                    "Order is no longer accepting partner selection",
                    "Order status = " + order.getStatus()
            );
        }

        if (order.getPartnerId() != null) {
            throw new AppException(
                    "ORDER_ALREADY_ASSIGNED",
                    "Order has already been assigned to a partner",
                    "Assigned partnerId = " + order.getPartnerId()
            );
        }

        // Only meaningful for customer-selection orders
        if (Boolean.TRUE.equals(order.getAutoAssign())) {
            throw new AppException(
                    "INVALID_OPERATION",
                    "Partner selection is not available for auto-assign orders",
                    "orderId=" + orderId + " has autoAssign=true"
            );
        }

        return order;
    }

    private void validatePartnerAccepted(String orderId, String partnerId) {
        // findFirstAcceptedPartner gives us the earliest acceptor, but here
        // we just need to confirm this specific partner accepted — so we
        // check if they appear in order_accepted_partners at all.
        boolean partnerDidAccept = acceptedPartnerRepository
                .findByOrderId(orderId)
                .stream()
                .anyMatch(ap -> ap.getPartnerId().equals(partnerId));

        if (!partnerDidAccept) {
            throw new AppException(
                    "PARTNER_DID_NOT_ACCEPT",
                    "Selected partner has not accepted this order",
                    "orderId=" + orderId + ", partnerId=" + partnerId
                            + " not found in order_accepted_partners"
            );
        }
    }
}