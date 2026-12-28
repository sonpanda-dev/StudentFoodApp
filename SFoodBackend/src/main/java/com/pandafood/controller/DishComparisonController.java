package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.dto.compare.DishComparisonSummaryResponse;
import com.pandafood.dto.compare.PopularCompareDishResponse;
import com.pandafood.service.DishComparisonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/compare")
@RequiredArgsConstructor
@Tag(name = "Dish Price & Portion Comparison (So sánh giá & khẩu phần)")
public class DishComparisonController {

    private final DishComparisonService dishComparisonService;

    @Operation(summary = "So sánh giá, thời điểm cập nhật, khẩu phần cộng đồng và giá trị/tiền bỏ ra của cùng 1 món ăn quanh khu vực")
    @GetMapping("/dishes")
    public ResponseEntity<ApiResponse<DishComparisonSummaryResponse>> compareDish(
            @RequestParam(required = false, defaultValue = "Cơm gà") String q,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusKm,
            @RequestParam(required = false) String universityId,
            @RequestParam(required = false, defaultValue = "value") String sortBy
    ) {
        DishComparisonSummaryResponse response = dishComparisonService.compareDish(
                q, latitude, longitude, radiusKm, universityId, sortBy
        );
        return ResponseEntity.ok(ApiResponse.success("So sánh giá và khẩu phần thành công.", response));
    }

    @Operation(summary = "Danh sách các món ăn sinh viên phổ biến có thể so sánh giá & khẩu phần")
    @GetMapping("/popular-dishes")
    public ResponseEntity<ApiResponse<List<PopularCompareDishResponse>>> getPopularDishes(
            @RequestParam(required = false) String universityId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy danh sách món so sánh phổ biến thành công.",
                dishComparisonService.getPopularComparableDishes(universityId)
        ));
    }
}
