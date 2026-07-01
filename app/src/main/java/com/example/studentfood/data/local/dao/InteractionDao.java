package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.InteractionEntity;

import java.util.List;

@Dao
public interface InteractionDao {

    // ========================== INSERT ==========================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(InteractionEntity interaction);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<InteractionEntity> list);

    // ========================== GET BY ID ==========================

    @Query("SELECT * FROM interactions WHERE interactionId = :id LIMIT 1")
    InteractionEntity getById(String id);

    // ========================== USER INTERACTIONS ==========================

    @Query("""
        SELECT * FROM interactions
        WHERE userId = :userId
        ORDER BY createdAt DESC
    """)
    List<InteractionEntity> getByUser(String userId);

    @Query("""
        SELECT * FROM interactions
        WHERE userId = :userId
        AND refType = :refType
        ORDER BY createdAt DESC
    """)
    List<InteractionEntity> getByUserAndType(String userId, String refType);

    // ========================== CHECK USER INTERACTION ==========================

    @Query("""
        SELECT * FROM interactions
        WHERE userId = :userId
        AND refId = :refId
        AND refType = :refType
        AND interactionType = :interactionType
        LIMIT 1
    """)
    InteractionEntity getUserInteraction(
            String userId,
            String refId,
            String refType,
            String interactionType
    );

    @Query("""
        SELECT COUNT(*) FROM interactions
        WHERE userId = :userId
        AND refId = :refId
        AND refType = :refType
        AND interactionType = :interactionType
    """)
    int checkExists(
            String userId,
            String refId,
            String refType,
            String interactionType
    );

    // ========================== COUNT BY TARGET ==========================

    @Query("""
        SELECT COUNT(*) FROM interactions
        WHERE refId = :refId
        AND refType = :refType
        AND interactionType = :interactionType
    """)
    int countByTarget(String refId, String refType, String interactionType);

    @Query("""
        SELECT COUNT(*) FROM interactions
        WHERE refId = :refId
        AND refType = :refType
    """)
    int countAllByTarget(String refId, String refType);

    // ========================== TYPE STATS ==========================

    @Query("""
        SELECT COUNT(*) FROM interactions
        WHERE interactionType = :type
    """)
    int countByType(String type);

    // ========================== DELETE ==========================

    @Query("""
        DELETE FROM interactions
        WHERE interactionId = :id
    """)
    void deleteById(String id);

    @Query("""
        DELETE FROM interactions
        WHERE userId = :userId
        AND refId = :refId
        AND refType = :refType
        AND interactionType = :interactionType
    """)
    void deleteInteraction(
            String userId,
            String refId,
            String refType,
            String interactionType
    );

    @Query("DELETE FROM interactions")
    void deleteAll();

    // ========================== UPDATE ==========================

    @Update
    void update(InteractionEntity interaction);

    @Query("""
        UPDATE interactions
        SET updatedAt = :updatedAt
        WHERE interactionId = :id
    """)
    void updateTime(String id, long updatedAt);

    // ========================== TOGGLE LOGIC SUPPORT ==========================

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM interactions
            WHERE userId = :userId
            AND refId = :refId
            AND refType = :refType
            AND interactionType = :interactionType
        )
    """)
    boolean isInteracted(
            String userId,
            String refId,
            String refType,
            String interactionType
    );
}