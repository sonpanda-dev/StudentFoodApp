package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "meal_receipts",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = PlaceEntity.class,
                        parentColumns = "placeId",
                        childColumns = "placeId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"userId"}, name = "idx_receipt_user"),
                @Index(value = {"placeId"}, name = "idx_receipt_place"),
                @Index(value = {"createdAt"}, name = "idx_receipt_date"),
                @Index(value = {"visitDate"}, name = "idx_receipt_visit_date"),
                @Index(value = {"mealType"}, name = "idx_receipt_meal_type"),
                @Index(value = {"userId", "createdAt"}, name = "idx_receipt_user_date"),
                @Index(value = {"placeId", "createdAt"}, name = "idx_receipt_place_date")
        }
)
public class MealReceiptEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "receiptId")
    private String receiptId;

    @NonNull
    @ColumnInfo(name = "userId")
    private String userId;

    @NonNull
    @ColumnInfo(name = "placeId")
    private String placeId;

    @ColumnInfo(name = "amount")
    private double amount;

    @ColumnInfo(name = "note")
    private String note;

    @ColumnInfo(name = "mealType")
    private String mealType;

    @ColumnInfo(name = "groupSize")
    private int groupSize;

    @ColumnInfo(name = "visitDate")
    private long visitDate;

    @ColumnInfo(name = "createdAt")
    private long createdAt;

    public MealReceiptEntity() {}

    @NonNull public String getReceiptId() { return receiptId; }
    public void setReceiptId(@NonNull String receiptId) { this.receiptId = receiptId; }
    @NonNull public String getUserId() { return userId; }
    public void setUserId(@NonNull String userId) { this.userId = userId; }
    @NonNull public String getPlaceId() { return placeId; }
    public void setPlaceId(@NonNull String placeId) { this.placeId = placeId; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }
    public int getGroupSize() { return groupSize; }
    public void setGroupSize(int groupSize) { this.groupSize = groupSize; }
    public long getVisitDate() { return visitDate; }
    public void setVisitDate(long visitDate) { this.visitDate = visitDate; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
