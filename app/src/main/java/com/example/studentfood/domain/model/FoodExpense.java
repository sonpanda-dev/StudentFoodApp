package com.example.studentfood.domain.model;

import java.io.Serializable;

public class FoodExpense implements Serializable {
    private String expenseId;
    private String userId;
    private String placeId;
    private double amount;
    private long timestamp;
    private String note;
    private String mealType;
    private long createdAt;

    public FoodExpense() {
        this.timestamp = System.currentTimeMillis();
        this.createdAt = System.currentTimeMillis();
    }

    public String getExpenseId() { return expenseId; }
    public void setExpenseId(String expenseId) { this.expenseId = expenseId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public void setExpenseDate(long date) { this.timestamp = date; }
    public long getExpenseDate() { return timestamp; }
}
