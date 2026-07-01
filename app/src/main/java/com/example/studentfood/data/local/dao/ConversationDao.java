package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.ConversationEntity;

import java.util.List;

@Dao
public interface ConversationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ConversationEntity conversation);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ConversationEntity> conversations);

    @Query("SELECT * FROM conversations WHERE conversationId = :conversationId LIMIT 1")
    ConversationEntity getById(String conversationId);

    @Query("SELECT * FROM conversations ORDER BY updatedAt DESC")
    List<ConversationEntity> getAll();

    @Query("SELECT * FROM conversations WHERE type = :type ORDER BY updatedAt DESC")
    List<ConversationEntity> getByType(String type);

    @Update
    void update(ConversationEntity conversation);

    @Query("UPDATE conversations SET updatedAt = :updatedAt WHERE conversationId = :conversationId")
    void updateTimestamp(String conversationId, long updatedAt);

    @Query("DELETE FROM conversations WHERE conversationId = :conversationId")
    void deleteById(String conversationId);

    @Query("DELETE FROM conversations")
    void deleteAll();
}
