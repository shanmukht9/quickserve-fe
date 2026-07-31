package com.quickserve.infrastructure.invalidation.event;

/**
 * Published when a category is activated or deactivated.
 *
 * Heavier event — affects:
 *   - offering:{id} for ALL offerings under the category (is_visible updated)
 *   - category_tree cache (rebuilt)
 *   - homepage:{city} (rebuilt for all cities — category tree is city-agnostic)
 *
 * Processing is done in a background job, not in the event listener thread.
 */
public class CategoryStatusChangedEvent {

    private final String categoryId;
    private final boolean active;

    public CategoryStatusChangedEvent(String categoryId, boolean active) {
        this.categoryId = categoryId;
        this.active = active;
    }

    public String getCategoryId() { return categoryId; }
    public boolean isActive() { return active; }
}
