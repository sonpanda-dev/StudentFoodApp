package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Model Category: Danh mục lớn của hệ thống (VD: Cơm, Phở, Đồ uống).
 * Khớp với TABLE_CATEGORY trong DBHelper.
 */
public class Category implements Serializable {

    private String categoryId;
    private String categoryName;
    private String icon; // Deprecated, use categoryIcon
    private int sortOrder;
    private boolean isActive;
    private Image categoryImage; // Banner/Main image
    private Image categoryIcon;  // Icon image

    public Category() {
        this.isActive = true;
    }

    public Category(String categoryId, String categoryName) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.isActive = true;
    }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Image getCategoryImage() { return categoryImage; }
    public void setCategoryImage(Image categoryImage) { this.categoryImage = categoryImage; }

    public Image getCategoryIcon() { return categoryIcon; }
    public void setCategoryIcon(Image categoryIcon) { this.categoryIcon = categoryIcon; }

    public String getIconUrl() {
        return categoryIcon != null ? categoryIcon.getImageValue() : icon;
    }

    public String getImageUrl() {
        return categoryImage != null ? categoryImage.getImageValue() : null;
    }

    @Override
    public String toString() {
        return categoryName;
    }
}
