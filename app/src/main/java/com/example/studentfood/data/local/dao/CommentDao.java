package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.CommentEntity;

import java.util.List;

@Dao
public interface CommentDao {

    // ========================== INSERT ==========================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(CommentEntity comment);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<CommentEntity> comments);

    // ========================== BASIC GET ==========================

    @Query("""
        SELECT * FROM comments 
        WHERE commentId = :commentId 
        AND isDeleted = 0 
        LIMIT 1
    """)
    CommentEntity getById(String commentId);

    // ========================== TARGET COMMENTS ==========================
    // POST / REVIEW / COMMENT

    @Query("""
        SELECT * FROM comments 
        WHERE targetId = :targetId 
        AND targetType = :targetType 
        AND isDeleted = 0 
        ORDER BY createdAt ASC
    """)
    List<CommentEntity> getByTarget(String targetId, String targetType);

    @Query("""
        SELECT * FROM comments 
        WHERE targetId = :targetId 
        AND targetType = :targetType 
        AND isDeleted = 0 
        ORDER BY createdAt ASC
        LIMIT :limit OFFSET :offset
    """)
    List<CommentEntity> getByTargetPaging(String targetId, String targetType, int limit, int offset);

    // ========================== ROOT COMMENTS (THREAD START) ==========================

    @Query("""
        SELECT * FROM comments 
        WHERE targetId = :targetId 
        AND targetType = :targetType 
        AND parentId IS NULL 
        AND isDeleted = 0 
        ORDER BY createdAt DESC
        LIMIT :limit OFFSET :offset
    """)
    List<CommentEntity> getRootComments(String targetId, String targetType, int limit, int offset);

    // ========================== REPLIES ==========================

    @Query("""
        SELECT * FROM comments 
        WHERE parentId = :parentId 
        AND isDeleted = 0 
        ORDER BY createdAt ASC
    """)
    List<CommentEntity> getReplies(String parentId);

    @Query("""
        SELECT * FROM comments 
        WHERE parentId = :parentId 
        AND isDeleted = 0 
        ORDER BY createdAt ASC
        LIMIT :limit OFFSET :offset
    """)
    List<CommentEntity> getRepliesPaging(String parentId, int limit, int offset);

    // ========================== USER COMMENTS ==========================

    @Query("""
        SELECT * FROM comments 
        WHERE userId = :userId 
        AND isDeleted = 0 
        ORDER BY createdAt DESC
        LIMIT :limit OFFSET :offset
    """)
    List<CommentEntity> getByUser(String userId, int limit, int offset);

    // ========================== COUNT ==========================

    @Query("""
        SELECT COUNT(*) FROM comments 
        WHERE targetId = :targetId 
        AND targetType = :targetType 
        AND isDeleted = 0
    """)
    int countByTarget(String targetId, String targetType);

    @Query("""
        SELECT COUNT(*) FROM comments 
        WHERE parentId = :parentId 
        AND isDeleted = 0
    """)
    int countReplies(String parentId);

    // ========================== UPDATE ==========================

    @Update
    void update(CommentEntity comment);

    @Query("""
        UPDATE comments 
        SET likeCount = :likeCount 
        WHERE commentId = :commentId
    """)
    void updateLikeCount(String commentId, int likeCount);

    @Query("""
        UPDATE comments 
        SET dislikeCount = :dislikeCount 
        WHERE commentId = :commentId
    """)
    void updateDislikeCount(String commentId, int dislikeCount);

    @Query("""
        UPDATE comments 
        SET content = :content, isEdited = 1, updatedAt = :updatedAt
        WHERE commentId = :commentId
    """)
    void editComment(String commentId, String content, long updatedAt);

    // ========================== SOFT DELETE ==========================

    @Query("""
        UPDATE comments 
        SET isDeleted = 1, updatedAt = :updatedAt
        WHERE commentId = :commentId
    """)
    void softDelete(String commentId, long updatedAt);

    @Query("""
        UPDATE comments 
        SET isDeleted = 0 
        WHERE commentId = :commentId
    """)
    void restore(String commentId);

    // ========================== HARD DELETE ==========================

    @Query("DELETE FROM comments WHERE commentId = :commentId")
    void hardDelete(String commentId);

    @Query("DELETE FROM comments")
    void deleteAll();
}