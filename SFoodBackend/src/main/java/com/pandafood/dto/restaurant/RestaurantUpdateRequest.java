package com.pandafood.dto.restaurant;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantUpdateRequest {
    private String phoneNumber;
    private String openingHours;
    private String description;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private List<String> amenities;
    private List<String> photos;
    private Boolean groupFriendly;
    private Boolean studyFriendly;
}
