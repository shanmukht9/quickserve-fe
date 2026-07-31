package com.quickserve.presentation;

import com.quickserve.application.dto.CartItemRequest;
import com.quickserve.application.usecase.ValidateCartUseCase;
import com.quickserve.domain.entity.CartSummary;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class CartSummaryController {

    private final ValidateCartUseCase validateCartUseCase;

    public CartSummaryController(ValidateCartUseCase validateCartUseCase) {
        this.validateCartUseCase = validateCartUseCase;
    }

    @PostMapping("/cart/validate")
    public ResponseEntity<ApiResponse<CartSummary>> validateCart(
            @RequestBody List<CartItemRequest> items,
            @RequestParam String city,
            @RequestParam String pincode) {

        CartSummary cartSummary =
                validateCartUseCase.execute(items, city, pincode);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cart validated successfully",
                        cartSummary
                )
        );
    }
}