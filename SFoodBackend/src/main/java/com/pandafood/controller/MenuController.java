package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.menu.*;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.MenuItemContributionService;
import com.pandafood.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Menu Management (Thực đơn & Nhóm món quán ăn sinh viên)")
public class MenuController {

    private final MenuService menuService;
    private final MenuItemContributionService menuItemContributionService;

    @Operation(summary = "API 1: Lấy thực đơn đầy đủ của quán phân nhóm theo danh mục (UC-15)")
    @GetMapping("/restaurants/{placeId}/menu")
    public ResponseEntity<ApiResponse<MenuResponse>> getRestaurantMenu(
            @PathVariable String placeId,
            @RequestParam(required = false, defaultValue = "false") boolean includeUnavailable,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        MenuResponse response = menuService.getRestaurantMenu(placeId, includeUnavailable, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Lấy thực đơn quán ăn thành công.", response));
    }

    @Operation(summary = "API 2: Xem chi tiết một món ăn kèm thông tin nhóm món")
    @GetMapping("/menu-items/{itemId}")
    public ResponseEntity<ApiResponse<MenuItemDetailResponse>> getMenuItemDetail(
            @PathVariable String itemId
    ) {
        MenuItemDetailResponse response = menuService.getMenuItemDetail(itemId);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết món ăn thành công.", response));
    }

    @Operation(summary = "API 3: Chủ quán tạo nhóm danh mục thực đơn mới")
    @PostMapping("/restaurants/{placeId}/menu-categories")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<MenuCategoryResponse>> createCategory(
            @PathVariable String placeId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody MenuCategoryRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        MenuCategoryResponse response = menuService.createCategory(userDetails.getUserId(), placeId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo nhóm danh mục thực đơn thành công.", response));
    }

    @Operation(summary = "API 4: Chủ quán cập nhật tên hoặc thứ tự hiển thị nhóm danh mục")
    @PutMapping("/menu-categories/{categoryId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<MenuCategoryResponse>> updateCategory(
            @PathVariable String categoryId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody MenuCategoryRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        MenuCategoryResponse response = menuService.updateCategory(userDetails.getUserId(), categoryId, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật nhóm danh mục thực đơn thành công.", response));
    }

    @Operation(summary = "API 5: Chủ quán xóa nhóm danh mục (các món chuyển sang Uncategorized)")
    @DeleteMapping("/menu-categories/{categoryId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteCategory(
            @PathVariable String categoryId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        menuService.deleteCategory(userDetails.getUserId(), categoryId);
        return ResponseEntity.ok(ApiResponse.success("Xóa nhóm danh mục thực đơn thành công. Các món ăn đã được chuyển sang nhóm chưa phân loại.", Map.of("categoryId", categoryId)));
    }

    @Operation(summary = "API 6: Chủ quán thêm món ăn mới vào thực đơn (UC-17)")
    @PostMapping("/restaurants/{placeId}/menu-items")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemDetailResponse>> createMenuItem(
            @PathVariable String placeId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody MenuItemRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        MenuItemDetailResponse response = menuService.createMenuItem(userDetails.getUserId(), placeId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thêm món ăn vào thực đơn thành công.", response));
    }

    @Operation(summary = "API 7: Chủ quán cập nhật toàn diện thông tin món ăn")
    @PutMapping("/menu-items/{itemId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemDetailResponse>> updateMenuItem(
            @PathVariable String itemId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody MenuItemUpdateRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        MenuItemDetailResponse response = menuService.updateMenuItem(userDetails.getUserId(), itemId, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thông tin món ăn thành công.", response));
    }

    @Operation(summary = "API 8: Chủ quán bật/tắt tình trạng Còn/Hết món tức thì (UC-18)")
    @PatchMapping("/menu-items/{itemId}/availability")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemSummaryResponse>> updateItemAvailability(
            @PathVariable String itemId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody MenuItemAvailabilityRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        MenuItemSummaryResponse response = menuService.updateItemAvailability(userDetails.getUserId(), itemId, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật tình trạng món ăn thành công.", response));
    }

    @Operation(summary = "API 9: Chủ quán xóa hoặc ẩn món ăn khỏi thực đơn (Soft Delete)")
    @DeleteMapping("/menu-items/{itemId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteMenuItem(
            @PathVariable String itemId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        menuService.deleteMenuItem(userDetails.getUserId(), itemId);
        return ResponseEntity.ok(ApiResponse.success("Xóa món ăn khỏi thực đơn thành công.", Map.of("itemId", itemId)));
    }

    @Operation(summary = "API 10: Sinh viên/Người dùng đóng góp món ăn mới vào thực đơn")
    @PostMapping("/restaurants/{placeId}/menu-contributions")
    public ResponseEntity<ApiResponse<MenuItemContributionResponse>> contributeMenuItem(
            @PathVariable String placeId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody MenuItemContributionRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        MenuItemContributionResponse response = menuItemContributionService.createContribution(
                userDetails.getUserId(), placeId, request
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đóng góp món ăn thành công, đang chờ duyệt.", response));
    }

    @Operation(summary = "API 11: Lấy danh sách đóng góp món ăn của quán theo trạng thái")
    @GetMapping("/restaurants/{placeId}/menu-contributions")
    public ResponseEntity<ApiResponse<List<MenuItemContributionResponse>>> getMenuContributions(
            @PathVariable String placeId,
            @RequestParam(required = false) String status
    ) {
        List<MenuItemContributionResponse> response = menuItemContributionService.getContributionsByPlace(placeId, status);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đóng góp món ăn thành công.", response));
    }

    @Operation(summary = "API 12: Admin lấy danh sách tất cả các đóng góp thực đơn đang chờ duyệt")
    @GetMapping("/menu-contributions/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<MenuItemContributionResponse>>> getPendingContributions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        PageResponse<MenuItemContributionResponse> response = menuItemContributionService.getPendingContributions(page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đóng góp chờ duyệt thành công.", response));
    }

    @Operation(summary = "API 13: Chủ quán hoặc Admin duyệt/từ chối đóng góp món ăn vào thực đơn")
    @PutMapping("/menu-contributions/{contributionId}/review")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemContributionResponse>> reviewMenuContribution(
            @PathVariable String contributionId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody MenuItemContributionReviewRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        MenuItemContributionResponse response = menuItemContributionService.reviewContribution(
                userDetails.getUserId(), contributionId, request
        );
        return ResponseEntity.ok(ApiResponse.success("Duyệt đóng góp thực đơn thành công.", response));
    }

    @Operation(summary = "API 14: Sinh viên bình chọn 'Món nên thử' (Toggle Recommend)")
    @PostMapping("/menu-items/{itemId}/recommend")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleRecommendMenuItem(
            @PathVariable String itemId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        Map<String, Object> response = menuService.toggleRecommendMenuItem(userDetails.getUserId(), itemId);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật bình chọn món nên thử thành công.", response));
    }
}
