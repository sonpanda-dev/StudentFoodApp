package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.service.BannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Banners (Banner trang chủ)")
public class BannerController {

    private final BannerService bannerService;

    @GetMapping("/banners")
    @Operation(summary = "Lấy danh sách banner trang chủ đang hoạt động (hỗ trợ lọc theo categoryId; banner không gán category luôn hiển thị)")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getActiveBanners(
            @RequestParam(required = false) String categoryId
    ) {
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách banner thành công.", bannerService.getActiveBanners(categoryId)));
    }

    @GetMapping("/admin/banners")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin xem toàn bộ banner")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllBanners() {
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách banner thành công.", bannerService.getAllBanners()));
    }

    @PostMapping("/admin/banners")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin tạo banner mới")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createBanner(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(ApiResponse.success("Tạo banner thành công.", bannerService.createBanner(request)));
    }

    @PutMapping("/admin/banners/{bannerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin cập nhật banner")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateBanner(
            @PathVariable String bannerId,
            @RequestBody Map<String, Object> request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật banner thành công.", bannerService.updateBanner(bannerId, request)));
    }

    @DeleteMapping("/admin/banners/{bannerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin xóa banner")
    public ResponseEntity<ApiResponse<Void>> deleteBanner(@PathVariable String bannerId) {
        bannerService.deleteBanner(bannerId);
        return ResponseEntity.ok(ApiResponse.success("Xóa banner thành công.", null));
    }

    @PatchMapping("/admin/banners/{bannerId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin bật/tắt banner")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateBannerStatus(
            @PathVariable String bannerId,
            @RequestBody Map<String, Object> request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái banner thành công.", bannerService.updateBannerStatus(bannerId, request)));
    }

    @PutMapping("/admin/banners/reorder")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin sắp xếp lại thứ tự banner")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> reorderBanners(
            @RequestBody Map<String, List<String>> request
    ) {
        List<String> orderedIds = request != null ? request.get("orderedIds") : null;
        return ResponseEntity.ok(ApiResponse.success("Đã lưu thứ tự banner.", bannerService.reorderBanners(orderedIds)));
    }
}
