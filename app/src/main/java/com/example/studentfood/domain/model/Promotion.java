package com.example.studentfood.domain.model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Model Promotion: Chương trình khuyến mãi, voucher.
 */
public class Promotion implements Serializable {

    public enum PromoRefType {
        PLACE, MENU_ITEM, ORDER
    }

    public enum DiscountType {
        PERCENT, FIXED
    }

    private String promoId;
    private String refId;      // ID đối tượng áp dụng (PlaceId, MenuItemId...)
    private PromoRefType refType;    // PLACE, MENU_ITEM, ORDER
    private String title;
    private String description;
    private String promoCode;
    private DiscountType discountType;  // PERCENT, FIXED
    private double discountValue;
    private double minOrderValue;
    private int quantity;
    private int usedCount;
    private String createdBy;  // userId (Admin hoặc Owner)
    private long startDate;
    private long endDate;
    private boolean isActive;
    private long createdAt;
    private long updatedAt;

    public Promotion() {
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
        this.isActive = true;
        this.refType = PromoRefType.PLACE;
        this.discountType = DiscountType.PERCENT;
    }

    // ================== GETTERS & SETTERS ==================

    public String getPromoId() { return promoId; }
    public void setPromoId(String promoId) { this.promoId = promoId; }

    public String getRefId() { return refId; }
    public void setRefId(String refId) { this.refId = refId; }

    public PromoRefType getRefType() { return refType; }
    public void setRefType(PromoRefType refType) { this.refType = refType; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPromoCode() { return promoCode; }
    public void setPromoCode(String promoCode) { this.promoCode = promoCode; }

    public DiscountType getDiscountType() { return discountType; }
    public void setDiscountType(DiscountType discountType) { this.discountType = discountType; }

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

    // ================== HELPER ==================

    public boolean isCurrentlyValid() {
        long now = System.currentTimeMillis();
        return isActive && now >= startDate && now <= endDate && (quantity == 0 || usedCount < quantity);
    }

    public String getExpiryDateFormatted() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return "HSD: " + sdf.format(new Date(endDate));
    }

    public String getFormattedDiscount() {
        if (discountType == DiscountType.PERCENT) {
            return (int) discountValue + "%";
        } else {
            return String.format(Locale.getDefault(), "%,.0fđ", discountValue);
        }
    }
}
