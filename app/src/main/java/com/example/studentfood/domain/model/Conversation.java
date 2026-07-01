package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Model Conversation: Cuộc hội thoại (Chat 1-1 hoặc Chat nhóm).
 */
public class Conversation implements Serializable {

    public enum ConversationType {
        DIRECT, GROUP
    }

    private String conversationId;
    private ConversationType type; 
    private long createdAt;
    private long updatedAt;

    public Conversation() {
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
        this.type = ConversationType.DIRECT;
    }

    public String getConversationId() { return conversationId; }
    public void setConversationId(String conversationId) { this.conversationId = conversationId; }

    public ConversationType getType() { return type; }
    public void setType(ConversationType type) { this.type = type; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
