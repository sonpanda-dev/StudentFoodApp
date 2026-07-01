package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.MenuCategoryEntity;

import java.util.List;

@Dao
public interface MenuCategoryDao {

    // ================= INSERT =================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(MenuCategoryEntity entity);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<MenuCategoryEntity> list);

    // ================= READ =================
    @Query("SELECT * FROM menu_categories WHERE placeId = :placeId ORDER BY sortOrder ASC")
    List<MenuCategoryEntity> getByPlace(String placeId);

    @Query("SELECT * FROM menu_categories WHERE menuCategoryId = :id LIMIT 1")
    MenuCategoryEntity getById(String id);

    @Query("SELECT * FROM menu_categories WHERE isActive = 1 AND placeId = :placeId ORDER BY sortOrder ASC")
    List<MenuCategoryEntity> getActiveByPlace(String placeId);

    @Query("SELECT COUNT(*) FROM menu_categories WHERE placeId = :placeId")
    int countByPlace(String placeId);

    // ================= UPDATE =================
    @Update
    void update(MenuCategoryEntity entity);

    @Query("UPDATE menu_categories SET isActive = :isActive WHERE menuCategoryId = :id")
    void updateStatus(String id, boolean isActive);

    // ================= DELETE =================
    @Query("DELETE FROM menu_categories WHERE menuCategoryId = :id")
    void deleteById(String id);

    @Query("DELETE FROM menu_categories WHERE placeId = :placeId")
    void deleteByPlace(String placeId);
}