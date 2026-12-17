package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.service.PlaceHighlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Place Highlights (Tin nổi bật của quán ăn)")
public class PlaceHighlightController {

    private final PlaceHighlightService highlightService;

    @GetMapping("/restaurants/{placeId}/highlights")
    @Operation(summary = "Lấy danh sách tin nổi bật của quán ăn")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getHighlights(@PathVariable String placeId) {
        return ResponseEntity.ok(ApiResponse.success("Lấy tin nổi bật thành công.", highlightService.getHighlights(placeId)));
    }

    @PostMapping("/restaurants/{placeId}/highlights")
    @Operation(summary = "Thêm tin nổi bật cho quán ăn")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createHighlight(
            @PathVariable String placeId,
            @RequestBody Map<String, Object> request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Tạo tin nổi bật thành công.", highlightService.createHighlight(placeId, request)));
    }

    @PutMapping("/highlights/{id}")
    @Operation(summary = "Cập nhật tin nổi bật")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateHighlight(
            @PathVariable String id,
            @RequestBody Map<String, Object> request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật tin nổi bật thành công.", highlightService.updateHighlight(id, request)));
    }

    @DeleteMapping("/highlights/{id}")
    @Operation(summary = "Xóa tin nổi bật")
    public ResponseEntity<ApiResponse<Void>> deleteHighlight(@PathVariable String id) {
        highlightService.deleteHighlight(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa tin nổi bật thành công.", null));
    }
}
