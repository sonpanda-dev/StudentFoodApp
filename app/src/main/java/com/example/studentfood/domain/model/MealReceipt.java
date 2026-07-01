package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Model MealReceipt: Hóa đơn bữa ăn, dùng để thống kê chi tiêu và lịch sử ăn uống.
 */
public class MealReceipt implements Serializable {

    public enum MealType {
        BREAKFAST, LUNCH, DINNER, SNACK, OTHER
    }

    private String receiptId;
    private String userId;
    private String placeId;
    private double amount;
    private String note;
    private MealType mealType; 
    private int groupSize;
    private long visitDate;
    private long createdAt;

    public MealReceipt() {
        this.createdAt = System.currentTimeMillis();
        this.groupSize = 1;
        this.mealType = MealType.OTHER;
    }

    public String getReceiptId() { return receiptId; }
    public void setReceiptId(String receiptId) { this.receiptId = receiptId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public MealType getMealType() { return mealType; }
    public void setMealType(MealType mealType) { this.mealType = mealType; }

    public int getGroupSize() { return groupSize; }
    public void setGroupSize(int groupSize) { this.groupSize = groupSize; }

    public long getVisitDate() { return visitDate; }
    public void setVisitDate(long visitDate) { this.visitDate = visitDate; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
