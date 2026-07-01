package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Model Message: Tin nhắn trong cuộc hội thoại.
 */
public class Message implements Serializable {

    public enum MessageType {
        TEXT, IMAGE, VIDEO, FILE, AUDIO
    }

    private String messageId;
    private String conversationId;
    private String senderId;
    private String content;
    private MessageType type; 
    private boolean isRead;
    private long createdAt;

    public Message() {
        this.createdAt = System.currentTimeMillis();
        this.isRead = false;
        this.type = MessageType.TEXT;
    }

    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }

    public String getConversationId() { return conversationId; }
    public void setConversationId(String conversationId) { this.conversationId = conversationId; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public MessageType getType() { return type; }
    public void setType(MessageType type) { this.type = type; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
