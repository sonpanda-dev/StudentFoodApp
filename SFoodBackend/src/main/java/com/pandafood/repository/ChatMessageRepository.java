package com.pandafood.repository;

import com.pandafood.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, String> {

    Page<ChatMessage> findByConversationIdOrderByCreatedAtDesc(String conversationId, Pageable pageable);

    Page<ChatMessage> findByConversationIdOrderByCreatedAtAsc(String conversationId, Pageable pageable);

    List<ChatMessage> findByConversationIdOrderByCreatedAtAsc(String conversationId);

    Optional<ChatMessage> findFirstByConversationIdOrderByCreatedAtDesc(String conversationId);

    long countByConversationIdAndReceiverIdAndReadFalse(String conversationId, String receiverId);

    long countByReceiverIdAndReadFalse(String receiverId);

    @Modifying
    @Query("UPDATE ChatMessage m SET m.read = true WHERE m.conversationId = :conversationId AND m.receiverId = :receiverId AND m.read = false")
    int markConversationAsRead(@Param("conversationId") String conversationId, @Param("receiverId") String receiverId);

    @Query("SELECT DISTINCT m.conversationId FROM ChatMessage m WHERE m.senderId = :userId OR m.receiverId = :userId")
    List<String> findDistinctConversationIdsByUserId(@Param("userId") String userId);
}
