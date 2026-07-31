package com.quickserve.infrastructure.persistence.jpa;

import com.quickserve.infrastructure.persistence.entity.ServiceOfferingJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceOfferingJpaRepository extends JpaRepository<ServiceOfferingJpaEntity, byte[]> {

    /**
     * Single offering lookup with full category chain — for offering:{id} cache rebuild.
     */
    @Query(value = """
            SELECT
                LOWER(HEX(o.id))              AS id,
                o.name,
                o.image_url,
                o.extras,
                o.rating_avg,
                o.booking_label,
                o.status                      AS offering_status,
                LOWER(HEX(o.sub_category_id)) AS sub_category_id,
                LOWER(HEX(s.category_id))     AS category_id,
                s.status                      AS subcat_status,
                c.status                      AS category_status
            FROM service_offerings o
            JOIN service_sub_categories s ON s.id = o.sub_category_id
            JOIN service_categories c     ON c.id = s.category_id
            WHERE LOWER(HEX(o.id)) = LOWER(:offeringId)
            """, nativeQuery = true)
    Optional<Object[]> findOfferingWithCategoryChain(@Param("offeringId") String offeringId);

    /**
     * Bulk lookup for homepage section enrichment.
     *
     * IMPORTANT: :offeringIds must be a list of LOWERCASE hex strings.
     * The caller (CatalogRepositoryAdapter) is responsible for lowercasing
     * before passing here. LOWER() cannot be applied to an IN list parameter
     * in MySQL native queries — it only affects the left side of the comparison.
     */
    @Query(value = """
            SELECT
                LOWER(HEX(o.id))              AS id,
                o.name,
                o.image_url,
                o.extras,
                o.rating_avg,
                o.booking_label,
                o.status                      AS offering_status,
                LOWER(HEX(o.sub_category_id)) AS sub_category_id,
                LOWER(HEX(s.category_id))     AS category_id,
                s.status                      AS subcat_status,
                c.status                      AS category_status
            FROM service_offerings o
            JOIN service_sub_categories s ON s.id = o.sub_category_id
            JOIN service_categories c     ON c.id = s.category_id
            WHERE LOWER(HEX(o.id)) IN (:offeringIds)
            """, nativeQuery = true)
    List<Object[]> findOfferingsWithCategoryChainByIds(@Param("offeringIds") List<String> offeringIds);

    /**
     * Full offering data for a subcategory — Menu API.
     */
    @Query(value = """
            SELECT
                LOWER(HEX(o.id))              AS id,
                o.name,
                o.description,
                o.image_url,
                o.extras,
                o.offering_content,
                o.rating_avg,
                o.booking_count,
                o.booking_label,
                o.status,
                LOWER(HEX(o.sub_category_id)) AS sub_category_id,
                o.sort_order
            FROM service_offerings o
            WHERE LOWER(HEX(o.sub_category_id)) = LOWER(:subCategoryId)
              AND o.status = 'ACTIVE'
            ORDER BY o.sort_order ASC
            """, nativeQuery = true)
    List<Object[]> findActiveOfferingsBySubCategory(@Param("subCategoryId") String subCategoryId);

    /**
     * All offering ids under a subcategory — for cache invalidation.
     */
    @Query(value = """
            SELECT LOWER(HEX(id)) FROM service_offerings
            WHERE LOWER(HEX(sub_category_id)) = LOWER(:subCategoryId)
            """, nativeQuery = true)
    List<String> findIdsBySubCategoryId(@Param("subCategoryId") String subCategoryId);

    /**
     * All offering ids under a category — for cache invalidation.
     */
    @Query(value = """
            SELECT LOWER(HEX(o.id))
            FROM service_offerings o
            JOIN service_sub_categories s ON s.id = o.sub_category_id
            WHERE LOWER(HEX(s.category_id)) = LOWER(:categoryId)
            """, nativeQuery = true)
    List<String> findIdsByCategoryId(@Param("categoryId") String categoryId);
}