package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "posts",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE // Nếu tài khoản user bị xóa, các bài viết của họ cũng tự động xóa theo
                ),
                @ForeignKey(
                        entity = PlaceEntity.class,
                        parentColumns = "placeId",
                        childColumns = "placeId",
                        onDelete = ForeignKey.SET_NULL // Nếu quán ăn bị xóa, bài viết vẫn giữ lại nhưng trường placeId chuyển về NULL
                ),
                @ForeignKey(
                        entity = LocationEntity.class,
                        parentColumns = "locationId",
                        childColumns = "locationId",
                        onDelete = ForeignKey.SET_NULL // Nếu khu vực bị xóa, bài viết vẫn giữ lại và locationId chuyển về NULL
                )
        },
        indices = {
                // 1. Lấy bài viết theo user (Hiển thị danh sách bài đăng ở màn hình Profile)
                @Index(value = {"userId"}, name = "idx_post_user"),

                // 2. Lọc bài viết theo quán ăn (Xem tất cả thảo luận tại trang chi tiết quán ăn)
                @Index(value = {"placeId"}, name = "idx_post_place"),

                // 3. Lọc bài viết theo khu vực / tọa độ địa lý quanh trường học
                @Index(value = {"locationId"}, name = "idx_post_location"),

                // 4. Sắp xếp bài viết mới nhất cho dòng thời gian chung (Home Feed)
                @Index(value = {"date"}, name = "idx_post_date"),

                // 5. Index phức hợp: Tối ưu bộ lọc xem các bài viết mới nhất thuộc một quán ăn cụ thể
                @Index(value = {"placeId", "date"}, name = "idx_post_place_date"),

                // 6. Index phức hợp: Tối ưu tải dòng thời gian (Timeline) của một user cụ thể theo thứ tự thời gian
                @Index(value = {"userId", "date"}, name = "idx_post_user_date")
        }
)
public class PostEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "postId")
    private String postId;

    @NonNull
    @ColumnInfo(name = "userId")
    private String userId;

    @ColumnInfo(name = "locationId")
    private String locationId;

    @ColumnInfo(name = "placeId")
    private String placeId;

    @ColumnInfo(name = "content")
    private String content;

    @ColumnInfo(name = "likeCount")
    private int likeCount;

    @ColumnInfo(name = "dislikeCount")
    private int dislikeCount;

    @ColumnInfo(name = "commentCount")
    private int commentCount;

    @ColumnInfo(name = "shareCount")
    private int shareCount;

    @ColumnInfo(name = "isEdited")
    private boolean isEdited;

    @ColumnInfo(name = "isDeleted")
    private boolean isDeleted;

    @ColumnInfo(name = "date")
    private long date;

    @ColumnInfo(name = "updatedAt")
    private long updatedAt;

    public PostEntity() {}

    // ================= GETTERS / SETTERS =================

    @NonNull
    public String getPostId() {
        return postId;
    }

    public void setPostId(@NonNull String postId) {
        this.postId = postId;
    }

    @NonNull
    public String getUserId() {
        return userId;
    }

    public void setUserId(@NonNull String userId) {
        this.userId = userId;
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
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

    public int getShareCount() {
        return shareCount;
    }

    public void setShareCount(int shareCount) {
        this.shareCount = shareCount;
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

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}