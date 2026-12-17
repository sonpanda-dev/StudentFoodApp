package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.report.CreateReportRequest;
import com.pandafood.dto.report.ReportResponse;
import com.pandafood.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Report Management (Báo cáo vi phạm)", description = "Tiếp nhận khiếu nại báo cáo quán ăn đóng cửa, sai vị trí, spam nội dung")
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "API 9: Người dùng nộp báo cáo vi phạm quán ăn, bài viết, bình luận (UC-51)")
    public ResponseEntity<ApiResponse<ReportResponse>> createReport(
            @Valid @RequestBody CreateReportRequest request,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        ReportResponse response = reportService.createReport(request, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Gửi báo cáo thành công. Ban Quản trị sẽ xem xét xử lý sớm nhất.", response));
    }

    @GetMapping("/my-reports")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lấy danh sách các báo cáo vi phạm do chính người dùng gửi")
    public ResponseEntity<ApiResponse<PageResponse<ReportResponse>>> getMyReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal(expression = "userId") String currentUserId
    ) {
        Pageable pageable = PageRequest.of(page, size);
        PageResponse<ReportResponse> response = reportService.getUserReports(currentUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
