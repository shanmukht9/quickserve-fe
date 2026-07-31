
package com.quickserve.presentation;

import com.quickserve.application.dto.PlaceOrderRequest;
import com.quickserve.application.dto.PlaceOrderResponse;
import com.quickserve.application.usecase.PlaceOrderUseCase;
import com.quickserve.infrastructure.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Order endpoints.
 *
 * POST /orders/place         — place an order, triggers dispatch
 * POST /orders/{id}/cancel   — customer cancels during dispatch window
 */
@RestController
@RequestMapping("/api/v1")
public class OrderController {

    private final PlaceOrderUseCase placeOrderUseCase;


    public OrderController(PlaceOrderUseCase placeOrderUseCase) {
        this.placeOrderUseCase = placeOrderUseCase;
    }

    // ── Place Order ───────────────────────────────────────────────────────────

    /**
     * Customer places an order.
     * Payment is treated as already completed (gateway TBD).
     * Returns order details + top-8 partner list + 90s selection window.
     */
    @PostMapping("/orders/place")
    public ResponseEntity<PlaceOrderResponse> placeOrder(
            @Valid @RequestBody PlaceOrderRequest req,
            @AuthenticationPrincipal UserPrincipal principal   // ← injected by Spring
    ) {
        PlaceOrderResponse response = placeOrderUseCase.execute(req, principal.userId());
        return ResponseEntity.ok(response);
    }

    // ── Cancel ────────────────────────────────────────────────────────────────

    /**
     * Customer cancels order during dispatch.
     * Releases all soft-holds. DB status → CANCELLED.
     * (Full cancellation logic wired in a future CancelOrderUseCase.)
     */
    @PostMapping("/orders/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder(@PathVariable String orderId) {
        // TODO: wire CancelOrderUseCase (Phase 2 cleanup)
        return ResponseEntity.ok().build();
    }

}
