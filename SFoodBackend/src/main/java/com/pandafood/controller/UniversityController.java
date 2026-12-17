package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.dto.restaurant.UniversityResponse;
import com.pandafood.service.UniversityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/universities")
@RequiredArgsConstructor
@Tag(name = "University Management", description = "Danh mục trường Đại học & tâm điểm tìm kiếm ẩm thực sinh viên")
public class UniversityController {

    private final UniversityService universityService;

    // API 14: Lấy danh mục trường đại học
    @GetMapping
    @Operation(summary = "API 14: Lấy danh mục trường đại học (hỗ trợ lọc theo tỉnh thành, từ khóa)")
    public ResponseEntity<ApiResponse<List<UniversityResponse>>> getUniversities(
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String keyword
    ) {
        List<UniversityResponse> list = universityService.getUniversities(province, keyword);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh mục trường đại học thành công.", list));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy thông tin chi tiết trường đại học theo ID")
    public ResponseEntity<ApiResponse<UniversityResponse>> getUniversityById(@PathVariable String id) {
        UniversityResponse response = universityService.getUniversityById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}/member-count")
    @Operation(summary = "Đếm tổng số sinh viên đã tham gia trường đại học")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUniversityMemberCount(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(universityService.getUniversityMemberCount(id)));
    }
}
