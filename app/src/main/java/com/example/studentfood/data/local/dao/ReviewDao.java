package com.example.studentfood.data.local.dao;

import androidx.room.*;

import com.example.studentfood.data.local.entity.ReviewEntity;

import java.util.List;

@Dao
public interface ReviewDao {

    // ================= CREATE =================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ReviewEntity review);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ReviewEntity> reviews);

    // ================= READ =================
    @Query("SELECT * FROM reviews WHERE isDeleted = 0")
    List<ReviewEntity> getAll();

    @Query("SELECT * FROM reviews WHERE reviewId = :id LIMIT 1")
    ReviewEntity getById(String id);

    @Query("SELECT * FROM reviews " +
            "WHERE targetId = :targetId " +
            "AND targetType = :type " +
            "AND isDeleted = 0 " +
            "ORDER BY timestamp DESC")
    List<ReviewEntity> getByTarget(String targetId, String type);

    @Query("SELECT * FROM reviews WHERE userId = :userId ORDER BY timestamp DESC")
    List<ReviewEntity> getByUser(String userId);

    @Query("SELECT * FROM reviews ORDER BY rating DESC")
    List<ReviewEntity> getTopRated();

    @Query("SELECT * FROM reviews ORDER BY timestamp DESC")
    List<ReviewEntity> getNewest();

    @Query("SELECT COUNT(*) FROM reviews WHERE targetId = :targetId")
    int countReviewsByPlace(String targetId);

    @Query("SELECT AVG(rating) FROM reviews WHERE targetId = :targetId")
    float getAverageRatingByPlace(String targetId);

    @Query("SELECT COUNT(*) FROM reviews")
    int count();

    @Query("SELECT EXISTS(SELECT 1 FROM reviews WHERE reviewId = :id)")
    boolean exists(String id);



    // ================= UPDATE =================
    @Update
    void update(ReviewEntity review);

    @Query("UPDATE reviews SET likeCount = likeCount + 1 WHERE reviewId = :id")
    void increaseLike(String id);

    @Query("UPDATE reviews SET dislikeCount = dislikeCount + 1 WHERE reviewId = :id")
    void increaseDislike(String id);

    @Query("UPDATE reviews SET isDeleted = 1 WHERE reviewId = :id")
    void softDelete(String id);

    // ================= DELETE =================
    @Delete
    void delete(ReviewEntity review);

    @Query("DELETE FROM reviews WHERE reviewId = :id")
    void deleteById(String id);

    @Query("DELETE FROM reviews")
    void deleteAll();
}