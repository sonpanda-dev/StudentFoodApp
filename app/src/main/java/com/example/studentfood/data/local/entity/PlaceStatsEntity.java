package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "place_stats",
        foreignKeys = {
                @ForeignKey(
                        entity = PlaceEntity.class,
                        parentColumns = "placeId",
                        childColumns = "placeId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"viewCount"}, name = "idx_place_stats_views"),
                @Index(value = {"likeCount"}, name = "idx_place_stats_likes"),
                @Index(value = {"favoriteCount"}, name = "idx_place_stats_favorites"),
                @Index(value = {"shareCount"}, name = "idx_place_stats_shares"),
                @Index(value = {"avgRating"}, name = "idx_place_stats_rating"),
                @Index(value = {"updatedAt"}, name = "idx_place_stats_updated")
        }
)
public class PlaceStatsEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "placeId")
    private String placeId;

    @ColumnInfo(name = "viewCount")
    private int viewCount;

    @ColumnInfo(name = "likeCount")
    private int likeCount;

    @ColumnInfo(name = "favoriteCount")
    private int favoriteCount;

    @ColumnInfo(name = "shareCount")
    private int shareCount;

    @ColumnInfo(name = "totalReviews")
    private int totalReviews;

    @ColumnInfo(name = "avgRating")
    private float avgRating;

    @ColumnInfo(name = "createdAt")
    private long createdAt;

    @ColumnInfo(name = "updatedAt")
    private long updatedAt;

    public PlaceStatsEntity() {}

    @NonNull
    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(@NonNull String placeId) {
        this.placeId = placeId;
    }

    public int getViewCount() {
        return viewCount;
    }

    public void setViewCount(int viewCount) {
        this.viewCount = viewCount;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

    public int getFavoriteCount() {
        return favoriteCount;
    }

    public void setFavoriteCount(int favoriteCount) {
        this.favoriteCount = favoriteCount;
    }

    public int getShareCount() {
        return shareCount;
    }

    public void setShareCount(int shareCount) {
        this.shareCount = shareCount;
    }

    public int getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(int totalReviews) {
        this.totalReviews = totalReviews;
    }

    public float getAvgRating() {
        return avgRating;
    }

    public void setAvgRating(float avgRating) {
        this.avgRating = avgRating;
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