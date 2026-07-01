package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.example.studentfood.domain.model.Notification;

@Entity(
        tableName = "notifications",
        indices = {

                // 1. userId (quan trọng nhất)
                @Index(name = "idx_noti_user", value = "user_id"),

                // 2. user + isRead (badge unread)
                @Index(name = "idx_noti_user_read", value = {"user_id", "is_read"}),

                // 3. sort time
                @Index(name = "idx_noti_time", value = "created_at"),

                // 4. user + time (feed)
                @Index(name = "idx_noti_user_time", value = {"user_id", "created_at"}),

                // 5. filter type
                @Index(name = "idx_noti_type", value = "type"),

                // 6. filter ref type
                @Index(name = "idx_noti_ref_type", value = "ref_type"),

                // 7. action routing
                @Index(name = "idx_noti_action", value = "action_type")
        }
)
public class NotificationEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "notification_id")
    private String notificationId;

    @ColumnInfo(name = "user_id")
    private String userId;

    @ColumnInfo(name = "ref_id")
    private String refId;

    @ColumnInfo(name = "ref_type")
    private String refType;

    @ColumnInfo(name = "action_type")
    private String actionType;

    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "content")
    private String content;

    @ColumnInfo(name = "type")
    private String type;

    @ColumnInfo(name = "is_read")
    private int isRead;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    // ================= GETTERS / SETTERS =================

    @NonNull
    public String getNotificationId() { return notificationId; }
    public void setNotificationId(@NonNull String notificationId) { this.notificationId = notificationId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getRefId() { return refId; }
    public void setRefId(String refId) { this.refId = refId; }

    public String getRefType() { return refType; }
    public void setRefType(String refType) { this.refType = refType; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getIsRead() { return isRead; }
    public void setIsRead(int isRead) { this.isRead = isRead; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    // ================= MAPPERS =================

    public static NotificationEntity fromDomain(Notification n) {
        NotificationEntity e = new NotificationEntity();

        e.setNotificationId(n.getNotificationId());
        e.setUserId(n.getUserId());
        e.setRefId(n.getRefId());
        e.setRefType(n.getRefType());
        e.setActionType(n.getActionType());
        e.setTitle(n.getTitle());
        e.setContent(n.getContent());
        e.setType(n.getTypeValue());
        e.setIsRead(n.isRead() ? 1 : 0);
        e.setCreatedAt(n.getSendDate());

        return e;
    }

    public Notification toDomain() {
        Notification n = new Notification();

        n.setNotificationId(notificationId);
        n.setUserId(userId);
        n.setRefId(refId);
        n.setRefType(refType);
        n.setActionType(actionType);
        n.setTitle(title);
        n.setContent(content);
        n.setTypeFromString(type);
        n.setRead(isRead == 1);
        n.setSendDate(createdAt);

        return n;
    }
}