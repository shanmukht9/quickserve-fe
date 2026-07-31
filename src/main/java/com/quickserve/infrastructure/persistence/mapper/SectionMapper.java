package com.quickserve.infrastructure.persistence.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickserve.domain.entity.Section;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Maps native query Object[] rows to Section domain entity.
 *
 * IMPORTANT — ID normalisation:
 * offering_ids stored in DB by the seed script are UPPERCASE UUIDs
 * (e.g. "FB45C7512D9A11F19B1800155D2F5412").
 * The offering cache keys and all HEX() query results use lowercase.
 * We normalise to lowercase here so lookups always match.
 *
 * Column order matches SectionJpaRepository.findActiveSectionsByCity():
 * 0=id, 1=city, 2=title, 3=subtitle, 4=offering_ids(JSON),
 * 5=max_items, 6=display_order, 7=status, 8=created_at, 9=updated_at
 */
@Component
public class SectionMapper {

    private static final Logger log = LoggerFactory.getLogger(SectionMapper.class);
    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {};

    private final ObjectMapper objectMapper;

    public SectionMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Section toDomain(Object[] row) {
        String id           = str(row[0]);
        String title        = str(row[2]);
        String subtitle     = str(row[3]);
        String offeringJson = str(row[4]);
        int maxItems        = toInt(row[5]);
        int displayOrder    = toInt(row[6]);

        List<String> offeringIds = parseAndNormaliseOfferingIds(offeringJson, id);

        return new Section(id, title, subtitle, offeringIds, maxItems, displayOrder);
    }

    public List<Section> toDomainList(List<Object[]> rows) {
        return rows.stream().map(this::toDomain).toList();
    }

    /**
     * Parses the JSON array of offering IDs and normalises each to lowercase.
     * This ensures they match the LOWER(HEX(id)) values returned by offering queries.
     */
    private List<String> parseAndNormaliseOfferingIds(String json, String sectionId) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            List<String> raw = objectMapper.readValue(json, STRING_LIST);
            return raw.stream()
                    .filter(id -> id != null && !id.isBlank())
                    .map(String::toLowerCase)
                    .toList();
        } catch (Exception e) {
            log.error("Failed to parse offering_ids for sectionId={}", sectionId, e);
            return Collections.emptyList();
        }
    }

    private String str(Object o) { return o == null ? null : o.toString(); }

    private int toInt(Object o) {
        if (o == null) return 0;
        if (o instanceof Number) return ((Number) o).intValue();
        return Integer.parseInt(o.toString());
    }
}