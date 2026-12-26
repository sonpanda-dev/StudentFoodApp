package com.pandafood.dto.restaurant;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantResponse {
    private String placeId;
    private String name;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String phoneNumber;
    private String website;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private BigDecimal avgPricePerPerson;
    private String openingHours;
    private String type;
    private String spotType;
    private String landmarkHint;
    private String timeSlots;
    private String liveStatus;
    private String cuisine;
    private String categories;
    private String description;
    private String avatarUrl;
    private String coverUrl;
    private String photos;
    private String amenities;
    private String studentDiscountNote;
    private Boolean groupFriendly;
    private Boolean studyFriendly;
    private String bestForTags;
    private BigDecimal ratingAverage;
    private Integer reviewCount;
    private Integer checkInCount;
    private boolean verified;
}
