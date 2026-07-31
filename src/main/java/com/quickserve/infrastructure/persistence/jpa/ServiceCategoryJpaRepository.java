package com.quickserve.infrastructure.persistence.jpa;

import com.quickserve.infrastructure.persistence.entity.ServiceCategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceCategoryJpaRepository extends JpaRepository<ServiceCategoryJpaEntity, byte[]> {

    /**
     * Native query — HEX(id) gives readable UUIDs.
     * No ORDER BY with JOIN FETCH (Hibernate 6 restriction) — sorted in CategoryMapper.
     */
    @Query(value = """
            SELECT
                LOWER(HEX(c.id))    AS id,
                c.name,
                c.image_url,
                c.status,
                c.sort_order,
                LOWER(HEX(s.id))    AS sub_id,
                s.name              AS sub_name,
                s.image_url         AS sub_image_url,
                s.status            AS sub_status,
                s.sort_order        AS sub_sort_order
            FROM service_categories c
            LEFT JOIN service_sub_categories s
                ON s.category_id = c.id AND s.status = 'ACTIVE'
            WHERE c.status = 'ACTIVE'
            ORDER BY c.sort_order ASC, s.sort_order ASC
            """, nativeQuery = true)
    List<Object[]> findAllActiveWithSubcategories();
}