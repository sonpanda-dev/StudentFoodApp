package com.pandafood.dto.ai;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiPlaceRecommendation {

    private String placeId;
    private String placeName;
    private String shortDescription;
    private String imageUrl;
    private Float rating;
    private Integer totalReviews;
    private String priceRange;
    private String cuisine;
    private String address;
    private String reason;
    private Double latitude;
    private Double longitude;
}
