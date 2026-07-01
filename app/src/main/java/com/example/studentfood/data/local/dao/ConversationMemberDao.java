package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.ConversationMemberEntity;

import java.util.List;

@Dao
public interface ConversationMemberDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ConversationMemberEntity member);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ConversationMemberEntity> members);

    @Query("SELECT * FROM conversation_members WHERE conversationId = :conversationId AND userId = :userId LIMIT 1")
    ConversationMemberEntity getMember(String conversationId, String userId);

    @Query("SELECT * FROM conversation_members WHERE conversationId = :conversationId ORDER BY joinedAt ASC")
    List<ConversationMemberEntity> getMembersByConversation(String conversationId);

    @Query("SELECT * FROM conversation_members WHERE userId = :userId")
    List<ConversationMemberEntity> getConversationsByUser(String userId);

    @Query("SELECT * FROM conversation_members WHERE conversationId = :conversationId AND role = :role")
    List<ConversationMemberEntity> getMembersByRole(String conversationId, String role);

    @Update
    void update(ConversationMemberEntity member);

    @Query("DELETE FROM conversation_members WHERE conversationId = :conversationId AND userId = :userId")
    void removeMember(String conversationId, String userId);

    @Query("DELETE FROM conversation_members WHERE conversationId = :conversationId")
    void removeAllMembers(String conversationId);

    @Query("SELECT COUNT(*) FROM conversation_members WHERE conversationId = :conversationId")
    int getMemberCount(String conversationId);
}
