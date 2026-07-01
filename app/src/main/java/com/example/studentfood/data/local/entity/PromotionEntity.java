package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "promotions",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "createdBy",
                        onDelete = ForeignKey.SET_NULL
                )
        },
        indices = {
                @Index(value = {"promoCode"}, unique = true, name = "idx_promo_code"),
                @Index(value = {"refId", "refType"}, name = "idx_promo_ref"),
                @Index(value = {"isActive"}, name = "idx_promo_active"),
                @Index(value = {"startDate", "endDate"}, name = "idx_promo_time"),
                @Index(value = {"createdBy"}, name = "idx_promo_created_by")
        }
)
public class PromotionEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "promoId")
    private String promoId;

    @ColumnInfo(name = "refId")
    private String refId;

    @ColumnInfo(name = "refType")
    private String refType; // PLACE, MENU_ITEM, ORDER

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "description")
    private String description;

    @NonNull
    @ColumnInfo(name = "promoCode")
    private String promoCode;

    @NonNull
    @ColumnInfo(name = "discountType")
    private String discountType; // PERCENT, FIXED

    @ColumnInfo(name = "discountValue")
    private double discountValue;

    @ColumnInfo(name = "minOrderValue")
    private double minOrderValue;

    @ColumnInfo(name = "quantity")
    private int quantity;

    @ColumnInfo(name = "usedCount")
    private int usedCount;

    @ColumnInfo(name = "createdBy")
    private String createdBy;

    @ColumnInfo(name = "startDate")
    private long startDate;

    @ColumnInfo(name = "endDate")
    private long endDate;

    @ColumnInfo(name = "isActive")
    private boolean isActive;

    @ColumnInfo(name = "createdAt")
    private long createdAt;

    @ColumnInfo(name = "updatedAt")
    private long updatedAt;

    public PromotionEntity() {}

    @NonNull
    public String getPromoId() { return promoId; }
    public void setPromoId(@NonNull String promoId) { this.promoId = promoId; }

    public String getRefId() { return refId; }
    public void setRefId(String refId) { this.refId = refId; }

    public String getRefType() { return refType; }
    public void setRefType(String refType) { this.refType = refType; }

    @NonNull
    public String getTitle() { return title; }
    public void setTitle(@NonNull String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @NonNull
    public String getPromoCode() { return promoCode; }
    public void setPromoCode(@NonNull String promoCode) { this.promoCode = promoCode; }

    @NonNull
    public String getDiscountType() { return discountType; }
    public void setDiscountType(@NonNull String discountType) { this.discountType = discountType; }

    public double getDiscountValue() { return discountValue; }
    public void setDiscountValue(double discountValue) { this.discountValue = discountValue; }

    public double getMinOrderValue() { return minOrderValue; }
    public void setMinOrderValue(double minOrderValue) { this.minOrderValue = minOrderValue; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getUsedCount() { return usedCount; }
    public void setUsedCount(int usedCount) { this.usedCount = usedCount; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public long getStartDate() { return startDate; }
    public void setStartDate(long startDate) { this.startDate = startDate; }

    public long getEndDate() { return endDate; }
    public void setEndDate(long endDate) { this.endDate = endDate; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
