package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "messages",
        foreignKeys = {
                @ForeignKey(
                        entity = ConversationEntity.class,
                        parentColumns = "conversationId",
                        childColumns = "conversationId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "senderId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"conversationId"}, name = "idx_msg_conversation_id"),
                @Index(value = {"conversationId", "createdAt"}, name = "idx_msg_conv_time"),
                @Index(value = {"senderId"}, name = "idx_msg_sender_id"),
                @Index(value = {"isRead"}, name = "idx_msg_is_read"),
                @Index(value = {"type"}, name = "idx_msg_type")
        }
)
public class MessageEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "messageId")
    private String messageId;

    @NonNull
    @ColumnInfo(name = "conversationId")
    private String conversationId;

    @NonNull
    @ColumnInfo(name = "senderId")
    private String senderId;

    @ColumnInfo(name = "content")
    private String content;

    @ColumnInfo(name = "type")
    private String type; // TEXT, IMAGE, VIDEO, FILE, AUDIO

    @ColumnInfo(name = "isRead")
    private boolean isRead;

    @ColumnInfo(name = "createdAt")
    private long createdAt;

    public MessageEntity() {}

    @NonNull
    public String getMessageId() { return messageId; }
    public void setMessageId(@NonNull String messageId) { this.messageId = messageId; }

    @NonNull
    public String getConversationId() { return conversationId; }
    public void setConversationId(@NonNull String conversationId) { this.conversationId = conversationId; }

    @NonNull
    public String getSenderId() { return senderId; }
    public void setSenderId(@NonNull String senderId) { this.senderId = senderId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
