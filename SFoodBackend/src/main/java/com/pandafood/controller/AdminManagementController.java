package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.PageResponse;
import com.pandafood.service.AdminManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Layer 1 Management", description = "Duyệt ưu đãi, đóng góp món, quản lý trường ĐH, nhãn, quán ăn/menu, đánh giá và vận hành hệ thống")
@PreAuthorize("hasRole('ADMIN')")
public class AdminManagementController {

    private final AdminManagementService adminManagementService;

    // =========================================================================
    // 1. PROMOTIONS APPROVAL (CHỈ DUYỆT / TỪ CHỐI / ẨN / XÓA — OWNER TẠO)
    // =========================================================================
    @GetMapping("/promotions")
    @Operation(summary = "Danh sách ưu đãi chờ duyệt / đã duyệt / từ chối")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getPromotions(
            @RequestParam(defaultValue = "PENDING") String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "40") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminManagementService.getPromotions(status, search, page, size)));
    }

    @PutMapping("/promotions/{promoId}/approve")
    @Operation(summary = "Phê duyệt ưu đãi do Chủ quán tạo")
    public ResponseEntity<ApiResponse<Map<String, Object>>> approvePromotion(
            @PathVariable String promoId,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        return ResponseEntity.ok(ApiResponse.success("Đã phê duyệt ưu đãi.", adminManagementService.approvePromotion(promoId, adminId)));
    }

    @PutMapping("/promotions/{promoId}/reject")
    @Operation(summary = "Từ chối ưu đãi kèm lý do")
    public ResponseEntity<ApiResponse<Map<String, Object>>> rejectPromotion(
            @PathVariable String promoId,
            @RequestBody(required = false) Map<String, Object> body,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        String reason = body != null && body.get("reason") != null ? String.valueOf(body.get("reason")) : null;
        return ResponseEntity.ok(ApiResponse.success("Đã từ chối ưu đãi.", adminManagementService.rejectPromotion(promoId, reason, adminId)));
    }

    @PutMapping("/promotions/{promoId}/status")
    @Operation(summary = "Tạm ẩn hoặc bật lại ưu đãi")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updatePromotionStatus(
            @PathVariable String promoId,
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        return ResponseEntity.ok(ApiResponse.success(
                active ? "Đã bật ưu đãi." : "Đã tạm ẩn ưu đãi.",
                adminManagementService.updatePromotionActive(promoId, active, adminId)
        ));
    }

    @DeleteMapping("/promotions/{promoId}")
    @Operation(summary = "Xóa ưu đãi vi phạm")
    public ResponseEntity<ApiResponse<Void>> deletePromotion(@PathVariable String promoId) {
        adminManagementService.deletePromotion(promoId);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa ưu đãi.", null));
    }

    // =========================================================================
    // 2. MENU ITEM CONTRIBUTIONS APPROVAL
    // =========================================================================
    @GetMapping("/menu-contributions")
    @Operation(summary = "Danh sách đóng góp món mới theo trạng thái")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getMenuContributions(
            @RequestParam(defaultValue = "PENDING") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "40") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminManagementService.getMenuContributions(status, page, size)));
    }

    @PutMapping("/menu-contributions/{contributionId}/review")
    @Operation(summary = "Duyệt hoặc từ chối đóng góp món mới")
    public ResponseEntity<ApiResponse<Map<String, Object>>> reviewMenuContribution(
            @PathVariable String contributionId,
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        String status = body.get("status") != null ? String.valueOf(body.get("status")) : "APPROVED";
        String reason = body.get("rejectionReason") != null ? String.valueOf(body.get("rejectionReason")) : null;
        return ResponseEntity.ok(ApiResponse.success(
                "APPROVED".equalsIgnoreCase(status) ? "Đã duyệt và thêm món vào thực đơn." : "Đã từ chối đóng góp món.",
                adminManagementService.reviewMenuContribution(contributionId, status, reason, adminId)
        ));
    }

    // =========================================================================
    // 3. UNIVERSITIES CRUD
    // =========================================================================
    @GetMapping("/universities")
    @Operation(summary = "Quản lý danh sách trường đại học")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getUniversities(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "ALL") String status
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminManagementService.getUniversities(search, status)));
    }

    @PostMapping("/universities")
    @Operation(summary = "Thêm trường đại học mới")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createUniversity(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(ApiResponse.success("Đã thêm trường đại học.", adminManagementService.saveUniversity(null, body)));
    }

    @PutMapping("/universities/{id}")
    @Operation(summary = "Cập nhật thông tin trường đại học")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateUniversity(
            @PathVariable String id,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật trường đại học.", adminManagementService.saveUniversity(id, body)));
    }

    @PatchMapping("/universities/{id}/status")
    @Operation(summary = "Bật/tắt hiển thị trường đại học")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateUniversityStatus(
            @PathVariable String id,
            @RequestBody Map<String, Object> body
    ) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật trạng thái trường.", adminManagementService.updateUniversityStatus(id, active)));
    }

    @DeleteMapping("/universities/{id}")
    @Operation(summary = "Xóa trường đại học")
    public ResponseEntity<ApiResponse<Void>> deleteUniversity(@PathVariable String id) {
        adminManagementService.deleteUniversity(id);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa trường đại học.", null));
    }

    @PutMapping("/universities/reorder")
    @Operation(summary = "Sắp xếp lại thứ tự trường đại học")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> reorderUniversities(
            @RequestBody Map<String, List<String>> body
    ) {
        List<String> orderedIds = body != null ? body.get("orderedIds") : null;
        return ResponseEntity.ok(ApiResponse.success("Đã lưu thứ tự trường đại học.", adminManagementService.reorderUniversities(orderedIds)));
    }

    // =========================================================================
    // 4. FOOD TAGS CRUD
    // =========================================================================
    @GetMapping("/tags")
    @Operation(summary = "Quản lý danh sách nhãn ẩm thực")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getTags(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "ALL") String groupType,
            @RequestParam(defaultValue = "ALL") String status
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminManagementService.getTags(search, groupType, status)));
    }

    @PutMapping("/tags/{tagId}")
    @Operation(summary = "Cập nhật nhãn ẩm thực")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateTag(
            @PathVariable String tagId,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật nhãn.", adminManagementService.saveTag(tagId, body)));
    }

    @PatchMapping("/tags/{tagId}/status")
    @Operation(summary = "Bật/tắt nhãn ẩm thực")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateTagStatus(
            @PathVariable String tagId,
            @RequestBody Map<String, Object> body
    ) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật trạng thái nhãn.", adminManagementService.updateTagStatus(tagId, active)));
    }

    @DeleteMapping("/tags/{tagId}")
    @Operation(summary = "Xóa nhãn ẩm thực")
    public ResponseEntity<ApiResponse<Void>> deleteTag(@PathVariable String tagId) {
        adminManagementService.deleteTag(tagId);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa nhãn.", null));
    }

    @PutMapping("/tags/reorder")
    @Operation(summary = "Sắp xếp lại thứ tự nhãn ẩm thực")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> reorderTags(
            @RequestBody Map<String, List<String>> body
    ) {
        List<String> orderedIds = body != null ? body.get("orderedIds") : null;
        return ResponseEntity.ok(ApiResponse.success("Đã lưu thứ tự nhãn.", adminManagementService.reorderTags(orderedIds)));
    }

    // =========================================================================
    // 5. PLACES, MENU & HIGHLIGHTS MANAGEMENT
    // =========================================================================
    @GetMapping("/places")
    @Operation(summary = "Quản lý toàn bộ danh sách quán ăn")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getPlaces(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "40") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminManagementService.getPlaces(search, status, page, size)));
    }

    @PutMapping("/places/{placeId}")
    @Operation(summary = "Cập nhật thông tin quán ăn")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updatePlace(
            @PathVariable String placeId,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật thông tin quán ăn.", adminManagementService.updatePlace(placeId, body)));
    }

    @PatchMapping("/places/{placeId}/status")
    @Operation(summary = "Ẩn hoặc hiển thị lại quán ăn")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updatePlaceStatus(
            @PathVariable String placeId,
            @RequestBody Map<String, Object> body
    ) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        return ResponseEntity.ok(ApiResponse.success(
                active ? "Đã hiển thị lại quán ăn." : "Đã ẩn quán ăn.",
                adminManagementService.updatePlaceStatus(placeId, active)
        ));
    }

    @GetMapping("/places/{placeId}/menu-highlights")
    @Operation(summary = "Xem thực đơn, điểm nổi bật, danh mục và nhãn của quán")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPlaceMenuAndHighlights(@PathVariable String placeId) {
        return ResponseEntity.ok(ApiResponse.success(adminManagementService.getPlaceMenuAndHighlights(placeId)));
    }

    @PatchMapping("/menu-items/{itemId}/availability")
    @Operation(summary = "Bật/tắt tình trạng còn món")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleMenuItem(
            @PathVariable String itemId,
            @RequestBody Map<String, Object> body
    ) {
        boolean available = Boolean.TRUE.equals(body.get("available"));
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật món ăn.", adminManagementService.toggleMenuItemAvailability(itemId, available)));
    }

    @DeleteMapping("/menu-items/{itemId}")
    @Operation(summary = "Xóa món ăn khỏi thực đơn")
    public ResponseEntity<ApiResponse<Void>> deleteMenuItem(@PathVariable String itemId) {
        adminManagementService.deleteMenuItem(itemId);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa món ăn.", null));
    }

    @DeleteMapping("/highlights/{highlightId}")
    @Operation(summary = "Xóa điểm nổi bật của quán")
    public ResponseEntity<ApiResponse<Void>> deleteHighlight(@PathVariable String highlightId) {
        adminManagementService.deletePlaceHighlight(highlightId);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa điểm nổi bật.", null));
    }

    // =========================================================================
    // 6. REVIEWS MODERATION
    // =========================================================================
    @GetMapping("/reviews")
    @Operation(summary = "Danh sách đánh giá toàn hệ thống cho Admin kiểm duyệt")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getReviews(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(defaultValue = "0") int rating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "40") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminManagementService.getReviews(search, status, rating, page, size)));
    }

    @PutMapping("/reviews/{reviewId}/status")
    @Operation(summary = "Ẩn hoặc khôi phục đánh giá")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateReviewStatus(
            @PathVariable String reviewId,
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        String reason = body.get("reason") != null ? String.valueOf(body.get("reason")) : null;
        return ResponseEntity.ok(ApiResponse.success(
                active ? "Đã khôi phục đánh giá." : "Đã ẩn đánh giá.",
                adminManagementService.updateReviewStatus(reviewId, active, reason, adminId)
        ));
    }

    @DeleteMapping("/reviews/{reviewId}")
    @Operation(summary = "Xóa vĩnh viễn đánh giá")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable String reviewId) {
        adminManagementService.deleteReview(reviewId);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa đánh giá.", null));
    }

    // =========================================================================
    // 7. SYSTEM HUB: NOTIFICATIONS, PROFILES, POINTS/LEADERBOARD, SESSIONS/DEVICES
    // =========================================================================
    @GetMapping("/notifications")
    @Operation(summary = "Lịch sử thông báo toàn hệ thống")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "40") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminManagementService.getNotifications(page, size)));
    }

    @PostMapping("/notifications/broadcast")
    @Operation(summary = "Gửi thông báo hệ thống (toàn bộ / theo vai trò / 1 user)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> broadcastNotification(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        return ResponseEntity.ok(ApiResponse.success("Đã gửi thông báo hệ thống.", adminManagementService.broadcastNotification(body, adminId)));
    }

    @DeleteMapping("/notifications/{notificationId}")
    @Operation(summary = "Xóa thông báo")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(@PathVariable String notificationId) {
        adminManagementService.deleteNotification(notificationId);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa thông báo.", null));
    }

    @GetMapping("/profiles")
    @Operation(summary = "Danh sách hồ sơ theo vai trò (STUDENT / OWNER / ADMIN)")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getProfiles(
            @RequestParam(defaultValue = "STUDENT") String role,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "40") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminManagementService.getProfiles(role, search, page, size)));
    }

    @PutMapping("/owners/{userId}/verify")
    @Operation(summary = "Bật/tắt xác minh chủ quán")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verifyOwner(
            @PathVariable String userId,
            @RequestBody Map<String, Object> body
    ) {
        boolean verified = Boolean.TRUE.equals(body.get("verified"));
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật xác minh chủ quán.", adminManagementService.setOwnerVerified(userId, verified)));
    }

    @PostMapping("/students/{userId}/points")
    @Operation(summary = "Cộng hoặc trừ điểm thưởng sinh viên kèm nhật ký")
    public ResponseEntity<ApiResponse<Map<String, Object>>> adjustPoints(
            @PathVariable String userId,
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        int delta = body.get("delta") instanceof Number n ? n.intValue() : 0;
        String reason = body.get("reason") != null ? String.valueOf(body.get("reason")) : null;
        return ResponseEntity.ok(ApiResponse.success("Đã điều chỉnh điểm thưởng.", adminManagementService.adjustStudentPoints(userId, delta, reason, adminId)));
    }

    @GetMapping("/point-transactions")
    @Operation(summary = "Nhật ký giao dịch điểm thưởng")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getPointTransactions(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "40") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminManagementService.getPointTransactions(search, page, size)));
    }

    @GetMapping("/leaderboards")
    @Operation(summary = "Xem snapshot bảng xếp hạng tuần")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getLeaderboards(
            @RequestParam(defaultValue = "PLACE") String boardType
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminManagementService.getLeaderboardSnapshots(boardType)));
    }

    @PostMapping("/leaderboards/snapshot")
    @Operation(summary = "Chốt snapshot bảng xếp hạng tuần mới")
    public ResponseEntity<ApiResponse<Map<String, Object>>> refreshLeaderboardSnapshot() {
        return ResponseEntity.ok(ApiResponse.success("Đã chốt bảng xếp hạng tuần.", adminManagementService.refreshLeaderboardSnapshot()));
    }

    @GetMapping("/sessions")
    @Operation(summary = "Danh sách phiên đăng nhập (Refresh Tokens)")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getSessions(
            @RequestParam(defaultValue = "true") boolean activeOnly,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "40") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminManagementService.getSessions(activeOnly, search, page, size)));
    }

    @PutMapping("/sessions/{tokenId}/revoke")
    @Operation(summary = "Thu hồi phiên đăng nhập (đăng xuất cưỡng bức)")
    public ResponseEntity<ApiResponse<Void>> revokeSession(@PathVariable String tokenId) {
        adminManagementService.revokeSession(tokenId);
        return ResponseEntity.ok(ApiResponse.success("Đã thu hồi phiên đăng nhập.", null));
    }

    @PutMapping("/users/{userId}/revoke-sessions")
    @Operation(summary = "Đăng xuất cưỡng bức toàn bộ phiên của 1 tài khoản")
    public ResponseEntity<ApiResponse<Map<String, Object>>> revokeAllUserSessions(@PathVariable String userId) {
        int revoked = adminManagementService.revokeAllUserSessions(userId);
        return ResponseEntity.ok(ApiResponse.success("Đã thu hồi tất cả phiên đăng nhập.", Map.of("revokedCount", revoked)));
    }

    @GetMapping("/devices")
    @Operation(summary = "Danh sách thiết bị nhận thông báo FCM")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getDevices(
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "40") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminManagementService.getDevices(activeOnly, page, size)));
    }

    @PutMapping("/devices/{deviceId}/status")
    @Operation(summary = "Bật/tắt thiết bị nhận push FCM")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateDeviceStatus(
            @PathVariable String deviceId,
            @RequestBody Map<String, Object> body
    ) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật trạng thái thiết bị.", adminManagementService.updateDeviceStatus(deviceId, active)));
    }
}
