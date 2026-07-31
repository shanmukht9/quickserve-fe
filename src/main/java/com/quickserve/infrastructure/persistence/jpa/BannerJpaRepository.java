package com.quickserve.infrastructure.persistence.jpa;

import com.quickserve.infrastructure.persistence.entity.BannerJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BannerJpaRepository extends JpaRepository<BannerJpaEntity, byte[]> {

    /**
     * Fetch active banners for a city using native query so HEX(id) returns
     * a readable UUID string instead of raw binary bytes.
     */
    @Query(value = """
            SELECT
                LOWER(HEX(id))              AS id,
                city, image_url, title, subtitle, cta_label,
                navigate_type, navigate_value, scroll_to_offering_id,
                display_order, status, created_at, updated_at
            FROM banners
            WHERE city = :city AND status = 'ACTIVE'
            ORDER BY display_order ASC
            """, nativeQuery = true)
    List<Object[]> findActiveBannersByCity(@Param("city") String city);
}