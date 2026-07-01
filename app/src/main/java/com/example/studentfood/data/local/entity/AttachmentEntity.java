package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "attachments",
        foreignKeys = {
                @ForeignKey(
                        entity = MessageEntity.class,
                        parentColumns = "messageId",
                        childColumns = "messageId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"messageId"}, name = "idx_attachment_message_id"),
                @Index(value = {"type"}, name = "idx_attachment_type"),
                @Index(value = {"messageId", "type"}, name = "idx_attachment_message_type")
        }
)
public class AttachmentEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "attachmentId")
    private String attachmentId;

    @NonNull
    @ColumnInfo(name = "messageId")
    private String messageId;

    @NonNull
    @ColumnInfo(name = "url")
    private String url;

    @NonNull
    @ColumnInfo(name = "type")
    private String type; // IMAGE, VIDEO, FILE, AUDIO

    public AttachmentEntity() {}

    @NonNull
    public String getAttachmentId() { return attachmentId; }
    public void setAttachmentId(@NonNull String attachmentId) { this.attachmentId = attachmentId; }

    @NonNull
    public String getMessageId() { return messageId; }
    public void setMessageId(@NonNull String messageId) { this.messageId = messageId; }

    @NonNull
    public String getUrl() { return url; }
    public void setUrl(@NonNull String url) { this.url = url; }

    @NonNull
    public String getType() { return type; }
    public void setType(@NonNull String type) { this.type = type; }
}
