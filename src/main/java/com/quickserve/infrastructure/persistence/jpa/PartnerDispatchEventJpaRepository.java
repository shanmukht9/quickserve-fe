package com.quickserve.infrastructure.persistence.jpa;

import com.quickserve.infrastructure.persistence.entity.PartnerDispatchEventJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PartnerDispatchEventJpaRepository
        extends JpaRepository<PartnerDispatchEventJpaEntity, String> {

    Optional<PartnerDispatchEventJpaEntity> findByJobIdAndPartnerIdAndEventType(
            String jobId,
            String partnerId,
            String eventType
    );

    @Modifying
    @Query("""
        UPDATE PartnerDispatchEventJpaEntity e
        SET e.eventType = :newType
        WHERE e.jobId = :jobId
          AND e.partnerId = :partnerId
          AND e.eventType = :currentType
    """)
    int updateEventType(
            @Param("jobId") String jobId,
            @Param("partnerId") String partnerId,
            @Param("currentType") String currentType,
            @Param("newType") String newType
    );
}