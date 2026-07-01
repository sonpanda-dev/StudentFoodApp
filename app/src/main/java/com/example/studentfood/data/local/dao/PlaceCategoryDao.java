package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.studentfood.data.local.entity.PlaceCategoryEntity;

import java.util.List;

@Dao
public interface PlaceCategoryDao {

    // ================= INSERT =================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(PlaceCategoryEntity entity);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<PlaceCategoryEntity> list);

    // ================= QUERY =================

    @Query("SELECT * FROM place_categories WHERE placeId = :placeId")
    List<PlaceCategoryEntity> getCategoriesByPlace(String placeId);

    @Query("SELECT * FROM place_categories WHERE categoryId = :categoryId")
    List<PlaceCategoryEntity> getPlacesByCategory(String categoryId);

    @Query("DELETE FROM place_categories WHERE placeId = :placeId")
    void deleteByPlace(String placeId);

    @Query("DELETE FROM place_categories WHERE categoryId = :categoryId")
    void deleteByCategory(String categoryId);

    @Query("DELETE FROM place_categories")
    void deleteAll();
}