package com.quickserve.domain.port;

import com.quickserve.domain.entity.Order;
import com.quickserve.domain.entity.PartnerDispatchEvent;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Persistence port for orders.
 * Implemented by OrderPersistenceAdapter (JPA).
 */
public interface OrderRepositoryPort {

    /** Persist a new order. Returns the saved entity mapped back to domain. */
    Order save(Order order);

    /** Fetch an order by ID. */
    Optional<Order> findById(String orderId);

    /**
     * Called by Lambda status-update callback.
     * Updates status only — does not touch other fields.
     */
    void updateStatus(String orderId, Order.Status status);

    /**
     * Called when partner accepts a dispatched job.
     *
     * Atomic DB update:
     * - partner_id
     * - status
     * - assigned_at
     * - scheduled_time
     *
     * Returns:
     * 1 -> partner won assignment
     * 0 -> partner lost assignment race
     */
    int assignPartnerAtomically(
            String orderId,
            String partnerId,
            LocalDateTime scheduledTime
    );
}