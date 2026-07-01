package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.MenuCategoryEntity;
import com.example.studentfood.domain.model.MenuCategory;

public class MenuCategoryMapper {

    // ================= ENTITY -> DOMAIN =================
    public static MenuCategory toDomain(MenuCategoryEntity e) {
        if (e == null) return null;

        MenuCategory m = new MenuCategory();
        m.setMenuCategoryId(e.getMenuCategoryId());
        m.setPlaceId(e.getPlaceId());
        m.setMenuCategoryName(e.getMenuCategoryName());
        m.setDescription(e.getDescription());
        m.setSortOrder(e.getSortOrder());
        m.setActive(e.isActive());
        m.setIcon(e.getIcon());
        m.setCreatedAt(e.getCreatedAt());
        m.setUpdatedAt(e.getUpdatedAt());

        return m;
    }

    // ================= DOMAIN -> ENTITY =================
    public static MenuCategoryEntity toEntity(MenuCategory m) {
        if (m == null) return null;

        MenuCategoryEntity e = new MenuCategoryEntity();
        e.setMenuCategoryId(m.getMenuCategoryId());
        e.setPlaceId(m.getPlaceId());
        e.setMenuCategoryName(m.getMenuCategoryName());
        e.setDescription(m.getDescription());
        e.setSortOrder(m.getSortOrder());
        e.setActive(m.isActive());
        e.setIcon(m.getIcon());
        e.setCreatedAt(m.getCreatedAt());
        e.setUpdatedAt(m.getUpdatedAt());

        return e;
    }
}