package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.dto.promotion.PromotionCreateRequest;
import com.pandafood.dto.promotion.PromotionResponse;
import com.pandafood.dto.promotion.PromotionStatusRequest;
import com.pandafood.dto.promotion.PromotionVoteRequest;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.PromotionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Promotions & Student Deals (Bảng tin Ưu đãi tại quán)")
public class PromotionController {

    private final PromotionService promotionService;

    @Operation(summary = "Lấy bảng tin ưu đãi đang áp dụng của quán (kèm trạng thái đã lưu & xác nhận của user)")
    @GetMapping("/restaurants/{placeId}/promotions")
    public ResponseEntity<ApiResponse<List<PromotionResponse>>> getRestaurantPromotions(
            @PathVariable String placeId,
            @RequestParam(required = false, defaultValue = "true") boolean activeOnly,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String userId = userDetails != null ? userDetails.getUserId() : null;
        List<PromotionResponse> response = promotionService.getRestaurantPromotions(placeId, activeOnly, userId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách ưu đãi thành công.", response));
    }

    @Operation(summary = "Batch: lấy deal đang hiệu lực theo placeIds hoặc theo trường đại học (cho Home)")
    @GetMapping("/promotions/active")
    public ResponseEntity<ApiResponse<Object>> getActiveDeals(
            @RequestParam(required = false) String placeIds,
            @RequestParam(required = false) String universityId,
            @RequestParam(required = false, defaultValue = "20") int limit,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String userId = userDetails != null ? userDetails.getUserId() : null;
        if (placeIds != null && !placeIds.isBlank()) {
            List<String> ids = Arrays.stream(placeIds.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(
                    "Lấy ưu đãi đang áp dụng thành công.",
                    promotionService.getActiveDealsByPlaceIds(ids, userId)
            ));
        }
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy ưu đãi đang áp dụng thành công.",
                promotionService.getActiveDealsByUniversity(universityId, limit, userId)
        ));
    }

    @Operation(summary = "Chủ quán đăng thông báo ưu đãi mới tại quán (chờ Quản trị viên duyệt)")
    @PostMapping("/restaurants/{placeId}/promotions")
    @PreAuthorize("hasAnyRole('OWNER', 'STUDENT')")
    public ResponseEntity<ApiResponse<PromotionResponse>> createPromotion(
            @PathVariable String placeId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody PromotionCreateRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        PromotionResponse response = promotionService.createPromotion(userDetails.getUserId(), placeId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đã gửi ưu đãi chờ Quản trị viên phê duyệt.", response));
    }

    @Operation(summary = "Chủ quán/người tạo bật hoặc tắt ưu đãi")
    @PatchMapping("/promotions/{promoId}/status")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PromotionResponse>> updatePromotionStatus(
            @PathVariable String promoId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody PromotionStatusRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        PromotionResponse response = promotionService.updatePromotionStatus(userDetails.getUserId(), promoId, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái ưu đãi thành công.", response));
    }

    @Operation(summary = "Chủ quán/người tạo xóa ưu đãi")
    @DeleteMapping("/promotions/{promoId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> deletePromotion(
            @PathVariable String promoId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        promotionService.deletePromotion(userDetails.getUserId(), promoId);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa ưu đãi.", Map.of("promoId", promoId)));
    }

    @Operation(summary = "Lưu hoặc bỏ lưu ưu đãi vào mục Đã lưu (toggle)")
    @PostMapping({"/promotions/{promoId}/save", "/promotions/{promoId}/claim"})
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleSavePromotion(
            @PathVariable String promoId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        Map<String, Object> result = promotionService.toggleSavePromotion(userDetails.getUserId(), promoId);
        boolean saved = Boolean.TRUE.equals(result.get("isSaved"));
        return ResponseEntity.ok(ApiResponse.success(
                saved ? "Đã lưu ưu đãi." : "Đã bỏ lưu ưu đãi.",
                result
        ));
    }

    @Operation(summary = "Cộng đồng xác nhận ưu đãi: STILL_VALID (Còn áp dụng) hoặc EXPIRED (Đã hết ưu đãi)")
    @PostMapping("/promotions/{promoId}/vote")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> votePromotion(
            @PathVariable String promoId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody PromotionVoteRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        Map<String, Object> result = promotionService.votePromotion(userDetails.getUserId(), promoId, request.getVoteType());
        return ResponseEntity.ok(ApiResponse.success("Đã ghi nhận xác nhận của bạn.", result));
    }

    @Operation(summary = "Lấy danh sách ưu đãi đã lưu của sinh viên")
    @GetMapping("/promotions/my")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<PromotionResponse>>> getMySavedPromotions(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy danh sách ưu đãi đã lưu thành công.",
                promotionService.getMySavedPromotions(userDetails.getUserId())
        ));
    }

    @Operation(summary = "Kiểm tra mã code tùy chọn có trùng không")
    @GetMapping("/promotions/check-code")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkPromoCode(
            @RequestParam String placeId,
            @RequestParam String promoCode
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Kiểm tra mã ưu đãi thành công.",
                promotionService.checkPromoCodeAvailable(placeId, promoCode)
        ));
    }
}
