package com.pandafood.dto.owner;

import lombok.*;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OwnerDashboardOverviewResponse {

    private String placeId;
    private String placeName;
    private String address;
    private String avatarUrl;
    private String coverPhotoUrl;
    private boolean isOpenNow;

    private BigDecimal ratingAverage;
    private Integer totalReviews;
    private Map<Integer, Long> ratingDistribution; // 5: 95, 4: 25, 3: 5, 2: 2, 1: 1

    private Integer totalMenuItems;
    private Integer availableMenuItems;
    private Integer outOfStockMenuItems;

    private Integer activeVouchersCount;
    private Integer totalFavoritesCount;

    private String claimStatus; // APPROVED, DELETE_PENDING
}
