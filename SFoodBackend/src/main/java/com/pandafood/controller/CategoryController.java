package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.dto.category.CategoryResponse;
import com.pandafood.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Categories (Danh mục món ăn & quán ăn)", description = "APIs danh mục thể loại ẩm thực")
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "Lấy danh sách các danh mục ẩm thực đang hoạt động")
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategories() {
        List<CategoryResponse> categories = categoryService.getActiveCategories();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh mục thành công.", categories));
    }

    @GetMapping("/admin/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách danh mục thành công.", categoryService.getAllCategories()));
    }

    @PostMapping("/admin/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(ApiResponse.success("Tạo danh mục thành công.", categoryService.createCategory(request)));
    }

    @PutMapping("/admin/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(@PathVariable String id, @RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật danh mục thành công.", categoryService.updateCategory(id, request)));
    }

    @PatchMapping("/admin/categories/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategoryStatus(@PathVariable String id, @RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái danh mục thành công.", categoryService.updateCategoryStatus(id, request)));
    }

    @DeleteMapping("/admin/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable String id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa danh mục thành công.", null));
    }

    @PutMapping("/admin/categories/reorder")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin sắp xếp lại thứ tự danh mục")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> reorderCategories(
            @RequestBody Map<String, List<String>> request
    ) {
        List<String> orderedIds = request != null ? request.get("orderedIds") : null;
        return ResponseEntity.ok(ApiResponse.success("Đã lưu thứ tự danh mục.", categoryService.reorderCategories(orderedIds)));
    }
}
