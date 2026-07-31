package com.quickserve.infrastructure.persistence.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickserve.domain.entity.Extra;
import com.quickserve.domain.entity.OfferingCacheEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class OfferingCacheEntryMapper {

    private static final Logger log = LoggerFactory.getLogger(OfferingCacheEntryMapper.class);

    // 🔥 Correct type: Map (NOT List)
    private static final TypeReference<Map<String, Map<String, Object>>> EXTRAS_TYPE =
            new TypeReference<>() {};

    private final ObjectMapper objectMapper;

    public OfferingCacheEntryMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public OfferingCacheEntry toCacheEntry(Object[] row) {

        String id              = str(row[0]);
        String name            = str(row[1]);
        String imageUrl        = str(row[2]);
        String extrasJson      = str(row[3]);
        BigDecimal ratingAvg   = toBigDecimal(row[4]);
        String bookingLabel    = str(row[5]);
        String offeringStatus  = str(row[6]);
        String subCategoryId   = str(row[7]);
        String categoryId      = str(row[8]);
        String subcatStatus    = str(row[9]);
        String categoryStatus  = str(row[10]);

        boolean isVisible = "ACTIVE".equals(offeringStatus)
                && "ACTIVE".equals(subcatStatus)
                && "ACTIVE".equals(categoryStatus);

        // 🔥 STEP 1: parse extras JSON properly
        Map<String, Extra> extras = parseExtras(extrasJson, id);

        // 🔥 STEP 2: compute starting price from parsed extras
        BigDecimal startingPrice = extractStartingPrice(extras);

        return new OfferingCacheEntry(
                id,
                name,
                imageUrl,
                startingPrice,
                ratingAvg,
                bookingLabel,
                isVisible,
                subCategoryId,
                categoryId,
                subcatStatus,
                categoryStatus,
                extras   // 🔥 IMPORTANT
        );
    }

    // ─────────────────────────────────────────────
    // 🔥 Parse JSON → Map<String, Extra>
    // ─────────────────────────────────────────────
    private Map<String, Extra> parseExtras(String extrasJson, String offeringId) {

        if (extrasJson == null || extrasJson.isBlank()) {
            return new HashMap<>();
        }

        try {
            Map<String, Map<String, Object>> raw =
                    objectMapper.readValue(extrasJson, EXTRAS_TYPE);

            Map<String, Extra> result = new HashMap<>();

            for (Map.Entry<String, Map<String, Object>> entry : raw.entrySet()) {

                String key = entry.getKey();
                Map<String, Object> value = entry.getValue();

                String label = (String) value.get("label");

                int price = value.get("price") != null
                        ? ((Number) value.get("price")).intValue()
                        : 0;

                int duration = value.get("duration") != null
                        ? ((Number) value.get("duration")).intValue()
                        : 0;

                result.put(key, new Extra(key, label, price, duration));
            }

            return result;

        } catch (Exception e) {
            log.warn("extras parse failed for {}", offeringId);
            return new HashMap<>();
        }
    }

    // ─────────────────────────────────────────────
    // 🔥 Compute starting price
    // ─────────────────────────────────────────────
    private BigDecimal extractStartingPrice(Map<String, Extra> extras) {

        if (extras == null || extras.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return extras.values().stream()
                .map(Extra::getPrice)
                .filter(Objects::nonNull)
                .map(BigDecimal::valueOf)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
    }

    // ─────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────

    private String str(Object o) {
        return o == null ? null : o.toString();
    }

    private BigDecimal toBigDecimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        try { return new BigDecimal(o.toString()); }
        catch (Exception e) { return BigDecimal.ZERO; }
    }
}