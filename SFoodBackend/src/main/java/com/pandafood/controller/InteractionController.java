package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.entity.Interaction;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.InteractionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/interactions")
@RequiredArgsConstructor
@Tag(name = "Interactions (Tương tác like, lưu, chia sẻ, xem)")
public class InteractionController {

    private final InteractionService interactionService;

    @PostMapping
    @Operation(summary = "Ghi nhận tương tác của người dùng (LIKE, SHARE, VIEW, SAVE)")
    public ResponseEntity<ApiResponse<Interaction>> recordInteraction(
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String userId = userDetails != null ? userDetails.getUserId() : (request.get("userId") != null ? String.valueOf(request.get("userId")) : "anonymous");
        String refId = String.valueOf(request.get("refId"));
        String refType = String.valueOf(request.getOrDefault("refType", "PLACE"));
        String interactionType = String.valueOf(request.getOrDefault("interactionType", "VIEW"));

        Interaction interaction = interactionService.recordInteraction(userId, refId, refType, interactionType);
        return ResponseEntity.ok(ApiResponse.success("Ghi nhận tương tác thành công", interaction));
    }

    @DeleteMapping
    @Operation(summary = "Hủy tương tác của người dùng")
    public ResponseEntity<ApiResponse<Void>> removeInteraction(
            @RequestParam String refId,
            @RequestParam(defaultValue = "PLACE") String refType,
            @RequestParam(defaultValue = "LIKE") String interactionType,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails != null) {
            interactionService.removeInteraction(userDetails.getUserId(), refId, refType, interactionType);
        }
        return ResponseEntity.ok(ApiResponse.success("Hủy tương tác thành công", null));
    }

    @GetMapping("/status")
    @Operation(summary = "Kiểm tra xem người dùng hiện tại đã tương tác chưa")
    public ResponseEntity<ApiResponse<Boolean>> checkStatus(
            @RequestParam String refId,
            @RequestParam(defaultValue = "PLACE") String refType,
            @RequestParam(defaultValue = "LIKE") String interactionType,
            @RequestParam(required = false) String userId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String targetUserId = userDetails != null ? userDetails.getUserId() : userId;
        if (targetUserId == null) {
            return ResponseEntity.ok(ApiResponse.success(false));
        }
        return ResponseEntity.ok(ApiResponse.success(interactionService.hasInteracted(targetUserId, refId, refType, interactionType)));
    }

    @GetMapping("/count")
    @Operation(summary = "Đếm tổng số lượt tương tác theo mục tiêu")
    public ResponseEntity<ApiResponse<Long>> getCount(
            @RequestParam String refId,
            @RequestParam(defaultValue = "PLACE") String refType,
            @RequestParam(defaultValue = "LIKE") String interactionType
    ) {
        return ResponseEntity.ok(ApiResponse.success(interactionService.countInteractions(refId, refType, interactionType)));
    }
}
