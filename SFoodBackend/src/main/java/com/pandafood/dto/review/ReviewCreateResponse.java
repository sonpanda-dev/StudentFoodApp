package com.pandafood.dto.review;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewCreateResponse {
    private String reviewId;
    private String placeId;
    private BigDecimal rating;
    private BigDecimal tasteRating;
    private BigDecimal portionRating;
    private BigDecimal hygieneRating;
    private BigDecimal priceRating;
    private BigDecimal spaceRating;
    private BigDecimal serviceRating;
    private BigDecimal spentAmount;
    private List<String> orderedItems;
    private String diningMode;
    private String visitTimeSlot;
    private String visitedAt;
    private String title;
    private String content;
    private String tags;
    private List<String> mediaUrls;
    private Integer likeCount;
    private Integer commentCount;
    private Integer helpfulCount;
    private Boolean isVerifiedCheckin;
    private Integer trustScore;
    private String trustLevel;
    private List<String> trustBadges;
    private Integer rewardPointsAdded;
    private BigDecimal newPlaceRating;
    private Integer newTotalReviews;
    private Instant createdAt;
}
