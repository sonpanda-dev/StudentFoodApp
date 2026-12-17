package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.PageResponse;
import com.pandafood.service.AdminCommunityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/community")
@RequiredArgsConstructor
@Tag(name = "Admin Community Management (Quản trị cộng đồng)", description = "Kiểm duyệt bài viết, bình luận, hội nhóm ẩm thực, tin tìm bạn ăn và báo cáo cộng đồng")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCommunityController {

    private final AdminCommunityService adminCommunityService;

    @GetMapping("/overview")
    @Operation(summary = "Thống kê tổng quan quản trị cộng đồng")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getOverview() {
        return ResponseEntity.ok(ApiResponse.success(adminCommunityService.getOverview()));
    }

    // ==========================================
    // POSTS
    // ==========================================
    @GetMapping("/posts")
    @Operation(summary = "Danh sách bài viết cộng đồng cho Admin kiểm duyệt (bao gồm cả bài đã ẩn và bài trường ĐH)")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getPosts(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(defaultValue = "ALL") String mediaType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                adminCommunityService.getPosts(search, status, mediaType, page, size)
        ));
    }

    @PutMapping("/posts/{postId}/status")
    @Operation(summary = "Ẩn hoặc khôi phục bài viết cộng đồng")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updatePostStatus(
            @PathVariable String postId,
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        String reason = body.get("reason") != null ? String.valueOf(body.get("reason")) : null;
        Map<String, Object> updated = adminCommunityService.updatePostStatus(postId, active, reason, adminId);
        String msg = active ? "Đã khôi phục bài viết thành công" : "Đã ẩn bài viết thành công";
        return ResponseEntity.ok(ApiResponse.success(msg, updated));
    }

    @DeleteMapping("/posts/{postId}")
    @Operation(summary = "Xóa vĩnh viễn bài viết cộng đồng")
    public ResponseEntity<ApiResponse<Void>> deletePost(
            @PathVariable String postId,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        adminCommunityService.deletePostPermanently(postId, adminId);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa vĩnh viễn bài viết", null));
    }

    // ==========================================
    // COMMENTS
    // ==========================================
    @GetMapping("/comments")
    @Operation(summary = "Danh sách bình luận toàn hệ thống cho Admin kiểm duyệt")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getComments(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(defaultValue = "ALL") String targetType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                adminCommunityService.getComments(search, status, targetType, page, size)
        ));
    }

    @PutMapping("/comments/{commentId}/status")
    @Operation(summary = "Ẩn hoặc khôi phục bình luận")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateCommentStatus(
            @PathVariable String commentId,
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        boolean deleted = Boolean.TRUE.equals(body.get("deleted"));
        String reason = body.get("reason") != null ? String.valueOf(body.get("reason")) : null;
        Map<String, Object> updated = adminCommunityService.updateCommentStatus(commentId, deleted, reason, adminId);
        String msg = deleted ? "Đã ẩn bình luận thành công" : "Đã khôi phục bình luận thành công";
        return ResponseEntity.ok(ApiResponse.success(msg, updated));
    }

    // ==========================================
    // FOODIE SQUADS
    // ==========================================
    @GetMapping("/squads")
    @Operation(summary = "Danh sách hội nhóm ẩm thực cho Admin quản trị")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getSquads(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                adminCommunityService.getSquads(search, status, page, size)
        ));
    }

    @PutMapping("/squads/{squadId}/status")
    @Operation(summary = "Tạm khóa hoặc kích hoạt lại hội nhóm ẩm thực")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateSquadStatus(
            @PathVariable String squadId,
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        String reason = body.get("reason") != null ? String.valueOf(body.get("reason")) : null;
        Map<String, Object> updated = adminCommunityService.updateSquadStatus(squadId, active, reason, adminId);
        String msg = active ? "Đã kích hoạt lại hội nhóm" : "Đã tạm khóa hội nhóm";
        return ResponseEntity.ok(ApiResponse.success(msg, updated));
    }

    // ==========================================
    // FOOD BUDDY REQUESTS
    // ==========================================
    @GetMapping("/food-buddies")
    @Operation(summary = "Danh sách tin tìm bạn ăn chung cho Admin quản trị")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getFoodBuddies(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                adminCommunityService.getFoodBuddies(search, status, page, size)
        ));
    }

    @PutMapping("/food-buddies/{requestId}/status")
    @Operation(summary = "Cập nhật trạng thái tin tìm bạn đi ăn (FINDING / MATCHED / EXPIRED)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateFoodBuddyStatus(
            @PathVariable String requestId,
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        String status = body.get("status") != null ? String.valueOf(body.get("status")) : "EXPIRED";
        String reason = body.get("reason") != null ? String.valueOf(body.get("reason")) : null;
        Map<String, Object> updated = adminCommunityService.updateFoodBuddyStatus(requestId, status, reason, adminId);
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật trạng thái tin tìm bạn ăn", updated));
    }

    @DeleteMapping("/food-buddies/{requestId}")
    @Operation(summary = "Xóa tin tìm bạn ăn vi phạm hoặc spam")
    public ResponseEntity<ApiResponse<Void>> deleteFoodBuddy(
            @PathVariable String requestId,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        adminCommunityService.deleteFoodBuddy(requestId, adminId);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa tin tìm bạn ăn", null));
    }

    // ==========================================
    // COMMUNITY REPORTS
    // ==========================================
    @GetMapping("/reports")
    @Operation(summary = "Danh sách báo cáo vi phạm thuộc cộng đồng (Bài viết, Bình luận, Đánh giá)")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getCommunityReports(
            @RequestParam(defaultValue = "PENDING") String status,
            @RequestParam(defaultValue = "ALL") String targetType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                adminCommunityService.getCommunityReports(status, targetType, page, size)
        ));
    }
}
