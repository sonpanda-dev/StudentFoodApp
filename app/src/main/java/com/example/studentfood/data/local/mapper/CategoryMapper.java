package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.CategoryEntity;
import com.example.studentfood.domain.model.Category;
import com.example.studentfood.domain.model.Image;

import java.util.ArrayList;
import java.util.List;

public class CategoryMapper {

    // ================= ENTITY -> DOMAIN =================
    public static Category toDomain(CategoryEntity entity) {
        if (entity == null) return null;

        Category category = new Category();

        category.setCategoryId(entity.getCategoryId());
        category.setCategoryName(entity.getCategoryName());
        category.setSortOrder(entity.getSortOrder());
        category.setActive(entity.isActive());

        // DB field (legacy icon)
        category.setIcon(entity.getIcon());

        // Image mapping sẽ do Repository xử lý (JOIN images table)
        category.setCategoryIcon(null);
        category.setCategoryImage(null);

        return category;
    }

    // ================= DOMAIN -> ENTITY =================
    public static CategoryEntity toEntity(Category model) {
        if (model == null) return null;

        CategoryEntity entity = new CategoryEntity();

        entity.setCategoryId(model.getCategoryId());
        entity.setCategoryName(model.getCategoryName());
        entity.setSortOrder(model.getSortOrder());
        entity.setActive(model.isActive());

        // ưu tiên icon string nếu có
        if (model.getIcon() != null) {
            entity.setIcon(model.getIcon());
        } else if (model.getCategoryIcon() != null) {
            entity.setIcon(model.getCategoryIcon().getImageValue());
        } else {
            entity.setIcon(null);
        }

        return entity;
    }

    // ================= LIST MAPPERS =================

    public static List<Category> toDomainList(List<CategoryEntity> entities) {
        if (entities == null) return new ArrayList<>();

        List<Category> list = new ArrayList<>();
        for (CategoryEntity entity : entities) {
            list.add(toDomain(entity));
        }
        return list;
    }

    public static List<CategoryEntity> toEntityList(List<Category> models) {
        if (models == null) return new ArrayList<>();

        List<CategoryEntity> list = new ArrayList<>();
        for (Category model : models) {
            list.add(toEntity(model));
        }
        return list;
    }
}