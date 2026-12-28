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
public class ReviewResponse {
    private String reviewId;
    private String placeId;
    private String placeName;
    private String placeAddress;
    private AuthorSummary author;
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
    private Integer saveCount;
    private Integer shareCount;
    private Integer helpfulCount;
    private Integer commentCount;
    private Boolean isLiked;
    private Boolean isSaved;
    private Boolean isHelpful;
    private Boolean isVerifiedCheckin;
    private Integer trustScore;
    private String trustLevel;
    private List<String> trustBadges;
    private Long reportCount;
    private Boolean isReportedByMe;
    private String ownerReply;
    private Instant ownerReplyAt;
    private BigDecimal newPlaceRating;
    private Integer newTotalReviews;
    private Instant createdAt;
    private Instant updatedAt;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthorSummary {
        private String userId;
        private String fullName;
        private String avatarUrl;
        private String universityName;
        private String reviewerBadge;
        private Integer totalReviews;
    }
}
