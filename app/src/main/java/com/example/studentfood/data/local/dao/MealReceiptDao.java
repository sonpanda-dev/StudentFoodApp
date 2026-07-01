package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.MealReceiptEntity;

import java.util.List;

@Dao
public interface MealReceiptDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(MealReceiptEntity receipt);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<MealReceiptEntity> receipts);

    @Query("SELECT * FROM meal_receipts WHERE receiptId = :receiptId LIMIT 1")
    MealReceiptEntity getById(String receiptId);

    @Query("SELECT * FROM meal_receipts WHERE userId = :userId ORDER BY visitDate DESC")
    List<MealReceiptEntity> getByUserId(String userId);

    @Query("SELECT * FROM meal_receipts WHERE placeId = :placeId ORDER BY visitDate DESC")
    List<MealReceiptEntity> getByPlaceId(String placeId);

    @Query("SELECT * FROM meal_receipts WHERE userId = :userId AND visitDate BETWEEN :startDate AND :endDate ORDER BY visitDate DESC")
    List<MealReceiptEntity> getHistoryInRange(String userId, long startDate, long endDate);

    @Query("SELECT * FROM meal_receipts WHERE userId = :userId AND mealType = :mealType ORDER BY visitDate DESC")
    List<MealReceiptEntity> getByMealType(String userId, String mealType);

    @Update
    void update(MealReceiptEntity receipt);

    @Query("DELETE FROM meal_receipts WHERE receiptId = :receiptId")
    void deleteById(String receiptId);

    @Query("SELECT SUM(amount) FROM meal_receipts WHERE userId = :userId AND visitDate BETWEEN :startDate AND :endDate")
    double getTotalSpending(String userId, long startDate, long endDate);

    @Query("SELECT COUNT(*) FROM meal_receipts WHERE userId = :userId")
    int countByUser(String userId);
}
