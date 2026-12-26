package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.owner.*;
import com.pandafood.dto.restaurant.RestaurantResponse;
import com.pandafood.service.OwnerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/owner")
@RequiredArgsConstructor
@Tag(name = "Owner Portal (Cổng thông tin Chủ quán & Quản lý cơ sở)", description = "Hồ sơ claim nhận quyền quán, quản lý cơ sở ẩm thực, Dashboard KPI và phản hồi đánh giá")
public class OwnerController {

    private final OwnerService ownerService;

    // ==========================================
    // 1. PLACE CLAIMS (UC-42, UC-43)
    // ==========================================
    @PostMapping("/claims")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "API 1: Nộp hồ sơ nhận quyền sở hữu quán ăn (Place Claim)")
    public ResponseEntity<ApiResponse<PlaceClaimResponse>> submitPlaceClaim(
            @Valid @RequestBody PlaceClaimRequest request,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        PlaceClaimResponse response = ownerService.submitPlaceClaim(request, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Nộp hồ sơ nhận quyền quán ăn thành công. Vui lòng chờ Ban Quản trị phê duyệt.", response));
    }

    @GetMapping("/claims/my-claim")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "API 2: Lấy thông tin hồ sơ claim mới nhất của người dùng")
    public ResponseEntity<ApiResponse<PlaceClaimResponse>> getMyLatestClaim(
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        PlaceClaimResponse response = ownerService.getMyLatestClaim(currentUserId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/claims")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "API 3: Lấy danh sách lịch sử tất cả hồ sơ claim của chủ quán")
    public ResponseEntity<ApiResponse<PageResponse<PlaceClaimResponse>>> getMyClaims(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        Pageable pageable = PageRequest.of(page, size);
        PageResponse<PlaceClaimResponse> response = ownerService.getMyClaims(currentUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/claims/{claimId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "API 4: Xem chi tiết một hồ sơ nhận quyền sở hữu quán")
    public ResponseEntity<ApiResponse<PlaceClaimResponse>> getClaimDetail(
            @PathVariable Integer claimId,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        PlaceClaimResponse response = ownerService.getClaimDetail(claimId, currentUserId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/claims/{claimId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "API 5: Hủy đơn yêu cầu nhận quyền sở hữu đang ở trạng thái PENDING")
    public ResponseEntity<ApiResponse<Void>> cancelClaim(
            @PathVariable Integer claimId,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        ownerService.cancelClaim(claimId, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Đã hủy đơn nhận quyền sở hữu thành công", null));
    }

    @PutMapping("/claims/{claimId}/resubmit")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "API 6: Bổ sung minh chứng và gửi lại đơn claim sau khi bị từ chối")
    public ResponseEntity<ApiResponse<PlaceClaimResponse>> resubmitClaim(
            @PathVariable Integer claimId,
            @Valid @RequestBody PlaceClaimRequest request,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        PlaceClaimResponse response = ownerService.resubmitClaim(claimId, request, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Đã gửi lại hồ sơ nhận quyền thành công", response));
    }

    // ==========================================
    // 2. OWNER PROFILE (UC-44)
    // ==========================================
    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "API 7: Lấy thông tin hồ sơ chủ quán (OwnerProfile)")
    public ResponseEntity<ApiResponse<OwnerProfileResponse>> getOwnerProfile(
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        OwnerProfileResponse response = ownerService.getOwnerProfile(currentUserId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "API 8: Cập nhật thông tin hồ sơ chủ quán")
    public ResponseEntity<ApiResponse<OwnerProfileResponse>> updateOwnerProfile(
            @Valid @RequestBody OwnerProfileUpdateRequest request,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        OwnerProfileResponse response = ownerService.updateOwnerProfile(request, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật hồ sơ chủ quán thành công", response));
    }

    // ==========================================
    // 3. OWNER PLACE MANAGEMENT (UC-44, UC-47)
    // ==========================================
    @GetMapping("/place")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "API 9: Lấy thông tin chi tiết đầy đủ quán ăn đang thuộc quyền quản lý")
    public ResponseEntity<ApiResponse<RestaurantResponse>> getOwnerPlace(
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        RestaurantResponse response = ownerService.getOwnerPlace(currentUserId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/place")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "API 10: Cập nhật thông tin quán ăn (tên, số ĐT, giờ mở cửa, ảnh, tiện ích)")
    public ResponseEntity<ApiResponse<RestaurantResponse>> updateOwnerPlace(
            @Valid @RequestBody OwnerPlaceUpdateRequest request,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        RestaurantResponse response = ownerService.updateOwnerPlace(request, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thông tin quán ăn thành công", response));
    }

    @PostMapping("/place/request-delete")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "API 11: Gửi yêu cầu xóa / ngừng kinh doanh quán ăn lên Admin xét duyệt")
    public ResponseEntity<ApiResponse<Void>> requestDeletePlace(
            @RequestBody(required = false) PlaceDeleteRequest request,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        ownerService.requestDeletePlace(request, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Đã gửi yêu cầu xóa nhà hàng lên Ban Quản trị xét duyệt.", null));
    }

    @DeleteMapping("/place/request-delete")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "API 12: Hủy yêu cầu xóa quán ăn đang ở trạng thái chờ duyệt")
    public ResponseEntity<ApiResponse<Void>> cancelDeletePlaceRequest(
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        ownerService.cancelDeletePlaceRequest(currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Đã hủy yêu cầu xóa nhà hàng thành công.", null));
    }

    @GetMapping("/place/location-change-request")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "Lấy yêu cầu đổi địa chỉ mới nhất của quán")
    public ResponseEntity<ApiResponse<LocationChangeRequestResponse>> getLatestLocationChangeRequest(
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        return ResponseEntity.ok(ApiResponse.success(ownerService.getLatestLocationChangeRequest(currentUserId)));
    }

    @PostMapping("/place/location-change-request")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "Gửi yêu cầu đổi địa chỉ / tọa độ quán lên Admin xét duyệt")
    public ResponseEntity<ApiResponse<LocationChangeRequestResponse>> submitLocationChangeRequest(
            @Valid @RequestBody LocationChangeRequest request,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        LocationChangeRequestResponse response = ownerService.submitLocationChangeRequest(request, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đã gửi yêu cầu đổi địa chỉ quán lên Quản trị viên xét duyệt.", response));
    }

    @DeleteMapping("/place/location-change-request")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "Hủy yêu cầu đổi địa chỉ đang chờ duyệt")
    public ResponseEntity<ApiResponse<Void>> cancelLocationChangeRequest(
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        ownerService.cancelLocationChangeRequest(currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Đã hủy yêu cầu đổi địa chỉ.", null));
    }

    // ==========================================
    // 4. OWNER DASHBOARD & REVIEWS (UC-45, UC-46)
    // ==========================================
    @GetMapping("/dashboard/overview")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "API 13: Lấy số liệu thống kê Dashboard tổng quan (KPI đánh giá, món ăn, voucher)")
    public ResponseEntity<ApiResponse<OwnerDashboardOverviewResponse>> getDashboardOverview(
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        OwnerDashboardOverviewResponse response = ownerService.getDashboardOverview(currentUserId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/dashboard/reviews")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "API 14: Lấy danh sách đánh giá của quán ăn kèm trạng thái đã/chưa phản hồi")
    public ResponseEntity<ApiResponse<PageResponse<OwnerReviewResponse>>> getOwnerReviews(
            @RequestParam(required = false) Boolean replied,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        PageResponse<OwnerReviewResponse> response = ownerService.getOwnerReviews(currentUserId, replied, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/dashboard/reviews/{reviewId}/reply")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "Chủ quán phản hồi đánh giá của sinh viên")
    public ResponseEntity<ApiResponse<OwnerReviewResponse>> replyToReview(
            @PathVariable String reviewId,
            @Valid @RequestBody OwnerReplyRequest request,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        OwnerReviewResponse response = ownerService.replyToReview(reviewId, request, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Đã phản hồi đánh giá thành công", response));
    }
}
