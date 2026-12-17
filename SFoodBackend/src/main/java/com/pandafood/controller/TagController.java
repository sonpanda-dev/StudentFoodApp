package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.service.FoodTagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Tags (Nhãn đánh giá & món ăn)")
public class TagController {

    private final FoodTagService foodTagService;

    @GetMapping("/tags")
    @Operation(summary = "Lấy danh sách nhãn đặc điểm / tiện ích đang hoạt động (hỗ trợ lọc theo groupType: SPACE, FACILITY, VIBE)")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getTags(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String groupType
    ) {
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách nhãn thành công.", foodTagService.getActiveTags(type, groupType)));
    }

    @GetMapping({"/places/{placeId}/tags", "/restaurants/{placeId}/tags"})
    @Operation(summary = "Lấy danh sách nhãn đặc điểm / tiện ích của quán ăn (sắp xếp theo lượt bình chọn)")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getPlaceTags(@PathVariable String placeId) {
        return ResponseEntity.ok(ApiResponse.success("Lấy nhãn tiện ích quán ăn thành công.", foodTagService.getTagsForPlace(placeId)));
    }

    @PostMapping({"/places/{placeId}/tags/{tagId}/vote", "/restaurants/{placeId}/tags/{tagId}/vote"})
    @Operation(summary = "Bình chọn / gắn nhãn đặc điểm tiện ích cho quán ăn")
    public ResponseEntity<ApiResponse<Map<String, Object>>> votePlaceTag(
            @PathVariable String placeId,
            @PathVariable String tagId
    ) {
        return ResponseEntity.ok(ApiResponse.success("Đã bình chọn nhãn tiện ích cho quán.", foodTagService.votePlaceTag(placeId, tagId)));
    }

    @PostMapping("/admin/tags")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin tạo nhãn mới")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createTag(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(ApiResponse.success("Tạo nhãn thành công.", foodTagService.createTag(request)));
    }
}
