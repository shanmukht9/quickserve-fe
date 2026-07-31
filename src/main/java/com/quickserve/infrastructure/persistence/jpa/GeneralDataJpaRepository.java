package com.quickserve.infrastructure.persistence.jpa;

import com.quickserve.infrastructure.persistence.entity.GeneralDataEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GeneralDataJpaRepository extends JpaRepository<GeneralDataEntity, String> {

}
