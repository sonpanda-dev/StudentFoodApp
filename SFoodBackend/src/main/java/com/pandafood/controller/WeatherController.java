package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.infrastructure.weather.WeatherClient;
import com.pandafood.infrastructure.weather.WeatherData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/weather")
@RequiredArgsConstructor
@Tag(name = "Weather API (Dịch vụ thời tiết cho sinh viên khám phá ẩm thực)")
public class WeatherController {

    private final WeatherClient weatherClient;

    @GetMapping("/current")
    @Operation(summary = "Lấy dữ liệu thời tiết hiện tại theo tọa độ GPS")
    public ResponseEntity<ApiResponse<WeatherData>> getCurrentWeather(
            @RequestParam double latitude,
            @RequestParam double longitude
    ) {
        WeatherData data = weatherClient.getCurrentWeatherData(latitude, longitude);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin thời tiết thành công.", data));
    }
}
