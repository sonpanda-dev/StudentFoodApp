package com.pandafood.dto.suggestion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceSuggestionResponse {
    private String placeId;
    private Long suggestionId;
    private String suggestedBy;
    private String suggesterName;
    private String placeName;
    private String placeType;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String phone;
    private String website;
    private String openingHours;
    private String priceRange;
    private String cuisine;
    private String description;
    private List<String> images;
    private List<String> features;
    private String status;
    private String reviewedBy;
    private String reviewNote;
    private String approvedPlaceId;
    private Instant createdAt;
    private Instant updatedAt;
}
