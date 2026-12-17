package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.service.TrendingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/trending")
@RequiredArgsConstructor
@Tag(name = "Trending (Xu hướng ẩm thực theo trường/khu vực)")
public class TrendingController {

    private final TrendingService trendingService;

    @GetMapping("/places")
    @Operation(summary = "Top quán ăn trending theo trường/khu vực trong N ngày (period: 24h, 7d, 30d...)")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getTrendingPlaces(
            @RequestParam(required = false) String universityId,
            @RequestParam(required = false, defaultValue = "7d") String period,
            @RequestParam(required = false, defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy danh sách quán trending thành công.",
                trendingService.getTrendingPlaces(universityId, period, limit)
        ));
    }

    @GetMapping("/dishes")
    @Operation(summary = "Top món ăn trending theo trường/khu vực")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getTrendingDishes(
            @RequestParam(required = false) String universityId,
            @RequestParam(required = false, defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy danh sách món trending thành công.",
                trendingService.getTrendingDishes(universityId, limit)
        ));
    }
}
