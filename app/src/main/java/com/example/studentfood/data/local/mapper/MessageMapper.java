package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.MessageEntity;
import com.example.studentfood.domain.model.Message;

public class MessageMapper {

    public static Message toDomain(MessageEntity e) {
        if (e == null) return null;

        Message m = new Message();
        m.setMessageId(e.getMessageId());
        m.setConversationId(e.getConversationId());
        m.setSenderId(e.getSenderId());
        m.setContent(e.getContent());
        
        // String -> Enum
        if (e.getType() != null) {
            try {
                m.setType(Message.MessageType.valueOf(e.getType()));
            } catch (IllegalArgumentException ex) {
                m.setType(Message.MessageType.TEXT);
            }
        }

        m.setRead(e.isRead());
        m.setCreatedAt(e.getCreatedAt());

        return m;
    }

    public static MessageEntity toEntity(Message m) {
        if (m == null) return null;

        MessageEntity e = new MessageEntity();
        e.setMessageId(m.getMessageId());
        e.setConversationId(m.getConversationId());
        e.setSenderId(m.getSenderId());
        e.setContent(m.getContent());
        
        // Enum -> String
        if (m.getType() != null) {
            e.setType(m.getType().name());
        }

        e.setRead(m.isRead());
        e.setCreatedAt(m.getCreatedAt());

        return e;
    }
}
