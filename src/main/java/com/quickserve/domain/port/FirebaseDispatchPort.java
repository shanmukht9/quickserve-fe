package com.quickserve.domain.port;

import java.time.LocalDateTime;

public interface FirebaseDispatchPort {

    void updatePartnerStatus(
            String jobId,
            String partnerId,
            String status
    );

    /**
     * Writes an accepted partner entry under:
     *   orders/{orderId}/acceptedPartners/{partnerId}/acceptedAt
     *
     * Called when auto_assign = false and a partner accepts.
     * The customer reads this node in real-time to pick their partner.
     */
    void addAcceptedPartner(
            String orderId,
            String partnerId,
            LocalDateTime acceptedAt
    );


    void updatePaymentStatus(
            String orderId,
            String paymentStatus
    );
}