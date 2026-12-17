package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.PageResponse;
import com.pandafood.common.Role;
import com.pandafood.common.UserStatus;
import com.pandafood.dto.admin.*;
import com.pandafood.dto.owner.PlaceClaimResponse;
import com.pandafood.dto.report.ReportResponse;
import com.pandafood.dto.report.ResolveReportRequest;
import com.pandafood.service.AdminService;
import com.pandafood.service.PlaceCategoryBackfillService;
import com.pandafood.service.ReportService;
import com.pandafood.repository.AdminProfileRepository;
import com.pandafood.repository.UserRepository;
import com.pandafood.entity.AdminProfile;
import com.pandafood.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Management (Bảng điều khiển & Phê duyệt)", description = "Trung tâm kiểm duyệt Claim chủ quán, Báo cáo vi phạm và Quản trị người dùng")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final ReportService reportService;
    private final AdminProfileRepository adminProfileRepository;
    private final UserRepository userRepository;
    private final PlaceCategoryBackfillService placeCategoryBackfillService;

    // ==========================================
    // 1. DASHBOARD ANALYTICS (UC-48)
    // ==========================================
    @GetMapping("/dashboard/overview")
    @Operation(summary = "API 1: Lấy dữ liệu thống kê tổng quan toàn hệ thống (User, Owner, Place, Growth)")
    public ResponseEntity<ApiResponse<AdminOverviewStatsResponse>> getOverviewStats() {
        AdminOverviewStatsResponse response = adminService.getOverviewStats();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/dashboard/content-stats")
    @Operation(summary = "API 2: Lấy số liệu thống kê nội dung (Reviews, Posts, Comments, Active users)")
    public ResponseEntity<ApiResponse<AdminContentStatsResponse>> getContentStats() {
        AdminContentStatsResponse response = adminService.getContentStats();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/dashboard/recent-activities")
    @Operation(summary = "API 3: Lấy danh sách nhật ký hoạt động quản trị gần nhất")
    public ResponseEntity<ApiResponse<List<AdminRecentActivityResponse>>> getRecentActivities(
            @RequestParam(defaultValue = "5") int limit
    ) {
        List<AdminRecentActivityResponse> response = adminService.getRecentActivities(limit);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/dashboard/chart-data")
    @Operation(summary = "API 4: Lấy dữ liệu chuỗi thời gian vẽ biểu đồ tương tác 7 ngày gần nhất")
    public ResponseEntity<ApiResponse<List<Float>>> getChartData(
            @RequestParam(defaultValue = "7") int days
    ) {
        List<Float> response = adminService.getChartData(days);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // ==========================================
    // 2. CLAIMS MANAGEMENT (UC-49, UC-50)
    // ==========================================
    @GetMapping("/claims")
    @Operation(summary = "API 5: Lấy danh sách hồ sơ nhận quyền quán ăn chờ duyệt (hỗ trợ phân trang, lọc status)")
    public ResponseEntity<ApiResponse<PageResponse<PlaceClaimResponse>>> getClaims(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        PageResponse<PlaceClaimResponse> response = adminService.getClaims(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/claims/{claimId}")
    @Operation(summary = "API 6: Xem chi tiết một hồ sơ claim kèm hình ảnh chứng từ pháp lý")
    public ResponseEntity<ApiResponse<PlaceClaimResponse>> getClaimDetail(
            @PathVariable Integer claimId
    ) {
        PlaceClaimResponse response = adminService.getClaimDetail(claimId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/claims/{claimId}/approve")
    @Operation(summary = "API 7: Phê duyệt hồ sơ claim, tự động nâng role OWNER và gán quán ăn")
    public ResponseEntity<ApiResponse<PlaceClaimResponse>> approveClaim(
            @PathVariable Integer claimId,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        PlaceClaimResponse response = adminService.approveClaim(claimId, adminId);
        return ResponseEntity.ok(ApiResponse.success("Đã phê duyệt hồ sơ và nâng cấp quyền Chủ quán thành công", response));
    }

    @PutMapping("/claims/{claimId}/reject")
    @Operation(summary = "API 8: Từ chối đơn claim kèm lý do giải thích cụ thể cho người nộp")
    public ResponseEntity<ApiResponse<PlaceClaimResponse>> rejectClaim(
            @PathVariable Integer claimId,
            @RequestBody(required = false) AdminClaimApprovalRequest request,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        String reason = (request != null && request.getReason() != null) ? request.getReason() : "Chứng từ không hợp lệ hoặc thiếu thông tin.";
        PlaceClaimResponse response = adminService.rejectClaim(claimId, reason, adminId);
        return ResponseEntity.ok(ApiResponse.success("Đã từ chối đơn nhận quyền quán ăn", response));
    }

    // ==========================================
    // 3. REPORTS MODERATION (UC-51)
    // ==========================================
    @GetMapping("/reports")
    @Operation(summary = "API 10: Lấy danh sách các báo cáo vi phạm (phân trang, lọc theo status, targetType)")
    public ResponseEntity<ApiResponse<PageResponse<ReportResponse>>> getReports(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String targetType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        PageResponse<ReportResponse> response = reportService.getReports(status, targetType, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/reports/{reportId}")
    @Operation(summary = "API 11: Xem chi tiết một báo cáo vi phạm kèm hình ảnh bằng chứng")
    public ResponseEntity<ApiResponse<ReportResponse>> getReportDetail(
            @PathVariable Long reportId
    ) {
        ReportResponse response = reportService.getReportDetail(reportId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/reports/{reportId}/resolve")
    @Operation(summary = "API 12: Xử lý giải quyết báo cáo vi phạm (RESOLVED / REJECTED)")
    public ResponseEntity<ApiResponse<ReportResponse>> resolveReport(
            @PathVariable Long reportId,
            @Valid @RequestBody ResolveReportRequest request,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        ReportResponse response = reportService.resolveReport(reportId, request, adminId);
        return ResponseEntity.ok(ApiResponse.success("Đã xử lý giải quyết báo cáo vi phạm thành công", response));
    }

    // ==========================================
    // 4. USER MANAGEMENT (UC-52, UC-53)
    // ==========================================
    @GetMapping("/users")
    @Operation(summary = "API 13: Tra cứu danh sách tài khoản người dùng (phân trang, tìm kiếm, lọc role, status)")
    public ResponseEntity<ApiResponse<PageResponse<AdminUserResponse>>> getUsers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        PageResponse<AdminUserResponse> response = adminService.getUsers(search, role, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/users/{userId}/status")
    @Operation(summary = "API 14: Khóa tài khoản vi phạm (BANNED) hoặc mở khóa kích hoạt lại (ACTIVE)")
    public ResponseEntity<ApiResponse<AdminUserResponse>> updateUserStatus(
            @PathVariable String userId,
            @Valid @RequestBody AdminUserStatusUpdateRequest request,
            @AuthenticationPrincipal(expression = "userId") String adminId
    ) {
        AdminUserResponse response = adminService.updateUserStatus(userId, request, adminId);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái tài khoản người dùng thành công", response));
    }

    // ==========================================
    // 5. ADMIN PROFILE MANAGEMENT
    // ==========================================
    @GetMapping("/profiles/{userId}")
    @Operation(summary = "Xem hồ sơ quản trị viên")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getAdminProfile(@PathVariable String userId) {
        AdminProfile profile = adminProfileRepository.findById(userId)
                .orElseGet(() -> {
                    User u = userRepository.findById(userId).orElse(null);
                    AdminProfile p = AdminProfile.builder()
                            .userId(userId)
                            .user(u)
                            .staffId("NV_" + (userId.length() > 6 ? userId.substring(0, 6) : userId))
                            .adminLevel(1)
                            .build();
                    return adminProfileRepository.save(p);
                });

        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("userId", profile.getUserId());
        map.put("staffId", profile.getStaffId());
        map.put("adminLevel", profile.getAdminLevel());
        map.put("permissions", profile.getPermissions());
        if (profile.getUser() != null) {
            map.put("fullName", profile.getUser().getFullName());
            map.put("email", profile.getUser().getEmail());
        }
        return ResponseEntity.ok(ApiResponse.success(map));
    }

    @PutMapping("/profiles/{userId}")
    @Operation(summary = "Cập nhật hồ sơ quản trị viên (level, staffId, permissions)")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> updateAdminProfile(
            @PathVariable String userId,
            @RequestBody java.util.Map<String, Object> request
    ) {
        AdminProfile profile = adminProfileRepository.findById(userId)
                .orElseGet(() -> AdminProfile.builder().userId(userId).staffId("NV_" + userId).build());

        if (request.containsKey("staffId")) {
            profile.setStaffId(String.valueOf(request.get("staffId")));
        }
        if (request.containsKey("adminLevel")) {
            try {
                profile.setAdminLevel(((Number) request.get("adminLevel")).intValue());
            } catch (Exception ignored) {}
        }
        if (request.containsKey("permissions")) {
            profile.setPermissions(String.valueOf(request.get("permissions")));
        }
        adminProfileRepository.save(profile);

        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("userId", profile.getUserId());
        map.put("staffId", profile.getStaffId());
        map.put("adminLevel", profile.getAdminLevel());
        map.put("permissions", profile.getPermissions());
        return ResponseEntity.ok(ApiResponse.success("Cập nhật quản trị viên thành công", map));
    }
}
