package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Aggregated statistics for a specific place.
 * Matches TABLE_PLACE_STATS in DBHelper.
 */
public class PlaceStats implements Serializable {
    private String placeId;
    private int viewCount;
    private int likeCount;
    private int favoriteCount;
    private int shareCount;
    private int totalReviews;
    private float avgRating;
    private long createdAt;
    private long updatedAt;

    public PlaceStats() {
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }

    public int getViewCount() { return viewCount; }
    public void setViewCount(int viewCount) { this.viewCount = viewCount; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public int getFavoriteCount() { return favoriteCount; }
    public void setFavoriteCount(int favoriteCount) { this.favoriteCount = favoriteCount; }

    public int getShareCount() { return shareCount; }
    public void setShareCount(int shareCount) { this.shareCount = shareCount; }

    public int getTotalReviews() { return totalReviews; }
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }

    public float getAvgRating() { return avgRating; }
    public void setAvgRating(float avgRating) { this.avgRating = avgRating; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public static PlaceStats empty(String placeId) {
        PlaceStats stats = new PlaceStats();
        stats.setPlaceId(placeId);
        return stats;
    }
}
