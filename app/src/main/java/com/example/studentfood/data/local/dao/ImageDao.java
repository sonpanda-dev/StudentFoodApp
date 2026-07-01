package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.ImageEntity;

import java.util.List;

@Dao
public interface ImageDao {

    // ================= INSERT =================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ImageEntity image);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ImageEntity> images);

    // ================= READ =================

    @Query("SELECT * FROM images")
    List<ImageEntity> getAll();

    @Query("SELECT * FROM images WHERE imageId = :imageId LIMIT 1")
    ImageEntity getById(String imageId);

    @Query("SELECT * FROM images WHERE refId = :refId AND refType = :refType ORDER BY sortOrder ASC")
    List<ImageEntity> getByRefId(String refId, String refType);

    @Query("SELECT * FROM images WHERE refId = :refId AND refType = :refType AND isPrimary = 1 LIMIT 1")
    ImageEntity getPrimaryImage(String refId, String refType);

    @Query("SELECT * FROM images WHERE refType = :refType")
    List<ImageEntity> getByRefType(String refType);

    @Query("SELECT COUNT(*) FROM images WHERE refId = :refId AND refType = :refType")
    int countByRef(String refId, String refType);

    @Query("SELECT EXISTS(SELECT 1 FROM images WHERE refId = :refId AND refType = :refType)")
    boolean existsByRef(String refId, String refType);

    // ================= UPDATE =================

    @Update
    void update(ImageEntity image);

    @Query("UPDATE images SET isPrimary = :isPrimary WHERE imageId = :imageId")
    void updatePrimary(String imageId, boolean isPrimary);

    @Query("UPDATE images SET sortOrder = :sortOrder WHERE imageId = :imageId")
    void updateSortOrder(String imageId, int sortOrder);

    @Query("UPDATE images SET isActive = :isActive WHERE imageId = :imageId")
    void updateStatus(String imageId, int isActive);

    // ================= DELETE =================

    @Delete
    void delete(ImageEntity image);

    @Query("DELETE FROM images WHERE imageId = :imageId")
    void deleteById(String imageId);

    @Query("DELETE FROM images WHERE refId = :refId AND refType = :refType")
    void deleteByRef(String refId, String refType);

    @Query("DELETE FROM images")
    void deleteAll();
}