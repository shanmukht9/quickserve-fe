package com.quickserve.infrastructure.persistence.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickserve.domain.entity.MenuOffering;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

/**
 * Maps native query Object[] rows to MenuOffering domain entity.
 *
 * Column order matches ServiceOfferingJpaRepository.findActiveOfferingsBySubCategory():
 * 0=id, 1=name, 2=description, 3=image_url, 4=extras(JSON),
 * 5=offering_content(JSON), 6=rating_avg, 7=booking_count,
 * 8=booking_label, 9=status, 10=sub_category_id, 11=sort_order
 */
@Component
public class MenuOfferingMapper {

    private static final Logger log = LoggerFactory.getLogger(MenuOfferingMapper.class);
    private static final TypeReference<List<Map<String, Object>>> LIST_MAP = new TypeReference<>() {};
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};

    private final ObjectMapper objectMapper;

    public MenuOfferingMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public MenuOffering toDomain(Object[] row, String commonContentJson) {

        return new MenuOffering(
                str(row[0]),                         // id
                str(row[1]),                         // name
                str(row[2]),                         // description
                str(row[3]),                         // imageUrl
                toBigDecimal(row[6]),                // ratingAvg
                toInt(row[7]),                       // bookingCount
                str(row[8]),                         // bookingLabel
                str(row[9]),                         // status
                str(row[10]),                        // subCategoryId
                toInt(row[11]),                      // sortOrder
                toExtrasList(str(row[4])),           // extras ✅
                mergeContent(commonContentJson, str(row[5])) // offeringContent ✅
        );
    }

    private Map<String, Object> mergeContent(String commonJson, String offeringJson) {

        try {
            Map<String, Object> common =
                    (commonJson == null || commonJson.isBlank())
                            ? new HashMap<>()
                            : objectMapper.readValue(commonJson, new TypeReference<>() {});

            Map<String, Object> offering =
                    (offeringJson == null || offeringJson.isBlank())
                            ? new HashMap<>()
                            : objectMapper.readValue(offeringJson, new TypeReference<>() {});

            List<Map<String, Object>> commonSections =
                    (List<Map<String, Object>>) common.getOrDefault("sections", new ArrayList<>());

            List<Map<String, Object>> offeringSections =
                    (List<Map<String, Object>>) offering.getOrDefault("sections", new ArrayList<>());

            List<Map<String, Object>> merged = new ArrayList<>(commonSections);
            merged.addAll(offeringSections);

            Map<String, Object> result = new HashMap<>();
            result.put("sections", merged);

            return result;

        } catch (Exception e) {
            log.warn("content merge failed");
            return Collections.emptyMap();
        }
    }


    private List<Map<String, Object>> toExtrasList(String json) {

        if (json == null || json.isBlank() || "null".equalsIgnoreCase(json)) {
            return Collections.emptyList();
        }

        try {
            Map<String, Map<String, Object>> map =
                    objectMapper.readValue(json, new TypeReference<>() {});

            return new ArrayList<>(map.values());

        } catch (Exception e) {
            log.warn("extras parse failed");
            return Collections.emptyList();
        }
    }
    public List<MenuOffering> toDomainList(List<Object[]> rows, String commonContentJson) {
        return rows.stream()
                .map(row -> toDomain(row, commonContentJson))
                .toList();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────


    private List<Map<String, Object>> parseListMap(String json, String field, String id) {

        if (json == null || json.isBlank() || "null".equalsIgnoreCase(json)) {
            return Collections.emptyList();
        }

        try {
            // JSON is object → convert values to list
            Map<String, Map<String, Object>> map =
                    objectMapper.readValue(json, new TypeReference<>() {});

            return map.values().stream().toList();

        } catch (Exception e) {
            log.warn("Failed to parse {} for offeringId={}", field, id);
            return Collections.emptyList();
        }
    }

    private Map<String, Object> parseMap(String json, String field, String id) {
        if (json == null || json.isBlank() || "null".equals(json)) return Collections.emptyMap();
        try {
            return objectMapper.readValue(json, MAP_TYPE);
        } catch (Exception e) {
            log.warn("Failed to parse {} for offeringId={}", field, id);
            return Collections.emptyMap();
        }
    }

    private String str(Object o) { return o == null ? null : o.toString(); }

    private BigDecimal toBigDecimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        try { return new BigDecimal(o.toString()); } catch (Exception e) { return BigDecimal.ZERO; }
    }

    private int toInt(Object o) {
        if (o == null) return 0;
        if (o instanceof Number) return ((Number) o).intValue();
        try { return Integer.parseInt(o.toString()); } catch (Exception e) { return 0; }
    }
}