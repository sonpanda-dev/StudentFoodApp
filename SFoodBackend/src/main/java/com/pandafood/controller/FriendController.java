package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.FriendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/friends")
@RequiredArgsConstructor
@Tag(name = "Friends (Kết bạn hai chiều)")
public class FriendController {

    private final FriendService friendService;

    @GetMapping
    @Operation(summary = "Lấy danh sách bạn bè hiện tại")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getFriends(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        return ResponseEntity.ok(ApiResponse.success(friendService.getFriends(userDetails.getUserId())));
    }

    @GetMapping("/requests")
    @Operation(summary = "Lấy danh sách lời mời kết bạn đang chờ xác nhận")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getPendingRequests(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        return ResponseEntity.ok(ApiResponse.success(friendService.getPendingRequests(userDetails.getUserId())));
    }

    @GetMapping("/status/{otherUserId}")
    @Operation(summary = "Kiểm tra trạng thái quan hệ bạn bè với một người dùng")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatus(
            @PathVariable String otherUserId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            return ResponseEntity.ok(ApiResponse.success(Map.of("status", "NONE", "friendStatus", "NONE")));
        }
        return ResponseEntity.ok(ApiResponse.success(friendService.getStatus(userDetails.getUserId(), otherUserId)));
    }

    @PostMapping("/request/{targetUserId}")
    @Operation(summary = "Gửi lời mời kết bạn")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sendRequest(
            @PathVariable String targetUserId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        return ResponseEntity.ok(ApiResponse.success("Đã gửi lời mời kết bạn.", friendService.sendRequest(userDetails.getUserId(), targetUserId)));
    }

    @PostMapping("/accept/{requesterId}")
    @Operation(summary = "Chấp nhận lời mời kết bạn")
    public ResponseEntity<ApiResponse<Map<String, Object>>> acceptRequest(
            @PathVariable String requesterId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        return ResponseEntity.ok(ApiResponse.success("Đã trở thành bạn bè.", friendService.acceptRequest(userDetails.getUserId(), requesterId)));
    }

    @DeleteMapping("/{otherUserId}")
    @Operation(summary = "Hủy kết bạn hoặc hủy lời mời")
    public ResponseEntity<ApiResponse<Void>> removeRelation(
            @PathVariable String otherUserId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) throw new AppException(ErrorCode.TOKEN_INVALID);
        friendService.removeRelation(userDetails.getUserId(), otherUserId);
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật quan hệ bạn bè.", null));
    }
}
