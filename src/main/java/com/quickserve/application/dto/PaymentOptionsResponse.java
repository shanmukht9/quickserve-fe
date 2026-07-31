package com.quickserve.application.dto;

import java.util.List;

public class PaymentOptionsResponse {


    private List<PaymentOptionDto> options;

    public PaymentOptionsResponse() {
    }

    public PaymentOptionsResponse(
            List<PaymentOptionDto> options
    ) {
        this.options = options;
    }

    public List<PaymentOptionDto> getOptions() {
        return options;
    }

    public void setOptions(
            List<PaymentOptionDto> options
    ) {
        this.options = options;
    }


}
