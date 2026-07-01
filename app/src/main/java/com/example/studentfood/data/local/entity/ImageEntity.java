package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "images",
        indices = {
                // 1. Index phức hợp: Lấy tất cả ảnh theo đối tượng cụ thể (Ví dụ: Tìm toàn bộ ảnh của PLACE có ID = X)
                @Index(value = {"refId", "refType"}, name = "idx_image_ref"),

                // 2. Index phức hợp: Lấy ảnh và sắp xếp theo thứ tự ưu tiên hiển thị (sortOrder)
                @Index(value = {"refId", "sortOrder"}, name = "idx_image_sort"),

                // 3. Index đơn: Tìm kiếm nhanh ảnh đại diện hoặc ảnh bìa (avatar, cover image)
                @Index(value = {"isPrimary"}, name = "idx_image_primary"),

                // 4. Index đơn: Lọc nhanh trạng thái ảnh còn hoạt động hay đã xóa ẩn (soft delete)
                @Index(value = {"isActive"}, name = "idx_image_active")
        }
)
public class ImageEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "imageId")
    private String imageId;

    @NonNull
    @ColumnInfo(name = "refId")
    private String refId;

    @NonNull
    @ColumnInfo(name = "refType")
    private String refType; // USER / PLACE / POST / REVIEW / MENU_ITEM...

    @NonNull
    @ColumnInfo(name = "imageValue")
    private String imageValue;

    @ColumnInfo(name = "type")
    private String type; // ImageType (store enum.name() or int)

    @ColumnInfo(name = "source")
    private String source; // LOCAL / URL

    @ColumnInfo(name = "sortOrder")
    private int sortOrder;

    @ColumnInfo(name = "isPrimary")
    private boolean isPrimary;

    @ColumnInfo(name = "isActive")
    private int isActive; // 1 = active, 0 = inactive

    @ColumnInfo(name = "createdAt")
    private long createdAt;

    @ColumnInfo(name = "updatedAt")
    private long updatedAt;

    public ImageEntity() {
        this.isActive = 1;
        this.sortOrder = 0;
        this.isPrimary = false;
    }

    public ImageEntity(@NonNull String imageId,
                       @NonNull String refId,
                       @NonNull String refType,
                       @NonNull String imageValue,
                       String type,
                       String source,
                       int sortOrder,
                       boolean isPrimary,
                       int isActive,
                       long createdAt,
                       long updatedAt) {

        this.imageId = imageId;
        this.refId = refId;
        this.refType = refType;
        this.imageValue = imageValue;
        this.type = type;
        this.source = source;
        this.sortOrder = sortOrder;
        this.isPrimary = isPrimary;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ================= GETTERS / SETTERS =================

    @NonNull
    public String getImageId() {
        return imageId;
    }

    public void setImageId(@NonNull String imageId) {
        this.imageId = imageId;
    }

    @NonNull
    public String getRefId() {
        return refId;
    }

    public void setRefId(@NonNull String refId) {
        this.refId = refId;
    }

    @NonNull
    public String getRefType() {
        return refType;
    }

    public void setRefType(@NonNull String refType) {
        this.refType = refType;
    }

    @NonNull
    public String getImageValue() {
        return imageValue;
    }

    public void setImageValue(@NonNull String imageValue) {
        this.imageValue = imageValue;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public boolean isPrimary() {
        return isPrimary;
    }

    public void setPrimary(boolean primary) {
        isPrimary = primary;
    }

    public int getIsActive() {
        return isActive;
    }

    public void setIsActive(int isActive) {
        this.isActive = isActive;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}