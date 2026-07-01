package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.PostEntity;

import java.util.List;

@Dao
public interface PostDao {

    // ========================== INSERT ==========================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(PostEntity post);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<PostEntity> posts);

    // ========================== BASIC READ ==========================

    @Query("SELECT * FROM posts WHERE postId = :postId AND isDeleted = 0 LIMIT 1")
    PostEntity getById(String postId);

    @Query("SELECT * FROM posts WHERE isDeleted = 0 ORDER BY date DESC")
    List<PostEntity> getAll();

    // ========================== FEED QUERIES ==========================

    // 1. Home feed (newest)
    @Query("""
        SELECT * FROM posts 
        WHERE isDeleted = 0 
        ORDER BY date DESC
        LIMIT :limit OFFSET :offset
    """)
    List<PostEntity> getHomeFeed(int limit, int offset);

    // 2. Feed theo user (profile)
    @Query("""
        SELECT * FROM posts 
        WHERE userId = :userId AND isDeleted = 0
        ORDER BY date DESC
    """)
    List<PostEntity> getByUser(String userId);

    @Query("""
        SELECT * FROM posts 
        WHERE userId = :userId AND isDeleted = 0
        ORDER BY date DESC
        LIMIT :limit OFFSET :offset
    """)
    List<PostEntity> getByUser(String userId, int limit, int offset);

    // 3. Feed theo place (quán ăn)
    @Query("""
        SELECT * FROM posts 
        WHERE placeId = :placeId AND isDeleted = 0
        ORDER BY date DESC
        LIMIT :limit OFFSET :offset
    """)
    List<PostEntity> getByPlace(String placeId, int limit, int offset);

    // 4. Feed theo location (map / khu vực)
    @Query("""
        SELECT * FROM posts 
        WHERE locationId = :locationId AND isDeleted = 0
        ORDER BY date DESC
        LIMIT :limit OFFSET :offset
    """)
    List<PostEntity> getByLocation(String locationId, int limit, int offset);

    // ========================== TRENDING / POPULAR ==========================

    @Query("""
        SELECT * FROM posts 
        WHERE isDeleted = 0
        ORDER BY likeCount DESC, commentCount DESC, date DESC
        LIMIT :limit
    """)
    List<PostEntity> getTrending(int limit);

    @Query("""
        SELECT * FROM posts 
        WHERE isDeleted = 0 AND placeId = :placeId
        ORDER BY likeCount DESC, date DESC
        LIMIT :limit
    """)
    List<PostEntity> getTrendingByPlace(String placeId, int limit);

    // ========================== SEARCH ==========================

    @Query("""
        SELECT * FROM posts 
        WHERE isDeleted = 0 
        AND content LIKE '%' || :keyword || '%'
        ORDER BY date DESC
        LIMIT :limit OFFSET :offset
    """)
    List<PostEntity> searchPosts(String keyword, int limit, int offset);

    // ========================== UPDATE ==========================

    @Update
    void update(PostEntity post);

    @Query("""
        UPDATE posts 
        SET likeCount = :likeCount 
        WHERE postId = :postId
    """)
    void updateLikeCount(String postId, int likeCount);

    @Query("""
        UPDATE posts 
        SET commentCount = :commentCount 
        WHERE postId = :postId
    """)
    void updateCommentCount(String postId, int commentCount);

    @Query("""
        UPDATE posts 
        SET shareCount = :shareCount 
        WHERE postId = :postId
    """)
    void updateShareCount(String postId, int shareCount);

    @Query("""
        UPDATE posts 
        SET isEdited = 1, content = :content, updatedAt = :updatedAt
        WHERE postId = :postId
    """)
    void editPost(String postId, String content, long updatedAt);

    // ========================== SOFT DELETE ==========================

    @Query("""
        UPDATE posts 
        SET isDeleted = 1, updatedAt = :updatedAt
        WHERE postId = :postId
    """)
    void softDelete(String postId, long updatedAt);

    @Query("""
        UPDATE posts 
        SET isDeleted = 0 
        WHERE postId = :postId
    """)
    void restore(String postId);

    // ========================== DELETE ==========================

    @Query("DELETE FROM posts WHERE postId = :postId")
    void hardDelete(String postId);

    @Query("DELETE FROM posts")
    void deleteAll();

    // ========================== STATS ==========================

    @Query("SELECT COUNT(*) FROM posts WHERE userId = :userId AND isDeleted = 0")
    int countByUser(String userId);

    @Query("SELECT COUNT(*) FROM posts WHERE isDeleted = 0")
    int countAll();
}