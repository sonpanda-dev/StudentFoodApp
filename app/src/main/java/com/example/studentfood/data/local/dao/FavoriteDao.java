package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.studentfood.data.local.entity.FavoriteEntity;

import java.util.List;

@Dao
public interface FavoriteDao {

    // ================= INSERT / DELETE =================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(FavoriteEntity favorite);

    @Query("DELETE FROM favorites WHERE favoriteId = :favoriteId")
    void deleteById(String favoriteId);

    @Query("DELETE FROM favorites WHERE userId = :userId AND targetId = :targetId AND targetType = :targetType")
    void deleteToggle(String userId, String targetId, String targetType);

    // ================= CHECK =================

    @Query("SELECT COUNT(*) > 0 FROM favorites WHERE userId = :userId AND targetId = :targetId AND targetType = :targetType")
    boolean isFavorited(String userId, String targetId, String targetType);

    // ================= GET LIST =================

    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY createdAt DESC")
    List<FavoriteEntity> getFavoritesByUser(String userId);

    @Query("SELECT * FROM favorites WHERE userId = :userId AND targetType = :targetType ORDER BY createdAt DESC")
    List<FavoriteEntity> getFavoritesByType(String userId, String targetType);

    // ================= COUNT =================

    @Query("SELECT COUNT(*) FROM favorites WHERE targetId = :targetId AND targetType = :targetType")
    int countByTarget(String targetId, String targetType);

    @Query("SELECT COUNT(*) FROM favorites WHERE userId = :userId")
    int countByUser(String userId);

    // ================= BULK =================

    @Query("DELETE FROM favorites WHERE userId = :userId")
    void clearUserFavorites(String userId);
}