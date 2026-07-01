package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "interactions",
        indices = {
                @Index(value = {"userId"}),
                @Index(value = {"refId", "refType"}),
                @Index(value = {"interactionType"})
        }
)
public class InteractionEntity {

    // ================== PRIMARY KEY ==================
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "interactionId")
    private String interactionId;

    // ================== RELATIONS ==================
    @NonNull
    @ColumnInfo(name = "userId")
    private String userId;

    @NonNull
    @ColumnInfo(name = "refId")
    private String refId;

    // ================== ENUM STORED AS STRING ==================
    @NonNull
    @ColumnInfo(name = "refType")
    private String refType; // PLACE, POST, REVIEW, COMMENT

    @NonNull
    @ColumnInfo(name = "interactionType")
    private String interactionType; // LIKE, DISLIKE, SHARE, VIEW, SAVE

    // ================== TIME ==================
    @ColumnInfo(name = "createdAt")
    private long createdAt;

    @ColumnInfo(name = "updatedAt")
    private long updatedAt;

    // ================== CONSTRUCTOR ==================
    public InteractionEntity() {
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
    }

    // ================== GETTER / SETTER ==================

    @NonNull
    public String getInteractionId() {
        return interactionId;
    }

    public void setInteractionId(@NonNull String interactionId) {
        this.interactionId = interactionId;
    }

    @NonNull
    public String getUserId() {
        return userId;
    }

    public void setUserId(@NonNull String userId) {
        this.userId = userId;
    }

    @NonNull
    public String getRefId() {
        return refId;
    }

    public void setRefId(@NonNull String refId) {
        this.refId = refId;
    }

    @NonNull
    public String getRefType() {
        return refType;
    }

    public void setRefType(@NonNull String refType) {
        this.refType = refType;
    }

    @NonNull
    public String getInteractionType() {
        return interactionType;
    }

    public void setInteractionType(@NonNull String interactionType) {
        this.interactionType = interactionType;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}