package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.entity.CheckIn;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.CheckInService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "CheckIn Management (Điểm danh & Check-in quán ăn)")
public class CheckInController {

    private final CheckInService checkInService;

    @PostMapping("/restaurants/{placeId}/check-in")
    @Operation(summary = "Check-in tại quán ăn (chia sẻ với cộng đồng sinh viên)")
    public ResponseEntity<ApiResponse<CheckIn>> checkIn(
            @PathVariable String placeId,
            @RequestBody(required = false) Map<String, Object> request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String userId = userDetails != null ? userDetails.getUserId() : null;
        if (request == null) request = Map.of();
        CheckIn checkIn = checkInService.checkIn(userId, placeId, request);
        return ResponseEntity.ok(ApiResponse.success("Check-in thành công!", checkIn));
    }

    @GetMapping("/restaurants/{placeId}/check-ins")
    @Operation(summary = "Lấy danh sách các lượt check-in gần nhất tại quán ăn")
    public ResponseEntity<ApiResponse<List<CheckIn>>> getPlaceCheckIns(@PathVariable String placeId) {
        return ResponseEntity.ok(ApiResponse.success(checkInService.getCheckInsByPlace(placeId)));
    }

    @GetMapping("/check-ins/user/{userId}")
    @Operation(summary = "Lấy danh sách các lượt check-in của một người dùng")
    public ResponseEntity<ApiResponse<List<CheckIn>>> getUserCheckIns(@PathVariable String userId) {
        return ResponseEntity.ok(ApiResponse.success(checkInService.getCheckInsByUser(userId)));
    }

    @GetMapping("/restaurants/{placeId}/check-in-stats")
    @Operation(summary = "Lấy số lượt check-in của quán và của người dùng hiện tại")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCheckInStats(
            @PathVariable String placeId,
            @RequestParam(required = false) String userId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String effectiveUserId = (userId != null && !userId.isBlank())
                ? userId
                : (userDetails != null ? userDetails.getUserId() : null);
        return ResponseEntity.ok(ApiResponse.success(checkInService.getPlaceCheckInStats(placeId, effectiveUserId)));
    }

    @GetMapping("/restaurants/{placeId}/campus-territory")
    @Operation(summary = "Lấy thông tin 'Quán ruột của trường nào' (Campus Territory 30 ngày gần nhất)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCampusTerritory(@PathVariable String placeId) {
        return ResponseEntity.ok(ApiResponse.success(checkInService.getPlaceCampusTerritory(placeId)));
    }
}
