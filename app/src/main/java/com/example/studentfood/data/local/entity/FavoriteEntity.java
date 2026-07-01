package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "favorites",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"userId"}),
                @Index(value = {"userId", "targetId", "targetType"}, unique = true)
        }
)
public class FavoriteEntity {

    @PrimaryKey
    @NonNull
    private String favoriteId;

    @NonNull
    private String userId;

    @NonNull
    private String targetId;

    @NonNull
    private String targetType; // PLACE, ITEM_FOOD, POST

    private boolean isSynced;

    private long createdAt;

    public FavoriteEntity() {
    }

    // ================= GETTERS / SETTERS =================

    @NonNull
    public String getFavoriteId() {
        return favoriteId;
    }

    public void setFavoriteId(@NonNull String favoriteId) {
        this.favoriteId = favoriteId;
    }

    @NonNull
    public String getUserId() {
        return userId;
    }

    public void setUserId(@NonNull String userId) {
        this.userId = userId;
    }

    @NonNull
    public String getTargetId() {
        return targetId;
    }

    public void setTargetId(@NonNull String targetId) {
        this.targetId = targetId;
    }

    @NonNull
    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(@NonNull String targetType) {
        this.targetType = targetType;
    }

    public boolean isSynced() {
        return isSynced;
    }

    public void setSynced(boolean synced) {
        isSynced = synced;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}