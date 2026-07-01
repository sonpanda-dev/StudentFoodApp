package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "reviews",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE // Nếu user bị xóa, review tự động bị xóa theo
                )
        },
        indices = {
                // 1. Index phức hợp đa hình: Lấy review theo quán ăn (PLACE) / món ăn (MENU) / bài viết (POST)
                @Index(value = {"targetId", "targetType"}, name = "idx_review_target"),

                // 2. Index đơn: Lấy toàn bộ review của một user cụ thể (Màn hình lịch sử review cá nhân)
                @Index(value = {"userId"}, name = "idx_review_user"),

                // 3. Index đơn: Sắp xếp review mới nhất cho dòng thời gian chung (Home Review Feed)
                @Index(value = {"timestamp"}, name = "idx_review_time"),

                // 4. Index đơn: Sắp xếp theo số sao (Ví dụ: Lọc quán có đánh giá 5 sao lên đầu)
                @Index(value = {"rating"}, name = "idx_review_rating"),

                // 5. Index phức hợp nâng cao: Tải nhanh danh sách review của 1 quán ăn theo thứ tự thời gian giảm dần
                @Index(value = {"targetId", "timestamp"}, name = "idx_review_target_time"),

                // 6. Index đơn: Lọc nhanh các review chưa bị xóa (Soft delete filter: isDeleted = 0)
                @Index(value = {"isDeleted"}, name = "idx_review_deleted")
        }
)
public class ReviewEntity {

    // ================== PRIMARY KEY ==================
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "reviewId")
    private String reviewId;

    // ================== RELATIONS ==================
    @NonNull
    @ColumnInfo(name = "userId")
    private String userId;

    @NonNull
    @ColumnInfo(name = "targetId")
    private String targetId;

    @NonNull
    @ColumnInfo(name = "targetType")
    private String targetType; // PLACE / MENU_ITEM / POST

    // ================== CONTENT ==================
    @ColumnInfo(name = "rating")
    private float rating;

    @ColumnInfo(name = "text")
    private String text;

    // ================== STATS ==================
    @ColumnInfo(name = "likeCount")
    private int likeCount = 0;

    @ColumnInfo(name = "dislikeCount")
    private int dislikeCount = 0;

    @ColumnInfo(name = "commentCount")
    private int commentCount = 0;

    // ================== FLAGS ==================
    @ColumnInfo(name = "isEdited")
    private boolean isEdited = false;

    @ColumnInfo(name = "isDeleted")
    private boolean isDeleted = false;

    // ================== TIME ==================
    @ColumnInfo(name = "timestamp")
    private long timestamp;

    @ColumnInfo(name = "updatedAt")
    private long updatedAt;

    // ================== CONSTRUCTOR ==================
    public ReviewEntity() {
        long now = System.currentTimeMillis();
        this.timestamp = now;
        this.updatedAt = now;
    }

    // ================== GETTERS / SETTERS ==================

    @NonNull
    public String getReviewId() {
        return reviewId;
    }

    public void setReviewId(@NonNull String reviewId) {
        this.reviewId = reviewId;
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

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

    public int getDislikeCount() {
        return dislikeCount;
    }

    public void setDislikeCount(int dislikeCount) {
        this.dislikeCount = dislikeCount;
    }

    public int getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(int commentCount) {
        this.commentCount = commentCount;
    }

    public boolean isEdited() {
        return isEdited;
    }

    public void setEdited(boolean edited) {
        isEdited = edited;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}