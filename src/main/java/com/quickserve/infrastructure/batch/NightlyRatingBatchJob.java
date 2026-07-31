package com.quickserve.infrastructure.batch;

import com.quickserve.domain.port.OfferingCachePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Nightly batch job — runs at 2:00 AM.
 *
 * Steps per architecture spec:
 *   1. Compute rating_avg + booking_count from orders table for last 30 days
 *   2. Bulk UPDATE service_offerings
 *   3. Evict offering:{id} for each updated offering — cache auto-rebuilds on next request
 *
 * Uses JdbcTemplate for the batch UPDATE for efficiency.
 * JPA is too slow for bulk updates across hundreds of rows.
 */
@Component
@EnableScheduling
public class NightlyRatingBatchJob {

    private static final Logger log = LoggerFactory.getLogger(NightlyRatingBatchJob.class);

    private final JdbcTemplate jdbcTemplate;
    private final OfferingCachePort offeringCachePort;

    public NightlyRatingBatchJob(JdbcTemplate jdbcTemplate,
                                  OfferingCachePort offeringCachePort) {
        this.jdbcTemplate = jdbcTemplate;
        this.offeringCachePort = offeringCachePort;
    }

    @Scheduled(cron = "0 0 2 * * *", zone = "Asia/Kolkata")
    @Transactional
    public void run() {
        log.info("NightlyRatingBatchJob started");
        long start = System.currentTimeMillis();

        try {
            // Step 1: Compute ratings from orders (last 30 days)
            List<OfferingRatingRow> ratings = fetchRatingsFromOrders();
            log.info("Fetched {} offering rating rows from orders", ratings.size());

            if (ratings.isEmpty()) {
                log.info("No rating data found. Skipping batch update.");
                return;
            }

            // Step 2: Bulk update service_offerings
            bulkUpdateOfferings(ratings);

            // Step 3: Evict offering:{id} caches — they rebuild on next request
            for (OfferingRatingRow row : ratings) {
                offeringCachePort.evict(row.offeringId());
            }

            long elapsed = System.currentTimeMillis() - start;
            log.info("NightlyRatingBatchJob complete. Updated={} offerings in {}ms",
                    ratings.size(), elapsed);

        } catch (Exception e) {
            log.error("NightlyRatingBatchJob failed", e);
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private List<OfferingRatingRow> fetchRatingsFromOrders() {
        String sql = """
                SELECT
                    o.offering_id,
                    ROUND(AVG(o.rating), 2)  AS rating_avg,
                    COUNT(*)                  AS booking_count
                FROM orders o
                WHERE o.completed_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)
                  AND o.rating IS NOT NULL
                GROUP BY o.offering_id
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new OfferingRatingRow(
                rs.getString("offering_id"),
                rs.getBigDecimal("rating_avg"),
                rs.getInt("booking_count")
        ));
    }

    private void bulkUpdateOfferings(List<OfferingRatingRow> ratings) {
        String sql = """
                UPDATE service_offerings
                SET
                    rating_avg    = ?,
                    booking_count = ?,
                    booking_label = ?,
                    updated_at    = NOW()
                WHERE id = ?
                """;

        List<Object[]> batchArgs = ratings.stream()
                .map(row -> new Object[]{
                        row.ratingAvg(),
                        row.bookingCount(),
                        formatBookingLabel(row.bookingCount()),
                        row.offeringId()
                })
                .toList();

        int[] updateCounts = jdbcTemplate.batchUpdate(sql, batchArgs);
        log.debug("Batch UPDATE completed. Rows affected: {}", updateCounts.length);
    }

    /**
     * Formats booking count into a human-readable label.
     * e.g. 2347 → "2.3k bookings", 450 → "450 bookings"
     */
    private String formatBookingLabel(int count) {
        if (count >= 1000) {
            double k = count / 1000.0;
            return String.format("%.1fk bookings", k);
        }
        return count + " bookings";
    }

    // ── Value record for batch rows ───────────────────────────────────────────

    private record OfferingRatingRow(
            String offeringId,
            java.math.BigDecimal ratingAvg,
            int bookingCount
    ) {}
}
