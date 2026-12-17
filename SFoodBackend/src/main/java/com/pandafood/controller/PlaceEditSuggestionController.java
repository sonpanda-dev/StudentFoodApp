package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.PlaceEditSuggestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Place Edit Suggestions (Đề xuất chỉnh sửa thông tin quán ăn)")
public class PlaceEditSuggestionController {

    private final PlaceEditSuggestionService service;

    @PostMapping("/places/{placeId}/edit-suggestions")
    @Operation(summary = "Sinh viên gửi đề xuất chỉnh sửa thông tin quán ăn")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createEditSuggestion(
            @PathVariable String placeId,
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        return ResponseEntity.ok(ApiResponse.success(
                "Đã gửi đề xuất chỉnh sửa quán ăn.",
                service.createEditSuggestion(placeId, userDetails.getUserId(), request)
        ));
    }

    @GetMapping("/places/edit-suggestions/my")
    @Operation(summary = "Lấy lịch sử đề xuất chỉnh sửa của người dùng")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getMyEditSuggestions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy danh sách đề xuất chỉnh sửa thành công.",
                service.getMyEditSuggestions(userDetails.getUserId(), page, size)
        ));
    }

    @GetMapping("/admin/edit-suggestions")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin lấy danh sách đề xuất chỉnh sửa quán ăn")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getAdminEditSuggestions(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy danh sách đề xuất chỉnh sửa thành công.",
                service.getAdminEditSuggestions(status, page, size)
        ));
    }

    @PatchMapping("/admin/edit-suggestions/{editSuggestionId}/review")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin phê duyệt hoặc từ chối đề xuất chỉnh sửa")
    public ResponseEntity<ApiResponse<Map<String, Object>>> reviewEditSuggestion(
            @PathVariable Long editSuggestionId,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        String status = body.getOrDefault("status", "APPROVED");
        String reviewNote = body.getOrDefault("reviewNote", "");
        return ResponseEntity.ok(ApiResponse.success(
                "Đã xử lý đề xuất chỉnh sửa quán ăn.",
                service.reviewEditSuggestion(editSuggestionId, status, reviewNote, userDetails.getUserId())
        ));
    }
}
