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
public class RestaurantDetailResponse {
    private String placeId;
    private String name;
    private String address;
    private String district;
    private String ward;
    private String city;
    private String phoneNumber;
    private String website;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private BigDecimal ratingAverage;
    private Integer reviewCount;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private BigDecimal avgPricePerPerson;
    private String openingHours;
    private Boolean isOpenNow;
    private Boolean hasReliableHours;
    private String openStatus;
    private String openStatusLabel;
    private String type;
    private String cuisine;
    private String description;
    private String verificationStatus;
    private Integer checkInCount;
    private Integer viewCount;
    private Integer favoriteCount;
    private String avatarUrl;
    private String coverUrl;
    private List<String> amenities;
    private String studentDiscountNote;
    private List<String> bestForTags;
    private String universityId;
    private String universityShortName;
    private List<String> photos;
    private OwnerSummary owner;
    private Boolean isFavorited;
    private List<PromotionSummary> activePromotions;
    private List<MenuItemSummary> featuredMenuItems;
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

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OwnerSummary {
        private String ownerId;
        private String fullName;
        private Boolean isVerified;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PromotionSummary {
        private String promoId;
        private String code;
        private String title;
        private BigDecimal discountValue;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MenuItemSummary {
        private String itemId;
        private String name;
        private BigDecimal price;
        private String photoUrl;
        private Integer recommendCount;
        private Boolean isSignature;
    }
}
