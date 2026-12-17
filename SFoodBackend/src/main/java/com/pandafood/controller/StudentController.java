package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.entity.PointTitle;
import com.pandafood.entity.StudentProfile;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.StudentProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@Tag(name = "Student Profile (Hồ sơ sinh viên & Điểm thưởng)", description = "APIs quản lý hồ sơ sinh viên, tích điểm đổi quà và bảng xếp hạng học đường")
public class StudentController {

    private final StudentProfileService studentProfileService;

    @GetMapping("/{userId}")
    @Operation(summary = "Lấy thông tin hồ sơ sinh viên (điểm thưởng, review)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStudentProfile(@PathVariable String userId) {
        StudentProfile p = studentProfileService.getOrCreateProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(toMap(p)));
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Cập nhật hồ sơ sinh viên (trường đại học, khoa, thông tin)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateProfile(
            @PathVariable String userId,
            @RequestBody Map<String, Object> request
    ) {
        StudentProfile p = studentProfileService.updateProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thành công", toMap(p)));
    }

    @PostMapping("/{userId}/points")
    @Operation(summary = "Cộng hoặc trừ điểm thưởng cho sinh viên")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updatePoints(
            @PathVariable String userId,
            @RequestParam int points,
            @RequestParam(required = false, defaultValue = "MANUAL") String actionType,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String refId
    ) {
        StudentProfile p = studentProfileService.awardPoints(
                userId,
                points,
                actionType,
                description != null ? description : "Điều chỉnh điểm thưởng",
                refId
        );
        return ResponseEntity.ok(ApiResponse.success("Cập nhật điểm thành công", toMap(p)));
    }

    @GetMapping("/{userId}/point-transactions")
    @Operation(summary = "Lấy lịch sử biến động điểm thưởng của sinh viên")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getPointTransactions(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy lịch sử điểm thưởng thành công",
                studentProfileService.getPointTransactions(userId, page, size)
        ));
    }

    @GetMapping("/leaderboard")
    @Operation(summary = "Bảng xếp hạng sinh viên theo điểm thưởng")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getLeaderboard(
            @RequestParam(defaultValue = "10") int limit
    ) {
        List<StudentProfile> list = studentProfileService.getLeaderboard(limit);
        List<Map<String, Object>> res = list.stream().map(this::toMap).toList();
        return ResponseEntity.ok(ApiResponse.success(res));
    }

    @GetMapping("/titles")
    @Operation(summary = "Lấy danh sách toàn bộ danh hiệu điểm đang hoạt động")
    public ResponseEntity<ApiResponse<List<PointTitle>>> getPointTitles() {
        return ResponseEntity.ok(ApiResponse.success(studentProfileService.getActivePointTitles()));
    }

    @GetMapping("/{userId}/points-summary")
    @Operation(summary = "Lấy tổng quan điểm thưởng, danh hiệu đang đeo, tiến độ thăng hạng và lịch sử điểm")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPointsSummary(@PathVariable String userId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy thông tin điểm & danh hiệu thành công",
                studentProfileService.getPointsSummary(userId)
        ));
    }

    @PutMapping("/{userId}/equip-title")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Chọn đeo danh hiệu điểm đã mở khóa")
    public ResponseEntity<ApiResponse<Map<String, Object>>> equipTitle(
            @PathVariable String userId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody Map<String, String> body
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        boolean isAdmin = userDetails.getAuthorities() != null && userDetails.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isAdmin && !userDetails.getUserId().equals(userId)) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
        String titleId = body != null ? body.get("titleId") : null;
        return ResponseEntity.ok(ApiResponse.success(
                "Đã đổi danh hiệu hiển thị thành công!",
                studentProfileService.equipTitle(userId, titleId)
        ));
    }

    private Map<String, Object> toMap(StudentProfile p) {
        Map<String, Object> map = new HashMap<>();
        if (p == null) return map;
        map.put("userId", p.getUserId());
        map.put("rewardPoints", p.getRewardPoints() != null ? p.getRewardPoints() : 0);
        map.put("totalReviews", p.getTotalReviews() != null ? p.getTotalReviews() : 0);
        map.put("reviewerBadge", p.getReviewerBadge());
        map.put("currentTitleId", p.getCurrentTitleId());
        map.put("equippedTitleId", p.getEquippedTitleId());
        if (p.getUser() != null) {
            map.put("fullName", p.getUser().getFullName());
            map.put("avatarUrl", p.getUser().getAvatarUrl());
            map.put("universityId", p.getUser().getUniversity() != null ? p.getUser().getUniversity().getId() : null);
            map.put("email", p.getUser().getEmail());
        }
        return map;
    }
}
