package com.pandafood.service;

import com.pandafood.dto.category.CategoryResponse;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.entity.Category;
import com.pandafood.repository.CategoryRepository;
import com.pandafood.repository.PlaceCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Danh mục món ăn được nạp một lần từ {@code resources/seed/categories.json}
 * bởi {@link com.pandafood.config.MasterDataSeeder}.
 */
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final PlaceCategoryRepository placeCategoryRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {
        return categoryRepository.findByActiveTrueOrderBySortOrderAsc().stream()
                .map(c -> CategoryResponse.builder()
                        .categoryId(c.getCategoryId())
                        .name(c.getName())
                        .icon(c.getIcon())
                        .iconUrl(c.getIcon())
                        .sortOrder(c.getSortOrder())
                        .displayOrder(c.getSortOrder())
                        .active(c.isActive())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAllByOrderBySortOrderAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public CategoryResponse createCategory(Map<String, Object> request) {
        String name = value(request, "name");
        validateName(name);
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Tên danh mục đã tồn tại.");
        }
        Category category = Category.builder()
                .categoryId(UUID.randomUUID().toString())
                .name(name)
                .icon(blankToNull(value(request, "icon")))
                .sortOrder(number(request.get("sortOrder"), 0))
                .active(request.get("active") == null || Boolean.TRUE.equals(request.get("active")))
                .build();
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateCategory(String id, Map<String, Object> request) {
        Category category = find(id);
        if (request.containsKey("name")) {
            String name = value(request, "name");
            validateName(name);
            if (categoryRepository.existsByNameIgnoreCaseAndCategoryIdNot(name, id)) {
                throw new AppException(ErrorCode.VALIDATION_ERROR, "Tên danh mục đã tồn tại.");
            }
            category.setName(name);
        }
        if (request.containsKey("icon")) category.setIcon(blankToNull(value(request, "icon")));
        if (request.get("sortOrder") instanceof Number) category.setSortOrder(number(request.get("sortOrder"), 0));
        if (request.get("active") instanceof Boolean) category.setActive((Boolean) request.get("active"));
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateCategoryStatus(String id, Map<String, Object> request) {
        Category category = find(id);
        if (!(request.get("active") instanceof Boolean)) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "active phải là true hoặc false.");
        }
        category.setActive((Boolean) request.get("active"));
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(String id) {
        Category category = find(id);
        if (placeCategoryRepository.countByCategoryId(id) > 0) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Danh mục đang được gán cho quán. Hãy tắt danh mục thay vì xóa.");
        }
        categoryRepository.delete(category);
    }

    @Transactional
    public List<CategoryResponse> reorderCategories(List<String> orderedIds) {
        if (orderedIds == null || orderedIds.isEmpty()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Danh sách thứ tự danh mục không được để trống.");
        }
        List<Category> all = categoryRepository.findAllByOrderBySortOrderAsc();
        Map<String, Category> byId = new LinkedHashMap<>();
        for (Category c : all) {
            byId.put(c.getCategoryId(), c);
        }
        int order = 1;
        Set<String> seen = new HashSet<>();
        for (String id : orderedIds) {
            Category c = byId.get(id);
            if (c != null && seen.add(id)) {
                c.setSortOrder(order++);
            }
        }
        for (Category c : all) {
            if (!seen.contains(c.getCategoryId())) {
                c.setSortOrder(order++);
            }
        }
        categoryRepository.saveAll(all);
        return getAllCategories();
    }

    private Category find(String id) {
        return categoryRepository.findById(id).orElseThrow(() ->
                new AppException(ErrorCode.TARGET_NOT_FOUND, "Không tìm thấy danh mục."));
    }

    private CategoryResponse toResponse(Category c) {
        return CategoryResponse.builder().categoryId(c.getCategoryId()).name(c.getName())
                .icon(c.getIcon()).iconUrl(c.getIcon()).sortOrder(c.getSortOrder())
                .displayOrder(c.getSortOrder()).active(c.isActive()).build();
    }

    private String value(Map<String, Object> request, String key) {
        return request.get(key) == null ? "" : String.valueOf(request.get(key)).trim();
    }

    private void validateName(String name) {
        if (name.isBlank() || name.length() > 100) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Tên danh mục không được để trống và tối đa 100 ký tự.");
        }
    }

    private int number(Object value, int fallback) { return value instanceof Number ? ((Number) value).intValue() : fallback; }
    private String blankToNull(String value) { return value.isBlank() ? null : value; }
}
