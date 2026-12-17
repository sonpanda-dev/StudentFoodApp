package com.pandafood.dto.promotion;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionUseResponse {

    private String promoId;
    private String promoCode;
    private String placeId;
    private BigDecimal orderAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private Integer newUsedCount;
    private Integer remainingCount;
    private Boolean isSuccess;
    private String message;
}
