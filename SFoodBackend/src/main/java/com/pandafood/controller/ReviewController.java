package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.review.*;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Reviews & Ratings (Đánh giá & Chấm điểm quán ăn)")
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "API 1: Lấy danh sách bài đánh giá của quán ăn")
    @GetMapping("/restaurants/{placeId}/reviews")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> getPlaceReviews(
            @PathVariable String placeId,
            @RequestParam(required = false) BigDecimal rating,
            @RequestParam(required = false, defaultValue = "newest") String sortBy,
            @RequestParam(required = false) Boolean verifiedOnly,
            @RequestParam(required = false) String universityId,
            @RequestParam(required = false) Boolean withMedia,
            @RequestParam(required = false) Boolean withPrice,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        PageResponse<ReviewResponse> response = reviewService.getPlaceReviews(
                placeId, rating, sortBy, verifiedOnly, universityId, withMedia, withPrice, page, size, currentUserId
        );
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đánh giá thành công.", response));
    }

    @Operation(summary = "Thống kê điểm chi tiết (Hương vị, Giá cả, Không gian, Phục vụ) & chi phí TB của quán")
    @GetMapping("/restaurants/{placeId}/reviews/summary")
    public ResponseEntity<ApiResponse<PlaceReviewSummaryResponse>> getPlaceReviewSummary(
            @PathVariable String placeId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy thống kê đánh giá quán ăn thành công.",
                reviewService.getPlaceReviewSummary(placeId)
        ));
    }

    @Operation(summary = "Lấy các bài đánh giá mới nhất trên toàn hệ thống")
    @GetMapping("/reviews/recent")
    public ResponseEntity<ApiResponse<java.util.List<ReviewResponse>>> getRecentReviews(
            @RequestParam(defaultValue = "10") int limit,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        java.util.List<ReviewResponse> response = reviewService.getRecentReviews(limit, currentUserId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "API 2: Xem chi tiết một bài đánh giá")
    @GetMapping("/reviews/{reviewId}")
    public ResponseEntity<ApiResponse<ReviewResponse>> getReviewDetail(
            @PathVariable String reviewId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        ReviewResponse response = reviewService.getReviewDetail(reviewId, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết đánh giá thành công.", response));
    }

    @Operation(summary = "API 3: Sinh viên viết đánh giá mới cho quán ăn (UC-20)")
    @PostMapping("/restaurants/{placeId}/reviews")
    public ResponseEntity<ApiResponse<ReviewCreateResponse>> createReview(
            @PathVariable String placeId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ReviewCreateRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        ReviewCreateResponse response = reviewService.createReview(userDetails.getUserId(), placeId, request);
        int pts = response.getRewardPointsAdded() != null ? response.getRewardPointsAdded() : 10;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đăng bài đánh giá thành công. Bạn nhận được +" + pts + " điểm thưởng!", response));
    }

    @Operation(summary = "API 4: Sinh viên chỉnh sửa bài đánh giá đã viết (UC-21)")
    @PutMapping("/reviews/{reviewId}")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable String reviewId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ReviewUpdateRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        ReviewResponse response = reviewService.updateReview(userDetails.getUserId(), reviewId, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật bài đánh giá thành công.", response));
    }

    @Operation(summary = "API 5: Xóa bài đánh giá (Soft Delete)")
    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteReview(
            @PathVariable String reviewId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));

        reviewService.deleteReview(userDetails.getUserId(), reviewId, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("Xóa bài đánh giá thành công.", Map.of("reviewId", reviewId)));
    }

    @Operation(summary = "API 6: Thích hoặc bỏ thích bài đánh giá (Toggle Like) (UC-22)")
    @PostMapping("/reviews/{reviewId}/like")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleLikeReview(
            @PathVariable String reviewId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        Map<String, Object> response = reviewService.toggleLikeReview(userDetails.getUserId(), reviewId);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật lượt thích thành công.", response));
    }

    @Operation(summary = "Bình chọn bài đánh giá hữu ích (Toggle Helpful)")
    @PostMapping("/reviews/{reviewId}/helpful")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleHelpfulReview(
            @PathVariable String reviewId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        Map<String, Object> response = reviewService.toggleHelpfulReview(userDetails.getUserId(), reviewId);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật lượt bình chọn hữu ích thành công.", response));
    }

    @Operation(summary = "Lưu hoặc bỏ lưu bài đánh giá (Toggle Save)")
    @PostMapping("/reviews/{reviewId}/save")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleSaveReview(
            @PathVariable String reviewId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        Map<String, Object> response = reviewService.toggleSaveReview(userDetails.getUserId(), reviewId);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật lượt lưu thành công.", response));
    }

    @Operation(summary = "Chia sẻ bài đánh giá (Share Review)")
    @PostMapping("/reviews/{reviewId}/share")
    public ResponseEntity<ApiResponse<Map<String, Object>>> shareReview(
            @PathVariable String reviewId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String userId = userDetails != null ? userDetails.getUserId() : null;
        Map<String, Object> response = reviewService.shareReview(userId, reviewId);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật lượt chia sẻ thành công.", response));
    }

    @Operation(summary = "API 7: Chủ quán gửi phản hồi chính thức cho bài đánh giá")
    @PostMapping("/reviews/{reviewId}/reply")
    public ResponseEntity<ApiResponse<ReviewResponse>> replyReview(
            @PathVariable String reviewId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ReviewReplyRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        ReviewResponse response = reviewService.replyReview(userDetails.getUserId(), reviewId, request);
        return ResponseEntity.ok(ApiResponse.success("Gửi phản hồi bài đánh giá thành công.", response));
    }

    @Operation(summary = "API 8: Lấy danh sách bình luận trên bài đánh giá (UC-23)")
    @GetMapping("/reviews/{reviewId}/comments")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getReviewComments(
            @PathVariable String reviewId
    ) {
        List<CommentResponse> response = reviewService.getReviewComments(reviewId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bình luận thành công.", response));
    }

    @Operation(summary = "API 9: Đăng bình luận mới trên bài đánh giá")
    @PostMapping("/reviews/{reviewId}/comments")
    public ResponseEntity<ApiResponse<CommentResponse>> createComment(
            @PathVariable String reviewId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CommentCreateRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        CommentResponse response = reviewService.createComment(userDetails.getUserId(), reviewId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đăng bình luận thành công.", response));
    }

    @Operation(summary = "API 10: Xóa bình luận trên bài đánh giá")
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteComment(
            @PathVariable String commentId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));

        reviewService.deleteComment(userDetails.getUserId(), commentId, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("Xóa bình luận thành công.", Map.of("commentId", commentId)));
    }
}
