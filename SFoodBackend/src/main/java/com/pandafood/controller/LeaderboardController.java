package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.dto.leaderboard.*;
import com.pandafood.service.LeaderboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/leaderboard")
@RequiredArgsConstructor
@Tag(name = "Leaderboard (Bảng xếp hạng sinh viên & quán ăn)", description = "APIs bảng xếp hạng vinh danh sinh viên, quán ăn, bài viết nổi bật tuần")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @Operation(summary = "Lấy tổng hợp bảng xếp hạng tuần (Top người dùng, quán ăn, review, bài viết, trường)")
    @GetMapping
    public ResponseEntity<ApiResponse<LeaderboardOverviewResponse>> getOverviewLeaderboard(
            @RequestParam(required = false, defaultValue = "10") int limit
    ) {
        LeaderboardOverviewResponse response = leaderboardService.getOverviewLeaderboard(limit);
        return ResponseEntity.ok(ApiResponse.success("Lấy tổng hợp bảng xếp hạng thành công.", response));
    }

    @Operation(summary = "Bảng xếp hạng sinh viên tích cực (Reviewer)")
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserLeaderboardResponse>>> getUserLeaderboard(
            @RequestParam(required = false, defaultValue = "10") int limit
    ) {
        List<UserLeaderboardResponse> response = leaderboardService.getUserLeaderboard(limit);
        return ResponseEntity.ok(ApiResponse.success("Lấy bảng xếp hạng sinh viên thành công.", response));
    }

    @Operation(summary = "Bảng xếp hạng quán ăn nổi bật theo tuần")
    @GetMapping("/places")
    public ResponseEntity<ApiResponse<List<PlaceLeaderboardResponse>>> getPlaceLeaderboard(
            @RequestParam(required = false, defaultValue = "10") int limit,
            @RequestParam(required = false) String universityId
    ) {
        List<PlaceLeaderboardResponse> response = leaderboardService.getPlaceLeaderboard(limit, universityId);
        return ResponseEntity.ok(ApiResponse.success("Lấy bảng xếp hạng quán ăn thành công.", response));
    }

    @Operation(summary = "Bảng xếp hạng bài đánh giá được yêu thích nhất")
    @GetMapping("/reviews")
    public ResponseEntity<ApiResponse<List<ReviewLeaderboardResponse>>> getReviewLeaderboard(
            @RequestParam(required = false, defaultValue = "10") int limit
    ) {
        List<ReviewLeaderboardResponse> response = leaderboardService.getReviewLeaderboard(limit);
        return ResponseEntity.ok(ApiResponse.success("Lấy bảng xếp hạng bài đánh giá thành công.", response));
    }

    @Operation(summary = "Bảng xếp hạng bài viết cộng đồng thịnh hành")
    @GetMapping("/posts")
    public ResponseEntity<ApiResponse<List<PostLeaderboardResponse>>> getPostLeaderboard(
            @RequestParam(required = false, defaultValue = "10") int limit
    ) {
        List<PostLeaderboardResponse> response = leaderboardService.getPostLeaderboard(limit);
        return ResponseEntity.ok(ApiResponse.success("Lấy bảng xếp hạng bài viết thành công.", response));
    }

    @Operation(summary = "Bảng xếp hạng trường đại học sôi nổi nhất (hỗ trợ mode=TOTAL hoặc PER_CAPITA)")
    @GetMapping("/universities")
    public ResponseEntity<ApiResponse<List<UniversityLeaderboardResponse>>> getUniversityLeaderboard(
            @RequestParam(required = false, defaultValue = "10") int limit,
            @RequestParam(required = false, defaultValue = "TOTAL") String mode
    ) {
        List<UniversityLeaderboardResponse> response = leaderboardService.getUniversityLeaderboard(limit, mode);
        return ResponseEntity.ok(ApiResponse.success("Lấy bảng xếp hạng trường đại học thành công.", response));
    }

    @Operation(summary = "Lấy snapshot bảng xếp hạng tuần đã lưu (weekly_leaderboards)")
    @GetMapping("/snapshot")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getWeeklySnapshot(
            @RequestParam(required = false) String weekKey,
            @RequestParam(defaultValue = "PLACE") String boardType
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy snapshot bảng xếp hạng tuần thành công.",
                leaderboardService.getWeeklySnapshot(weekKey, boardType)
        ));
    }

    @Operation(summary = "Chốt snapshot bảng xếp hạng tuần hiện tại")
    @PostMapping("/snapshot")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> refreshWeeklySnapshot(
            @RequestParam(required = false) String weekKey,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Đã lưu snapshot bảng xếp hạng tuần.",
                leaderboardService.refreshWeeklySnapshot(weekKey, limit)
        ));
    }
}
