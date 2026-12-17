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
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private BigDecimal avgPricePerPerson;
    private String openingHours;
    private String categories;
    private String photos;
    private String amenities;
    private String studentDiscountNote;
    private String bestForTags;
    private BigDecimal ratingAverage;
    private Integer reviewCount;
    private Integer checkInCount;
    private boolean verified;
}
