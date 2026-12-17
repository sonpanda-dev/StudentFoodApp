package com.pandafood.infrastructure.weather;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherData {
    private float temperature;
    private float humidity;
    private String condition; // CLEAR, CLOUDS, RAIN, DRIZZLE, THUNDERSTORM, SNOW
    private String description;
    private String cityName;
}
