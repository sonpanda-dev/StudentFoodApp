package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.MessageEntity;

import java.util.List;

@Dao
public interface MessageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(MessageEntity message);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<MessageEntity> messages);

    @Query("SELECT * FROM messages WHERE messageId = :messageId LIMIT 1")
    MessageEntity getById(String messageId);

    // 1. Lấy danh sách tin nhắn theo conversation (QUAN TRỌNG NHẤT - CHAT SCREEN)
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY createdAt ASC")
    androidx.lifecycle.LiveData<List<MessageEntity>> getByConversationId(String conversationId);

    // 2. Load tin nhắn theo thời gian (phân trang)
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    List<MessageEntity> getByConversationWithPagination(String conversationId, int limit, int offset);

    // 3. Lọc tin nhắn theo sender
    @Query("SELECT * FROM messages WHERE senderId = :senderId")
    List<MessageEntity> getBySenderId(String senderId);

    // 4. Lọc theo trạng thái read/unread
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId AND isRead = 0")
    List<MessageEntity> getUnreadMessages(String conversationId);

    @Query("SELECT COUNT(*) FROM messages WHERE conversationId = :conversationId AND isRead = 0 AND senderId != :currentUserId")
    int getUnreadCount(String conversationId, String currentUserId);

    // 5. Lọc theo type (IMAGE / VIDEO / v.v.)
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId AND type = :type")
    List<MessageEntity> getMessagesByType(String conversationId, String type);

    @Update
    void update(MessageEntity message);

    @Query("UPDATE messages SET isRead = 1 WHERE conversationId = :conversationId AND senderId != :currentUserId")
    void markAsRead(String conversationId, String currentUserId);

    @Query("DELETE FROM messages WHERE messageId = :messageId")
    void deleteById(String messageId);

    @Query("DELETE FROM messages WHERE conversationId = :conversationId")
    void deleteByConversationId(String conversationId);
}
