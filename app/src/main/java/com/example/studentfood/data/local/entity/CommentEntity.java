package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
@Entity(
        tableName = "comments",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE // Nếu user bị xóa, comment tự động xóa theo
                )
        },
        indices = {
                // 1. Lấy comment theo user (Xem lịch sử bình luận trên trang cá nhân)
                @Index(value = {"userId"}, name = "idx_comment_user"),

                // 2. Index phức hợp đa hình: Lấy comment theo Bài viết (POST) hoặc Đánh giá (REVIEW)
                @Index(value = {"targetId", "targetType"}, name = "idx_comment_target"),

                // 3. Lấy các reply con dựa theo bình luận cha parentId
                @Index(value = {"parentId"}, name = "idx_comment_parent"),

                // 4. Sắp xếp comment mới nhất lên đầu (Dành cho dòng thời gian realtime)
                @Index(value = {"createdAt"}, name = "idx_comment_time"),

                // 5. Index phức hợp nâng cao: Tối ưu load cây thư mục bình luận (Parent + Thời gian tạo)
                @Index(value = {"parentId", "createdAt"}, name = "idx_comment_parent_time")
        }
)
public class CommentEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "commentId")
    private String commentId;

    @NonNull
    @ColumnInfo(name = "userId")
    private String userId;

    @NonNull
    @ColumnInfo(name = "targetId")
    private String targetId;

    @NonNull
    @ColumnInfo(name = "targetType")
    private String targetType; // POST / REVIEW / COMMENT

    @NonNull
    @ColumnInfo(name = "content")
    private String content;

    @ColumnInfo(name = "parentId")
    private String parentId;

    @ColumnInfo(name = "replyToUserId")
    private String replyToUserId;

    @ColumnInfo(name = "likeCount")
    private int likeCount;

    @ColumnInfo(name = "dislikeCount")
    private int dislikeCount;

    @ColumnInfo(name = "isEdited")
    private boolean isEdited;

    @ColumnInfo(name = "isDeleted")
    private boolean isDeleted;

    @ColumnInfo(name = "createdAt")
    private long createdAt;

    @ColumnInfo(name = "updatedAt")
    private long updatedAt;

    public CommentEntity() {}

    // ================= GETTERS / SETTERS =================

    @NonNull
    public String getCommentId() {
        return commentId;
    }

    public void setCommentId(@NonNull String commentId) {
        this.commentId = commentId;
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

    @NonNull
    public String getContent() {
        return content;
    }

    public void setContent(@NonNull String content) {
        this.content = content;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public String getReplyToUserId() {
        return replyToUserId;
    }

    public void setReplyToUserId(String replyToUserId) {
        this.replyToUserId = replyToUserId;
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