package com.quickserve.infrastructure.persistence.mapper;

import com.quickserve.domain.entity.CategoryTree;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Maps native query Object[] rows to CategoryTree domain entity.
 * Each row is one category+subcategory join row — multiple rows per category when it has many subcategories.
 *
 * Column order matches ServiceCategoryJpaRepository.findAllActiveWithSubcategories():
 * Index: 0=cat_id, 1=cat_name, 2=cat_image_url, 3=cat_status, 4=cat_sort_order,
 *        5=sub_id, 6=sub_name, 7=sub_image_url, 8=sub_status, 9=sub_sort_order
 */
@Component
public class CategoryMapper {

    public CategoryTree toDomain(List<Object[]> rows) {
        // Use LinkedHashMap to preserve ORDER BY c.sort_order from query
        Map<String, CategoryTree.Category> categoryMap = new LinkedHashMap<>();

        for (Object[] row : rows) {
            String catId       = str(row[0]);
            String catName     = str(row[1]);
            String catImageUrl = str(row[2]);
            String catStatus   = str(row[3]);
            int catSortOrder   = toInt(row[4]);

            // Build or get existing category entry
            CategoryTree.Category cat = categoryMap.computeIfAbsent(catId, id ->
                    new CategoryTree.Category(catId, catName, catImageUrl, catStatus, catSortOrder, new ArrayList<>())
            );

            // Add subcategory if present (LEFT JOIN — row[5] may be null)
            String subId = str(row[5]);
            if (subId != null) {
                CategoryTree.SubCategory sub = new CategoryTree.SubCategory(
                        subId,
                        str(row[6]),    // sub_name
                        str(row[7]),    // sub_image_url
                        str(row[8]),    // sub_status
                        toInt(row[9])   // sub_sort_order
                );
                // Avoid duplicate subcategories
                boolean alreadyAdded = cat.getSubcategories().stream()
                        .anyMatch(s -> s.getId().equals(subId));
                if (!alreadyAdded) {
                    cat.getSubcategories().add(sub);
                }
            }
        }

        return new CategoryTree(new ArrayList<>(categoryMap.values()));
    }

    private String str(Object o) {
        return o == null ? null : o.toString();
    }

    private int toInt(Object o) {
        if (o == null) return 0;
        if (o instanceof Number) return ((Number) o).intValue();
        return Integer.parseInt(o.toString());
    }
}