package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Model MenuCategory: Danh mục thực đơn của quán (VD: Khai vị, Món chính, Đồ uống).
 */
public class MenuCategory implements Serializable {

    // ================== PERSISTENCE PROPERTIES (DB) ==================
    private String menuCategoryId;
    private String placeId;
    private String menuCategoryName;
    private String description;
    private int sortOrder;
    private boolean isActive;
    private String icon;
    private long createdAt;
    private long updatedAt;

    public MenuCategory() {
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
        this.isActive = true;
    }

    // ================== GETTERS & SETTERS ==================

    public String getMenuCategoryId() { return menuCategoryId; }
    public void setMenuCategoryId(String menuCategoryId) { this.menuCategoryId = menuCategoryId; }

    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }

    public String getMenuCategoryName() { return menuCategoryName; }
    public void setMenuCategoryName(String menuCategoryName) { this.menuCategoryName = menuCategoryName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
