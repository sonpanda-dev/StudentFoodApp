package com.pandafood.dto.restaurant;

import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantSummaryResponse {
    private String placeId;
    private String name;
    private String address;
    private String district;
    private String ward;
    private String city;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Double distanceKm;
    private String type;
    private String cuisine;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private BigDecimal avgPricePerPerson;
    private BigDecimal rating;
    private Integer totalReviews;
    private String coverPhotoUrl;
    private String avatarUrl;
    private String coverUrl;
    private Boolean isOpenNow;
    private Boolean hasReliableHours;
    private String openStatus;
    private String openStatusLabel;
    private String openingHours;
    private Boolean isVerified;
    private Boolean isPartner;
    private String verificationStatus;
    private Integer checkInCount;
    private Integer viewCount;
    private Integer favoriteCount;
    private List<String> amenities;
    private String studentDiscountNote;
    private List<String> bestForTags;
    private String universityId;
    private String universityShortName;
    @Builder.Default
    private List<String> categoryIds = new ArrayList<>();
    @Builder.Default
    private List<String> categoryNames = new ArrayList<>();
    @Builder.Default
    private List<PlaceTagSummary> tags = new ArrayList<>();
    private Boolean groupFriendly;
    private Boolean studyFriendly;
    private String openTime;
    private String closeTime;
    private Boolean is24h;
    private String spotType;
    private String landmarkHint;
    private List<String> timeSlots;
    private String liveStatus;
    private java.time.Instant liveStatusUpdatedAt;
    private String liveStatusReporterName;
    private ActiveDealSummary activeDeal;
    @Builder.Default
    private List<FeaturedDishSummary> featuredDishes = new ArrayList<>();
    @Builder.Default
    private List<ReviewSnippetSummary> recentReviewSnippets = new ArrayList<>();

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FeaturedDishSummary {
        private String itemId;
        private String name;
        private BigDecimal price;
        private String photoUrl;
        private Boolean isSignature;
        private Integer recommendCount;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReviewSnippetSummary {
        private String reviewId;
        private String authorName;
        private String authorAvatarUrl;
        private String universityShortName;
        private BigDecimal rating;
        private BigDecimal spentAmount;
        private BigDecimal portionRating;
        private BigDecimal tasteRating;
        private String diningMode;
        private String content;
        private String photoUrl;
        private Boolean verifiedCheckin;
        private java.time.Instant createdAt;
    }
}
