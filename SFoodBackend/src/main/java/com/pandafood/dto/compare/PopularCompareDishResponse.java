package com.pandafood.dto.compare;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PopularCompareDishResponse {
    private String keyword;
    private String label;
    private Integer placeCount;
    private BigDecimal avgPrice;
    private BigDecimal minPrice;
    private Instant latestUpdatedAt;
}
