package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "categories",
        indices = {
                // 1. Index đơn: Lọc nhanh các danh mục đang hoạt động (isActive)
                @Index(value = {"isActive"}, name = "idx_category_active"),

                // 2. Index đơn: Sắp xếp danh mục theo thứ tự hiển thị định sẵn
                @Index(value = {"sortOrder"}, name = "idx_category_sort"),

                // 3. Index phức hợp (Quan trọng nhất): Tối ưu hóa tuyệt đối cho câu lệnh lấy danh sách active + sort cùng lúc
                @Index(value = {"isActive", "sortOrder"}, name = "idx_category_active_sort")
        }
)
public class CategoryEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "categoryId")
    private String categoryId;

    @NonNull
    @ColumnInfo(name = "categoryName")
    private String categoryName;

    // TEXT icon (legacy field trong DB)
    @ColumnInfo(name = "icon")
    private String icon;

    @ColumnInfo(name = "sortOrder")
    private int sortOrder;

    @ColumnInfo(name = "isActive")
    private boolean isActive;

    public CategoryEntity() {
        this.isActive = true;
    }

    public CategoryEntity(@NonNull String categoryId,
                          @NonNull String categoryName,
                          String icon,
                          int sortOrder,
                          boolean isActive) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.icon = icon;
        this.sortOrder = sortOrder;
        this.isActive = isActive;
    }

    // ================= GETTER / SETTER =================

    @NonNull
    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(@NonNull String categoryId) {
        this.categoryId = categoryId;
    }

    @NonNull
    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(@NonNull String categoryName) {
        this.categoryName = categoryName;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}