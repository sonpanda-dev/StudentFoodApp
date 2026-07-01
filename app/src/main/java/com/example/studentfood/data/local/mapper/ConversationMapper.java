package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.ConversationEntity;
import com.example.studentfood.domain.model.Conversation;

public class ConversationMapper {

    public static Conversation toDomain(ConversationEntity e) {
        if (e == null) return null;

        Conversation c = new Conversation();
        c.setConversationId(e.getConversationId());
        
        // Chuyển String -> Enum
        if (e.getType() != null) {
            try {
                c.setType(Conversation.ConversationType.valueOf(e.getType()));
            } catch (IllegalArgumentException ex) {
                c.setType(Conversation.ConversationType.DIRECT);
            }
        }

        c.setCreatedAt(e.getCreatedAt());
        c.setUpdatedAt(e.getUpdatedAt());

        return c;
    }

    public static ConversationEntity toEntity(Conversation c) {
        if (c == null) return null;

        ConversationEntity e = new ConversationEntity();
        e.setConversationId(c.getConversationId());
        
        // Chuyển Enum -> String
        if (c.getType() != null) {
            e.setType(c.getType().name());
        }

        e.setCreatedAt(c.getCreatedAt());
        e.setUpdatedAt(c.getUpdatedAt());

        return e;
    }
}
