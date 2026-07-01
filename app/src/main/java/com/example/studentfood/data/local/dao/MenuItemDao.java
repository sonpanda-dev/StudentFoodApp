package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.MenuItemEntity;

import java.util.List;

import io.reactivex.rxjava3.core.Single;

@Dao
public interface MenuItemDao {

    // ================= INSERT =================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(MenuItemEntity entity);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<MenuItemEntity> list);

    // ================= READ =================
    @Query("SELECT * FROM menu_items")
    Single<List<MenuItemEntity>> getAll();

    @Query("SELECT * FROM menu_items WHERE placeId = :placeId")
    List<MenuItemEntity> getByPlace(String placeId);

    @Query("SELECT * FROM menu_items WHERE menuCategoryId = :categoryId")
    List<MenuItemEntity> getByCategory(String categoryId);

    @Query("SELECT * FROM menu_items WHERE placeId = :placeId AND menuCategoryId = :categoryId")
    List<MenuItemEntity> getByPlaceAndCategory(String placeId, String categoryId);

    @Query("SELECT * FROM menu_items WHERE isActive = 1 AND isAvailable = 1 AND placeId = :placeId")
    List<MenuItemEntity> getActiveAvailableByPlace(String placeId);

    @Query("SELECT * FROM menu_items ORDER BY soldCount DESC")
    List<MenuItemEntity> getBestSeller();

    @Query("SELECT * FROM menu_items WHERE itemName LIKE '%' || :keyword || '%'")
    List<MenuItemEntity> searchByName(String keyword);

    @Query("SELECT COUNT(*) FROM menu_items WHERE placeId = :placeId")
    int countByPlace(String placeId);

    // ================= UPDATE =================
    @Update
    void update(MenuItemEntity entity);

    @Query("UPDATE menu_items SET isAvailable = :available WHERE itemId = :id")
    void updateAvailable(String id, boolean available);

    @Query("UPDATE menu_items SET soldCount = soldCount + :count WHERE itemId = :id")
    void addSoldCount(String id, int count);

    // ================= DELETE =================
    @Query("DELETE FROM menu_items WHERE itemId = :id")
    void deleteById(String id);

    @Query("DELETE FROM menu_items WHERE placeId = :placeId")
    void deleteByPlace(String placeId);
}