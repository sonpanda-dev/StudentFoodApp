package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.MenuItemEntity;
import com.example.studentfood.domain.model.MenuItem;

public class MenuItemMapper {

    // ================= ENTITY -> DOMAIN =================
    public static MenuItem toDomain(MenuItemEntity e) {
        if (e == null) return null;

        MenuItem m = new MenuItem();
        m.setItemId(e.getItemId());
        m.setPlaceId(e.getPlaceId());
        m.setMenuCategoryId(e.getMenuCategoryId());
        m.setItemName(e.getItemName());
        m.setDescription(e.getDescription());
        m.setPrice(e.getPrice());
        m.setOriginalPrice(e.getOriginalPrice());
        m.setSoldCount(e.getSoldCount());
        m.setAvailable(e.isAvailable());
        m.setActive(e.isActive());
        m.setSortOrder(e.getSortOrder());
        m.setCreatedAt(e.getCreatedAt());
        m.setUpdatedAt(e.getUpdatedAt());

        return m;
    }

    // ================= DOMAIN -> ENTITY =================
    public static MenuItemEntity toEntity(MenuItem m) {
        if (m == null) return null;

        MenuItemEntity e = new MenuItemEntity();
        e.setItemId(m.getItemId());
        e.setPlaceId(m.getPlaceId());
        e.setMenuCategoryId(m.getMenuCategoryId());
        e.setItemName(m.getItemName());
        e.setDescription(m.getDescription());
        e.setPrice(m.getPrice());
        e.setOriginalPrice(m.getOriginalPrice());
        e.setSoldCount(m.getSoldCount());
        e.setAvailable(m.isAvailable());
        e.setActive(m.isActive());
        e.setSortOrder(m.getSortOrder());
        e.setCreatedAt(m.getCreatedAt());
        e.setUpdatedAt(m.getUpdatedAt());

        return e;
    }
}