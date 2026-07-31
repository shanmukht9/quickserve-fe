package com.quickserve.infrastructure.persistence.jpa;

import com.quickserve.infrastructure.persistence.entity.SectionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SectionJpaRepository extends JpaRepository<SectionJpaEntity, byte[]> {

    /**
     * Native query to return HEX(id) as readable string instead of raw binary.
     */
    @Query(value = """
            SELECT
                LOWER(HEX(id))  AS id,
                city, title, subtitle, offering_ids,
                max_items, display_order, status, created_at, updated_at
            FROM sections
            WHERE city = :city AND status = 'ACTIVE'
            ORDER BY display_order ASC
            """, nativeQuery = true)
    List<Object[]> findActiveSectionsByCity(@Param("city") String city);
}