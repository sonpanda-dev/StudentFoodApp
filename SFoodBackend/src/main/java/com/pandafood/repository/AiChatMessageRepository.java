package com.pandafood.repository;

import com.pandafood.entity.AiChatMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiChatMessageRepository extends JpaRepository<AiChatMessage, String> {

    List<AiChatMessage> findByUserUserIdOrderByCreatedAtAsc(String userId);

    List<AiChatMessage> findByUserUserIdAndSessionIdOrderByCreatedAtAsc(String userId, String sessionId);

    List<AiChatMessage> findByUserUserIdAndSessionIdOrderByCreatedAtDesc(String userId, String sessionId, Pageable pageable);

    Optional<AiChatMessage> findTopByUserUserIdOrderByCreatedAtDesc(String userId);

    void deleteByUserUserId(String userId);
}
