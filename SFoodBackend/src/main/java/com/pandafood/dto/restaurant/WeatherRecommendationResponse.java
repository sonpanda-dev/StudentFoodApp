package com.pandafood.dto.restaurant;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherRecommendationResponse {
    private WeatherInfo weather;
    private String profile; // MORNING, COLD_OR_WET, HOT, NEUTRAL
    private String recommendationMessage;
    private List<WeatherSuggestionItem> suggestions;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WeatherInfo {
        private float temperature;
        private float humidity;
        private String condition;
        private String description;
        private String cityName;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WeatherSuggestionItem {
        private String itemId;
        private String itemName;
        private BigDecimal price;
        private String photoUrl;
        private String placeId;
        private String restaurantName;
        private Double distanceKm;
    }
}
