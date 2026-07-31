package com.quickserve.domain.port;

import com.quickserve.domain.entity.GeneralData;

import java.util.Optional;

public interface GeneralDataRepositoryPort {
    Optional<GeneralData> getGeneralData (String pincode);
}
