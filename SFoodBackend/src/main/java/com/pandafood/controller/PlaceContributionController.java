package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.contribution.ContributionCreateRequest;
import com.pandafood.dto.contribution.ContributionResponse;
import com.pandafood.dto.contribution.ContributionStatusRequest;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.PlaceContributionService;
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

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Place Contributions (Ảnh đóng góp quán ăn từ sinh viên)")
public class PlaceContributionController {

    private final PlaceContributionService contributionService;

    @Operation(summary = "API 11: Lấy danh sách ảnh đóng góp cộng đồng đã duyệt của quán ăn")
    @GetMapping("/restaurants/{placeId}/contributions")
    public ResponseEntity<ApiResponse<List<ContributionResponse>>> getApprovedContributions(
            @PathVariable String placeId
    ) {
        List<ContributionResponse> response = contributionService.getApprovedContributions(placeId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách ảnh đóng góp thành công.", response));
    }

    @Operation(summary = "API 12: Sinh viên gửi ảnh đóng góp cho quán ăn (UC-24)")
    @PostMapping("/restaurants/{placeId}/contributions")
    public ResponseEntity<ApiResponse<ContributionResponse>> createContribution(
            @PathVariable String placeId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ContributionCreateRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        ContributionResponse response = contributionService.createContribution(
                userDetails.getUserId(), placeId, request
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Gửi ảnh đóng góp thành công! Ảnh của bạn đang chờ kiểm duyệt.", response));
    }

    @Operation(summary = "API 13: Quản trị viên lấy danh sách ảnh đóng góp chờ duyệt")
    @GetMapping("/admin/contributions/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<ContributionResponse>>> getPendingContributions(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        PageResponse<ContributionResponse> response = contributionService.getPendingContributions(page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách ảnh chờ duyệt thành công.", response));
    }

    @Operation(summary = "API 14: Quản trị viên duyệt hoặc từ chối ảnh đóng góp (UC-46)")
    @PatchMapping("/admin/contributions/{contributionId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ContributionResponse>> updateContributionStatus(
            @PathVariable String contributionId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ContributionStatusRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        ContributionResponse response = contributionService.updateContributionStatus(
                userDetails.getUserId(), contributionId, request
        );
        return ResponseEntity.ok(ApiResponse.success("Phê duyệt ảnh đóng góp thành công.", response));
    }
}
