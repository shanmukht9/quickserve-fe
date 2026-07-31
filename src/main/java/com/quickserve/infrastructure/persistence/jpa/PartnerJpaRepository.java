package com.quickserve.infrastructure.persistence.jpa;

import com.quickserve.infrastructure.persistence.entity.PartnerJpaEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PartnerJpaRepository extends JpaRepository<PartnerJpaEntity, String> {

    Optional<PartnerJpaEntity> findByPartnerId(String partnerId);

    @Query("""
    SELECT p
    FROM PartnerJpaEntity p
    WHERE p.subcategoryIds LIKE CONCAT('%', :subcategoryId, '%')
""")
    List<PartnerJpaEntity> findBySubcategoryIds(
            @Param("subcategoryId") String subcategoryId
    );

    @Query("""
    SELECT p
    FROM PartnerJpaEntity p
    WHERE p.pincodesServing LIKE CONCAT('%', :pincode, '%')
""")
    List<PartnerJpaEntity> findByPincodesServing(
            @Param("pincode") String pincode
    );


}