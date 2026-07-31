
package com.quickserve.application.usecase;

import com.quickserve.application.dto.PaymentOptionDto;
import com.quickserve.application.dto.PaymentOptionsResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetPaymentOptionsUseCaseImpl
        implements GetPaymentOptionsUseCase {


    @Override
    public PaymentOptionsResponse execute() {

        List<PaymentOptionDto> options = List.of(

                new PaymentOptionDto(
                        "UPI",
                        "UPI",
                        true
                ),

                new PaymentOptionDto(
                        "CARD",
                        "Credit / Debit Card",
                        true
                ),

                new PaymentOptionDto(
                        "NETBANKING",
                        "Net Banking",
                        true
                ),

                new PaymentOptionDto(
                        "COD",
                        "Cash On Delivery",
                        true
                )
        );

        return new PaymentOptionsResponse(options);
    }

}
