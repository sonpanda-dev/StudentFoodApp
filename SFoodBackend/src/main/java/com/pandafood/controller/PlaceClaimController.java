package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.owner.PlaceClaimRequest;
import com.pandafood.dto.owner.PlaceClaimResponse;
import com.pandafood.service.PlaceClaimService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/claims")
@RequiredArgsConstructor
@Tag(name = "Place Claim (Xác nhận chủ quyền quán ăn)")
public class PlaceClaimController {

    private final PlaceClaimService claimService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Nộp hồ sơ nhận quyền sở hữu quán ăn (Place Claim)")
    public ResponseEntity<ApiResponse<PlaceClaimResponse>> submitPlaceClaim(
            @Valid @RequestBody PlaceClaimRequest request,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        PlaceClaimResponse response = claimService.submitPlaceClaim(request, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Nộp hồ sơ nhận quyền quán ăn thành công.", response));
    }

    @GetMapping("/my-claim")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lấy hồ sơ claim mới nhất của người dùng")
    public ResponseEntity<ApiResponse<PlaceClaimResponse>> getMyLatestClaim(
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        PlaceClaimResponse response = claimService.getMyLatestClaim(currentUserId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lấy danh sách các đơn claim của người dùng")
    public ResponseEntity<ApiResponse<PageResponse<PlaceClaimResponse>>> getMyClaims(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        Pageable pageable = PageRequest.of(page, size);
        PageResponse<PlaceClaimResponse> response = claimService.getMyClaims(currentUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{claimId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Xem chi tiết một đơn claim")
    public ResponseEntity<ApiResponse<PlaceClaimResponse>> getClaimDetail(
            @PathVariable Integer claimId,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        PlaceClaimResponse response = claimService.getClaimDetail(claimId, currentUserId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{claimId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Hủy đơn claim đang chờ duyệt")
    public ResponseEntity<ApiResponse<Void>> cancelClaim(
            @PathVariable Integer claimId,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        claimService.cancelClaim(claimId, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Đã hủy đơn nhận quyền quán ăn thành công", null));
    }

    @PutMapping("/{claimId}/resubmit")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Nộp lại minh chứng cho đơn claim bị từ chối")
    public ResponseEntity<ApiResponse<PlaceClaimResponse>> resubmitClaim(
            @PathVariable Integer claimId,
            @Valid @RequestBody PlaceClaimRequest request,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        PlaceClaimResponse response = claimService.resubmitClaim(claimId, request, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Đã gửi lại hồ sơ nhận quyền thành công", response));
    }
}
