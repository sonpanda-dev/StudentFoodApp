package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.SearchHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/search-history")
@RequiredArgsConstructor
@Tag(name = "Search Histories (Lịch sử tìm kiếm)")
public class SearchHistoryController {

    private final SearchHistoryService searchHistoryService;

    @GetMapping
    @Operation(summary = "Lấy lịch sử tìm kiếm gần đây của người dùng")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getRecentSearches(
            @RequestParam(defaultValue = "20") int limit,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        return ResponseEntity.ok(ApiResponse.success(searchHistoryService.getRecentSearches(userDetails.getUserId(), limit)));
    }

    @PostMapping
    @Operation(summary = "Lưu một từ khóa tìm kiếm")
    public ResponseEntity<ApiResponse<Map<String, Object>>> saveSearch(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        String keyword = body.get("keyword");
        String placeId = body.get("placeId");
        return ResponseEntity.ok(ApiResponse.success(
                "Đã lưu lịch sử tìm kiếm.",
                searchHistoryService.recordSearch(userDetails.getUserId(), keyword, placeId)
        ));
    }

    @DeleteMapping("/{historyId}")
    @Operation(summary = "Xóa một mục lịch sử tìm kiếm")
    public ResponseEntity<ApiResponse<Void>> deleteItem(
            @PathVariable Long historyId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        searchHistoryService.deleteSearchItem(userDetails.getUserId(), historyId);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa mục lịch sử tìm kiếm.", null));
    }

    @DeleteMapping
    @Operation(summary = "Xóa toàn bộ lịch sử tìm kiếm")
    public ResponseEntity<ApiResponse<Void>> clearAll(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        searchHistoryService.clearAll(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Đã xóa toàn bộ lịch sử tìm kiếm.", null));
    }
}
