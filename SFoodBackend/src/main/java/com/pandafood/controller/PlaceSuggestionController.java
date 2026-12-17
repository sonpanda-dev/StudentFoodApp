package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.suggestion.PlaceSuggestionRequest;
import com.pandafood.dto.suggestion.PlaceSuggestionResponse;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.PlaceSuggestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Place Suggestions (Đề xuất quán ăn mới)", description = "APIs đóng góp đề xuất địa điểm ăn uống sinh viên")
public class PlaceSuggestionController {

    private final PlaceSuggestionService placeSuggestionService;

    @Operation(summary = "Sinh viên gửi đề xuất quán ăn mới")
    @PostMapping("/places/suggestions")
    public ResponseEntity<ApiResponse<PlaceSuggestionResponse>> submitSuggestion(
            @Valid @RequestBody PlaceSuggestionRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        PlaceSuggestionResponse response = placeSuggestionService.createSuggestion(request, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Gửi đề xuất quán ăn thành công.", response));
    }

    @Operation(summary = "Xem lịch sử đề xuất của cá nhân")
    @GetMapping("/places/suggestions/my")
    public ResponseEntity<ApiResponse<PageResponse<PlaceSuggestionResponse>>> getMySuggestions(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        PageResponse<PlaceSuggestionResponse> response = placeSuggestionService.getMySuggestions(
                userDetails.getUserId(), page, size
        );
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đề xuất thành công.", response));
    }

    @Operation(summary = "Admin duyệt danh sách đề xuất quán ăn")
    @GetMapping("/admin/suggestions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<PlaceSuggestionResponse>>> getAllSuggestions(
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size
    ) {
        PageResponse<PlaceSuggestionResponse> response = placeSuggestionService.getAllSuggestions(status, page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đề xuất cho quản trị viên thành công.", response));
    }

    @Operation(summary = "Admin phê duyệt hoặc từ chối đề xuất")
    @PatchMapping("/admin/suggestions/{placeId}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PlaceSuggestionResponse>> reviewSuggestion(
            @PathVariable String placeId,
            @RequestParam(required = false) String status,
            @RequestBody(required = false) Map<String, String> body,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String finalStatus = "APPROVED";
        String note = "";
        if (body != null) {
            finalStatus = body.getOrDefault("status", status != null ? status : "APPROVED");
            note = body.getOrDefault("reviewNote", "");
        } else if (status != null) {
            finalStatus = status;
        }
        PlaceSuggestionResponse response = placeSuggestionService.reviewSuggestion(
                placeId, finalStatus, note, userDetails != null ? userDetails.getUserId() : "admin"
        );
        return ResponseEntity.ok(ApiResponse.success("Duyệt đề xuất quán ăn thành công.", response));
    }
}
