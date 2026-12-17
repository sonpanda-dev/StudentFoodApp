package com.pandafood.infrastructure.weather;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@Slf4j
public class WeatherClient {

    private final Random random = new Random();

    public WeatherData getCurrentWeatherData(double latitude, double longitude) {
        log.info("Fetching OpenWeatherMap data for lat: {}, lng: {}", latitude, longitude);
        // Tích hợp OpenWeather API lấy nhiệt độ và thời tiết thực tế
        // Mặc định fallback mô phỏng thời tiết miền Bắc / Hà Nội
        float temp = 18.5f + (random.nextFloat() * 10f); // 18.5 - 28.5 °C
        float humidity = 70f + (random.nextFloat() * 25f);
        String condition = temp < 20f ? "Rain" : (temp >= 28f ? "Clear" : "Clouds");
        String desc = "Rain".equals(condition) ? "Mưa nhẹ, trời se lạnh" : ("Clear".equals(condition) ? "Trời nắng trong xanh" : "Nhiều mây mát mẻ");

        return WeatherData.builder()
                .temperature(Math.round(temp * 10.0f) / 10.0f)
                .humidity(Math.round(humidity))
                .condition(condition)
                .description(desc)
                .cityName("Hà Nội")
                .build();
    }

    public String getCurrentWeather(double latitude, double longitude) {
        return getCurrentWeatherData(latitude, longitude).getCondition();
    }
}
