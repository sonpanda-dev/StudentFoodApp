package com.pandafood.dto.restaurant;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActiveDealSummary {
    private String promoId;
    private String title;
    private String dealTag;
    private String conditionText;
    private String discountType;
    private BigDecimal discountValue;
    private BigDecimal minOrderValue;
    private Integer confirmCount;
    private Integer reportExpiredCount;
    private Instant endDate;
}
