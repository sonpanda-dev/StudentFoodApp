package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.PromotionEntity;

import java.util.List;

@Dao
public interface PromotionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(PromotionEntity promotion);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<PromotionEntity> promotions);

    @Query("SELECT * FROM promotions WHERE promoId = :promoId LIMIT 1")
    PromotionEntity getById(String promoId);

    // 1. Tra cứu voucher theo CODE (QUAN TRỌNG NHẤT - APPLY PROMO)
    @Query("SELECT * FROM promotions WHERE promoCode = :code LIMIT 1")
    PromotionEntity getByCode(String code);

    // 2. Lọc promotion theo ref (PLACE / MENU_ITEM / ORDER)
    @Query("SELECT * FROM promotions WHERE refId = :refId AND refType = :refType")
    List<PromotionEntity> getByRef(String refId, String refType);

    // 3. Lọc promotion đang active (UI hiển thị danh sách voucher)
    @Query("SELECT * FROM promotions WHERE isActive = 1")
    List<PromotionEntity> getAllActive();

    @Query("SELECT * FROM promotions WHERE refId = :refId AND refType = :refType AND isActive = 1")
    List<PromotionEntity> getActiveByRef(String refId, String refType);

    // 4. Lọc promotion theo thời gian (VALID)
    @Query("SELECT * FROM promotions WHERE isActive = 1 AND :currentTime >= startDate AND :currentTime <= endDate")
    List<PromotionEntity> getValidPromotions(long currentTime);

    // 5. Lọc theo creator
    @Query("SELECT * FROM promotions WHERE createdBy = :userId")
    List<PromotionEntity> getByCreator(String userId);

    @Update
    void update(PromotionEntity promotion);

    @Query("DELETE FROM promotions WHERE promoId = :promoId")
    void deleteById(String promoId);

    @Query("UPDATE promotions SET isActive = :active WHERE promoId = :promoId")
    void setActivationStatus(String promoId, boolean active);
}
