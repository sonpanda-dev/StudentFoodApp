package com.pandafood.dto.promotion;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionResponse {
    private String promoId;
    private String placeId;
    private String placeName;
    private String title;
    private String description;
    private String dealTag;
    private String conditionText;
    private String promoCode;
    private String discountType;
    private BigDecimal discountValue;
    private BigDecimal minOrderValue;
    private Integer quantity;
    private Integer usedCount;
    private Integer remainingCount;
    private Integer confirmCount;
    private Integer reportExpiredCount;
    private Integer saveCount;
    private Boolean isSaved;
    private String myVote; // STILL_VALID, EXPIRED, hoặc null
    private String createdByName;
    private String createdByRole;
    private Instant startDate;
    private Instant endDate;
    private Boolean isActive;
    private String approvalStatus;
    private String rejectionReason;
    private Instant createdAt;
}
