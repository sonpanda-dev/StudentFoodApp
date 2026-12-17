package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "App Config", description = "Cấu hình ngưỡng filter phía app (quick filters)")
public class ConfigController {

    @GetMapping("/config")
    @Operation(summary = "Lấy ngưỡng filter quick-filter phía app (giá SV, khoảng cách, rating)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("studentPriceMax", 30000);
        config.put("nearbyDistanceMaxM", 500);
        config.put("highRatingMin", 4.0);
        return ResponseEntity.ok(ApiResponse.success("Lấy cấu hình ứng dụng thành công.", config));
    }
}
