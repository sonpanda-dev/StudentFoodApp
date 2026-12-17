package com.pandafood.dto.promotion;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyPromotionResponse {
    private String promoId;
    private String promoCode;
    private String discountType;
    private BigDecimal discountValue;
    private BigDecimal orderAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private Boolean isValid;
}
