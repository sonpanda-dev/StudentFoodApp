package com.pandafood.dto.review;

import lombok.*;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceReviewSummaryResponse {
    private String placeId;
    private BigDecimal avgRating;
    private Long totalReviews;
    private BigDecimal avgTasteRating;
    private BigDecimal avgPortionRating;
    private BigDecimal avgHygieneRating;
    private BigDecimal avgPriceRating;
    private BigDecimal avgSpaceRating;
    private BigDecimal avgServiceRating;
    private BigDecimal avgSpentAmount;
    private Long verifiedCheckinCount;
    private Long withPhotoCount;
    private Long structuredReviewCount;
    private Map<Integer, Long> ratingDistribution;
}
