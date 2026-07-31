package com.quickserve.infrastructure.persistence.jpa;

import com.quickserve.infrastructure.persistence.entity.ServiceSubCategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceSubCategoryJpaRepository extends JpaRepository<ServiceSubCategoryJpaEntity, String> {

    /**
     * Returns all ACTIVE subcategories for a given category, ordered by sort_order.
     */
    List<ServiceSubCategoryJpaEntity> findByCategoryIdAndStatusOrderBySortOrderAsc(
            String categoryId, String status);

    @Query(value = """
        SELECT s.common_offering_content
        FROM service_sub_categories s
        WHERE s.id = UNHEX(:subCategoryId)
        """, nativeQuery = true)
    String findCommonOfferingContentById(@Param("subCategoryId") String subCategoryId);
    /**
     * Returns all subcategory ids belonging to a given category.
     * Used during category deactivation to cascade status to subcategory caches.
     */
    @Query("SELECT s.id FROM ServiceSubCategoryJpaEntity s WHERE s.category.id = :categoryId")
    List<String> findIdsByCategoryId(@Param("categoryId") String categoryId);
}
