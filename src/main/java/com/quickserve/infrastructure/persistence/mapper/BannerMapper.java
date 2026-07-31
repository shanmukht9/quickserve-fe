package com.quickserve.infrastructure.persistence.mapper;

import com.quickserve.domain.entity.Banner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Maps native query Object[] rows to Banner domain entity.
 * Column order must match the SELECT in BannerJpaRepository.findActiveBannersByCity().
 *
 * Index: 0=id, 1=city, 2=image_url, 3=title, 4=subtitle, 5=cta_label,
 *        6=navigate_type, 7=navigate_value, 8=scroll_to_offering_id,
 *        9=display_order, 10=status, 11=created_at, 12=updated_at
 */
@Component
public class BannerMapper {

    public Banner toDomain(Object[] row) {
        return new Banner(
                str(row[0]),    // id (HEX)
                str(row[2]),    // image_url
                str(row[3]),    // title
                str(row[4]),    // subtitle
                str(row[5]),    // cta_label
                str(row[6]),    // navigate_type
                str(row[7]),    // navigate_value
                str(row[8]),    // scroll_to_offering_id
                toInt(row[9])   // display_order
        );
    }

    public List<Banner> toDomainList(List<Object[]> rows) {
        return rows.stream().map(this::toDomain).toList();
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