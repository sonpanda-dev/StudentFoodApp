package com.pandafood.controller;

import com.pandafood.service.*;
import com.pandafood.common.ApiResponse;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.user.UpdateUserRequest;
import com.pandafood.dto.user.UserResponse;
import com.pandafood.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "APIs quản lý hồ sơ sinh viên, chủ quán và người dùng PandaFood")
public class UserController {

    private final UserService userService;
    private final UserDeviceService userDeviceService;

    @GetMapping("/me")
    @Operation(summary = "Lấy thông tin người dùng đang đăng nhập")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserById(userDetails.getUserId())));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Lấy thông tin người dùng theo User ID")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable String userId) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserById(userId)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lấy danh sách người dùng phân trang (Chỉ Admin)")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsers(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers(pageable)));
    }

    @PutMapping("/{userId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Cập nhật hồ sơ cá nhân")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable String userId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody UpdateUserRequest request
    ) {
        if (userDetails == null) {
            throw new com.pandafood.common.AppException(com.pandafood.common.ErrorCode.TOKEN_INVALID);
        }
        boolean isAdmin = userDetails.getAuthorities() != null && userDetails.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isAdmin && !userDetails.getUserId().equals(userId)) {
            throw new com.pandafood.common.AppException(com.pandafood.common.ErrorCode.FORBIDDEN);
        }
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thành công", userService.updateUser(userId, request)));
    }

    @PostMapping("/{userId}/fcm-token")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Đăng ký hoặc hủy FCM token thiết bị của người dùng")
    public ResponseEntity<ApiResponse<Map<String, Object>>> saveFcmToken(
            @PathVariable String userId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody Map<String, String> body
    ) {
        if (userDetails == null) {
            throw new com.pandafood.common.AppException(com.pandafood.common.ErrorCode.TOKEN_INVALID);
        }
        String effectiveUserId = userDetails.getUserId().equals(userId) ? userId : userDetails.getUserId();
        String token = body != null ? body.get("fcmToken") : null;
        String platform = body != null ? body.get("platform") : "ANDROID";
        String deviceName = body != null ? body.get("deviceName") : null;
        return ResponseEntity.ok(ApiResponse.success(
                "Cập nhật thiết bị FCM thành công",
                userDeviceService.registerOrDeactivateToken(effectiveUserId, token, platform, deviceName)
        ));
    }
}
