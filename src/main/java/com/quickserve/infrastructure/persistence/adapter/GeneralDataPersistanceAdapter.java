package com.quickserve.infrastructure.persistence.adapter;
import com.quickserve.infrastructure.persistence.jpa.GeneralDataJpaRepository;
import com.quickserve.domain.entity.GeneralData;
import com.quickserve.domain.port.GeneralDataRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.Optional;
@Component
public class GeneralDataPersistanceAdapter implements GeneralDataRepositoryPort {
    private final GeneralDataJpaRepository generalDataJpaRepository;

    public GeneralDataPersistanceAdapter(GeneralDataJpaRepository generalDataJpaRepository) {
        this.generalDataJpaRepository = generalDataJpaRepository;
    }

    @Override
    public Optional<GeneralData> getGeneralData(String key) {

        return generalDataJpaRepository
                .findById(key)
                .map(entity ->
                        new GeneralData(
                                entity.getKey(),
                                entity.getValue()
                        )
                );
    }
}
