package com.quickserve.presentation;

import com.quickserve.application.dto.SelectPartnerRequest;
import com.quickserve.application.dto.SelectPartnerResponse;
import com.quickserve.application.usecase.SelectPartnerUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class SelectPartnerController {

    private final SelectPartnerUseCase selectPartnerUseCase;

    public SelectPartnerController(SelectPartnerUseCase selectPartnerUseCase) {
        this.selectPartnerUseCase = selectPartnerUseCase;
    }

    /**
     * Customer selects a partner from the accepted-partners list.
     *
     * POST /api/v1/orders/select-partner
     *
     * Request:
     * {
     *   "orderId":   "ORD123",
     *   "partnerId": "PTR005"
     * }
     *
     * Response (success):
     * {
     *   "success":   true,
     *   "result":    "ASSIGNED",
     *   "message":   "Partner assigned successfully",
     *   "orderId":   "ORD123",
     *   "partnerId": "PTR005"
     * }
     *
     * // TODO: add @AuthenticationPrincipal / JWT customer identity
     * //       validation once authentication is in place.
     */
    @PostMapping("/orders/select-partner")
    public ResponseEntity<SelectPartnerResponse> selectPartner(
            @RequestBody SelectPartnerRequest request
    ) {
        SelectPartnerResponse response = selectPartnerUseCase.execute(request);
        return ResponseEntity.ok(response);
    }
}