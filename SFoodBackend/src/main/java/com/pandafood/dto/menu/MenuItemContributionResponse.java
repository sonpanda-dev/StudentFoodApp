package com.pandafood.dto.menu;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemContributionResponse {

    private String contributionId;
    private String placeId;
    private String placeName;
    private String categoryName;
    private String dishName;
    private BigDecimal price;
    private String description;
    private String photoUrl;
    private String status;
    private String contributorId;
    private String contributorName;
    private String reviewedById;
    private String reviewedByName;
    private String rejectionReason;
    private int rewardPointsAdded;
    private Instant createdAt;
    private Instant updatedAt;
}
