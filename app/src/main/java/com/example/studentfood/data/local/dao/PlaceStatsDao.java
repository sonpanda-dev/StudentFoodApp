package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.PlaceStatsEntity;

import java.util.List;

@Dao
public interface PlaceStatsDao {

    // ========================== INSERT ==========================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(PlaceStatsEntity stats);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<PlaceStatsEntity> statsList);

    // ========================== GET ==========================

    @Query("""
        SELECT * FROM place_stats
        WHERE placeId = :placeId
        LIMIT 1
    """)
    PlaceStatsEntity getByPlaceId(String placeId);

    @Query("""
        SELECT * FROM place_stats
        ORDER BY avgRating DESC
    """)
    List<PlaceStatsEntity> getTopRated();

    @Query("""
        SELECT * FROM place_stats
        ORDER BY viewCount DESC
    """)
    List<PlaceStatsEntity> getMostViewed();

    @Query("""
        SELECT * FROM place_stats
        ORDER BY likeCount DESC
    """)
    List<PlaceStatsEntity> getMostLiked();

    @Query("""
        SELECT * FROM place_stats
        ORDER BY favoriteCount DESC
    """)
    List<PlaceStatsEntity> getMostFavorited();

    @Query("""
        SELECT * FROM place_stats
        ORDER BY shareCount DESC
    """)
    List<PlaceStatsEntity> getMostShared();

    @Query("""
        SELECT * FROM place_stats
        ORDER BY totalReviews DESC
    """)
    List<PlaceStatsEntity> getMostReviewed();

    // ========================== TOP LIMIT ==========================

    @Query("""
        SELECT * FROM place_stats
        ORDER BY viewCount DESC
        LIMIT :limit
    """)
    List<PlaceStatsEntity> getTopByViews(int limit);

    @Query("""
        SELECT * FROM place_stats
        ORDER BY avgRating DESC
        LIMIT :limit
    """)
    List<PlaceStatsEntity> getTopByRating(int limit);

    // ========================== UPDATE FULL ==========================

    @Update
    void update(PlaceStatsEntity stats);

    // ========================== INCREMENT OPERATIONS ==========================

    @Query("""
        UPDATE place_stats
        SET viewCount = viewCount + 1,
            updatedAt = :updatedAt
        WHERE placeId = :placeId
    """)
    void increaseView(String placeId, long updatedAt);

    @Query("""
        UPDATE place_stats
        SET likeCount = likeCount + 1,
            updatedAt = :updatedAt
        WHERE placeId = :placeId
    """)
    void increaseLike(String placeId, long updatedAt);

    @Query("""
        UPDATE place_stats
        SET favoriteCount = favoriteCount + 1,
            updatedAt = :updatedAt
        WHERE placeId = :placeId
    """)
    void increaseFavorite(String placeId, long updatedAt);

    @Query("""
        UPDATE place_stats
        SET shareCount = shareCount + 1,
            updatedAt = :updatedAt
        WHERE placeId = :placeId
    """)
    void increaseShare(String placeId, long updatedAt);

    @Query("""
        UPDATE place_stats
        SET totalReviews = totalReviews + 1,
            updatedAt = :updatedAt
        WHERE placeId = :placeId
    """)
    void increaseReviewCount(String placeId, long updatedAt);

    // ========================== DECREMENT ==========================

    @Query("""
        UPDATE place_stats
        SET likeCount = likeCount - 1,
            updatedAt = :updatedAt
        WHERE placeId = :placeId AND likeCount > 0
    """)
    void decreaseLike(String placeId, long updatedAt);

    @Query("""
        UPDATE place_stats
        SET favoriteCount = favoriteCount - 1,
            updatedAt = :updatedAt
        WHERE placeId = :placeId AND favoriteCount > 0
    """)
    void decreaseFavorite(String placeId, long updatedAt);

    // ========================== RATING UPDATE ==========================

    @Query("""
        UPDATE place_stats
        SET avgRating = :avgRating,
            totalReviews = :totalReviews,
            updatedAt = :updatedAt
        WHERE placeId = :placeId
    """)
    void updateRating(String placeId, float avgRating, int totalReviews, long updatedAt);

    // ========================== RESET / MAINTENANCE ==========================

    @Query("""
        UPDATE place_stats
        SET viewCount = 0,
            likeCount = 0,
            favoriteCount = 0,
            shareCount = 0,
            totalReviews = 0,
            avgRating = 0,
            updatedAt = :updatedAt
        WHERE placeId = :placeId
    """)
    void resetStats(String placeId, long updatedAt);

    @Query("DELETE FROM place_stats")
    void deleteAll();
}