package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.entity.Follow;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.FollowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Follow Management (Theo dõi bạn bè và cộng đồng sinh viên)")
public class FollowController {

    private final FollowService followService;

    @PostMapping("/{userId}/follow")
    @Operation(summary = "Theo dõi một người dùng")
    public ResponseEntity<ApiResponse<Follow>> followUser(
            @PathVariable String userId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new com.pandafood.common.AppException(com.pandafood.common.ErrorCode.TOKEN_INVALID);
        }
        Follow follow = followService.follow(userDetails.getUserId(), userId);
        return ResponseEntity.ok(ApiResponse.success("Theo dõi thành công!", follow));
    }

    @DeleteMapping("/{userId}/follow")
    @Operation(summary = "Bỏ theo dõi một người dùng")
    public ResponseEntity<ApiResponse<Void>> unfollowUser(
            @PathVariable String userId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new com.pandafood.common.AppException(com.pandafood.common.ErrorCode.TOKEN_INVALID);
        }
        followService.unfollow(userDetails.getUserId(), userId);
        return ResponseEntity.ok(ApiResponse.success("Bỏ theo dõi thành công!", null));
    }

    @GetMapping("/{userId}/is-following")
    @Operation(summary = "Kiểm tra xem người dùng hiện tại có đang theo dõi userId này không")
    public ResponseEntity<ApiResponse<Boolean>> isFollowing(
            @PathVariable String userId,
            @RequestParam(required = false) String followerId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentFollowerId = userDetails != null ? userDetails.getUserId() : followerId;
        if (currentFollowerId == null) {
            return ResponseEntity.ok(ApiResponse.success(false));
        }
        return ResponseEntity.ok(ApiResponse.success(followService.isFollowing(currentFollowerId, userId)));
    }

    @GetMapping("/{userId}/following")
    @Operation(summary = "Lấy danh sách người dùng mà userId này đang theo dõi")
    public ResponseEntity<ApiResponse<List<Follow>>> getFollowing(@PathVariable String userId) {
        return ResponseEntity.ok(ApiResponse.success(followService.getFollowing(userId)));
    }

    @GetMapping("/{userId}/followers")
    @Operation(summary = "Lấy danh sách người dùng đang theo dõi userId này")
    public ResponseEntity<ApiResponse<List<Follow>>> getFollowers(@PathVariable String userId) {
        return ResponseEntity.ok(ApiResponse.success(followService.getFollowers(userId)));
    }

    @GetMapping("/{userId}/follow-counts")
    @Operation(summary = "Lấy số lượng người đang theo dõi và người được theo dõi")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFollowCounts(@PathVariable String userId) {
        return ResponseEntity.ok(ApiResponse.success(followService.getFollowCounts(userId)));
    }
}
