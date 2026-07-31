package com.quickserve.application.usecase;

import com.quickserve.application.dto.PaymentWebhookResponse;
import com.quickserve.application.dto.RazorpayWebhookRequest;

public interface HandleRazorpayWebhookUseCase {


    PaymentWebhookResponse execute(
            RazorpayWebhookRequest request
    );


}
