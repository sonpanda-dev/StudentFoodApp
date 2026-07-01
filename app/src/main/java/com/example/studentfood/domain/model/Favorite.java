package com.example.studentfood.domain.model;

import java.io.Serializable;

public class Favorite implements Serializable {

    public enum TargetType {
        PLACE, ITEM_FOOD, POST;
        public static TargetType fromString(String val) {
            try { return TargetType.valueOf(val); } catch (Exception e) { return PLACE; }
        }
    }

    private String favoriteId;
    private String userId;
    private String targetId;
    private TargetType targetType;
    private boolean isSynced;
    private long createdAt;

    public Favorite() {
        this.createdAt = System.currentTimeMillis();
        this.targetType = TargetType.PLACE;
        this.isSynced = false;
    }

    public String getFavoriteId() { return favoriteId; }
    public void setFavoriteId(String favoriteId) { this.favoriteId = favoriteId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }

    public TargetType getTargetType() { return targetType; }
    public void setTargetType(TargetType targetType) { this.targetType = targetType; }
    public String getTargetTypeString() { return targetType != null ? targetType.name() : TargetType.PLACE.name(); }

    public boolean isSynced() { return isSynced; }
    public void setSynced(boolean synced) { isSynced = synced; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
