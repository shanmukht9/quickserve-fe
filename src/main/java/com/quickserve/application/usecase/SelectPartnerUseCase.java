package com.quickserve.application.usecase;

import com.quickserve.application.dto.SelectPartnerRequest;
import com.quickserve.application.dto.SelectPartnerResponse;

public interface SelectPartnerUseCase {

    SelectPartnerResponse execute(SelectPartnerRequest request);
}