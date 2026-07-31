package com.quickserve.infrastructure.persistence.adapter;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.quickserve.domain.entity.Partner;
import com.quickserve.domain.port.FirebaseDispatchPort;
import com.quickserve.domain.port.PartnerRepositoryPort;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
public class FirebaseAdapter implements FirebaseDispatchPort {

    private final PartnerRepositoryPort partnerRepository;

    public FirebaseAdapter(PartnerRepositoryPort partnerRepository) {
        this.partnerRepository = partnerRepository;
    }

    // ── Existing ──────────────────────────────────────────────────────────────

    @Override
    public void updatePartnerStatus(
            String jobId,
            String partnerId,
            String status
    ) {
        try {
            DatabaseReference ref =
                    FirebaseDatabase.getInstance()
                            .getReference(
                                    "partners/" + partnerId + "/jobs/" + jobId
                            );

            ref.child("status").setValueAsync(status);

        } catch (Exception ex) {
            throw new RuntimeException(
                    "Failed to update Firebase dispatch status for partnerId="
                            + partnerId + ", jobId=" + jobId,
                    ex
            );
        }
    }

    // ── New ───────────────────────────────────────────────────────────────────

    @Override
    public void updatePaymentStatus(
            String orderId,
            String paymentStatus
    ) {

        try {

            DatabaseReference ref =
                    FirebaseDatabase.getInstance()
                            .getReference(
                                    "payments/" + orderId
                            );

            Map<String, Object> data =
                    new HashMap<>();

            data.put(
                    "paymentStatus",
                    paymentStatus
            );



            data.put(
                    "updatedAt",
                    LocalDateTime.now().toString()
            );

            ref.setValueAsync(data);

        } catch (Exception ex) {

            throw new RuntimeException(
                    "Failed to update payment status in Firebase for orderId="
                            + orderId,
                    ex
            );
        }
    }

    /**
     * Writes accepted partner details under:
     *
     *   orders/{orderId}/acceptedPartners/{partnerId}
     *       acceptedAt    : "2026-06-01T10:00:01"
     *       fullName      : "Ravi Kumar"
     *       rating        : 4.96
     *       profilePicUrl : null   // TODO: populate when Partner gains profilePicUrl field
     *
     * Partner details are fetched from MySQL (source of truth).
     * When a Redis cache layer is added for the partner pool, swap
     * partnerRepository.findByPartnerId() with a cache lookup here.
     */
    @Override
    public void addAcceptedPartner(
            String orderId,
            String partnerId,
            LocalDateTime acceptedAt
    ) {
        Partner partner = partnerRepository
                .findByPartnerId(partnerId)
                .orElseThrow(() -> new RuntimeException(
                        "Cannot write to Firebase: partner not found for partnerId=" + partnerId
                ));

        try {
            DatabaseReference ref =
                    FirebaseDatabase.getInstance()
                            .getReference(
                                    "orders/" + orderId
                                            + "/acceptedPartners/" + partnerId
                            );

            Map<String, Object> data = new HashMap<>();
            data.put("acceptedAt",    acceptedAt.toString());
            data.put("fullName",      partner.getFullName());
            data.put("rating",        partner.getRating() != null
                    ? partner.getRating().doubleValue()
                    : null);
            // TODO: data.put("profilePicUrl", partner.getProfilePicUrl());

            ref.setValueAsync(data);

        } catch (Exception ex) {
            throw new RuntimeException(
                    "Failed to write accepted partner to Firebase for orderId="
                            + orderId + ", partnerId=" + partnerId,
                    ex
            );
        }
    }
}