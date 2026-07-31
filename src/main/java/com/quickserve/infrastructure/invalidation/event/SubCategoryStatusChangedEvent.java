package com.quickserve.infrastructure.invalidation.event;

/**
 * Published when a subcategory is activated or deactivated.
 *
 * Affects:
 *   - offering:{id} for ALL offerings under the subcategory (is_visible updated)
 *   - subcat:{id}:offerings cache (evicted)
 *   - category_tree cache (rebuilt)
 *   - homepage:{city} is NOT rebuilt — inline filter handles subcategory status at request time
 */
public class SubCategoryStatusChangedEvent {

    private final String subCategoryId;
    private final boolean active;

    public SubCategoryStatusChangedEvent(String subCategoryId, boolean active) {
        this.subCategoryId = subCategoryId;
        this.active = active;
    }

    public String getSubCategoryId() { return subCategoryId; }
    public boolean isActive() { return active; }
}
