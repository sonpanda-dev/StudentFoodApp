package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(
        tableName = "conversation_members",
        primaryKeys = {"conversationId", "userId"},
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
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"userId"}, name = "idx_conv_member_user"),
                @Index(value = {"role"}, name = "idx_conv_member_role"),
                @Index(value = {"conversationId", "role"}, name = "idx_conv_member_conv_role"),
                @Index(value = {"joinedAt"}, name = "idx_conv_member_joined")
        }
)
public class ConversationMemberEntity {

    @NonNull
    @ColumnInfo(name = "conversationId")
    private String conversationId;

    @NonNull
    @ColumnInfo(name = "userId")
    private String userId;

    @ColumnInfo(name = "role")
    private String role; // OWNER, ADMIN, MEMBER

    @ColumnInfo(name = "joinedAt")
    private long joinedAt;

    public ConversationMemberEntity() {}

    @NonNull
    public String getConversationId() { return conversationId; }
    public void setConversationId(@NonNull String conversationId) { this.conversationId = conversationId; }

    @NonNull
    public String getUserId() { return userId; }
    public void setUserId(@NonNull String userId) { this.userId = userId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public long getJoinedAt() { return joinedAt; }
    public void setJoinedAt(long joinedAt) { this.joinedAt = joinedAt; }
}
