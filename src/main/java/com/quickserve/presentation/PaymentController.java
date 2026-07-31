package com.quickserve.presentation;

import com.quickserve.application.dto.PaymentOptionsResponse;
import com.quickserve.application.usecase.GetPaymentOptionsUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class PaymentController {


    private final GetPaymentOptionsUseCase
            getPaymentOptionsUseCase;

    public PaymentController(
            GetPaymentOptionsUseCase
                    getPaymentOptionsUseCase
    ) {
        this.getPaymentOptionsUseCase =
                getPaymentOptionsUseCase;
    }

    @GetMapping("/payments/options")
    public ResponseEntity<PaymentOptionsResponse>
    getPaymentOptions() {

        return ResponseEntity.ok(
                getPaymentOptionsUseCase.execute()
        );
    }


}
