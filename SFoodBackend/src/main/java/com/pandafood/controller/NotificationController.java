package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.PageResponse;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.dto.notification.NotificationCreateRequest;
import com.pandafood.dto.notification.NotificationResponse;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.NotificationService;
import com.pandafood.service.UserDeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications (Hộp thư & Thông báo đẩy FCM)", description = "APIs quản lý hộp thư và thông báo cá nhân")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserDeviceService userDeviceService;

    @Operation(summary = "Lấy danh sách thông báo của người dùng hiện tại")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> getMyNotifications(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        PageResponse<NotificationResponse> response = notificationService.getUserNotifications(
                userDetails.getUserId(), page, size
        );
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách thông báo thành công.", response));
    }

    @Operation(summary = "Lấy số lượng thông báo chưa đọc")
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        long count = notificationService.getUnreadCount(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Lấy số lượng chưa đọc thành công.", Map.of("unreadCount", count)));
    }

    @Operation(summary = "Đánh dấu 1 thông báo là đã đọc")
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(
            @PathVariable String notificationId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        NotificationResponse response = notificationService.markAsRead(notificationId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Đánh dấu thông báo đã đọc thành công.", response));
    }

    @Operation(summary = "Đánh dấu tất cả thông báo là đã đọc")
    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        notificationService.markAllAsRead(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Đánh dấu tất cả thông báo đã đọc thành công.", null));
    }

    @Operation(summary = "Xóa thông báo")
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(
            @PathVariable String notificationId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        notificationService.deleteNotification(notificationId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Xóa thông báo thành công.", null));
    }

    @Operation(summary = "Tạo thông báo mới (hệ thống/nội bộ)")
    @PostMapping
    public ResponseEntity<ApiResponse<NotificationResponse>> createNotification(
            @Valid @RequestBody NotificationCreateRequest request
    ) {
        NotificationResponse response = notificationService.createNotification(request);
        return ResponseEntity.ok(ApiResponse.success("Tạo thông báo thành công.", response));
    }

    @Operation(summary = "Đăng ký hoặc cập nhật FCM token thiết bị")
    @PostMapping("/devices")
    public ResponseEntity<ApiResponse<Map<String, Object>>> registerDevice(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        return ResponseEntity.ok(ApiResponse.success(
                "Đăng ký thiết bị thành công.",
                userDeviceService.registerOrDeactivateToken(
                        userDetails.getUserId(),
                        body.get("fcmToken"),
                        body.get("platform"),
                        body.get("deviceName")
                )
        ));
    }

    @Operation(summary = "Hủy kích hoạt FCM token thiết bị khi đăng xuất")
    @DeleteMapping("/devices")
    public ResponseEntity<ApiResponse<Void>> deactivateDevice(
            @RequestParam(required = false) String fcmToken,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        userDeviceService.deactivateToken(userDetails.getUserId(), fcmToken);
        return ResponseEntity.ok(ApiResponse.success("Đã hủy kích hoạt thiết bị.", null));
    }
}
