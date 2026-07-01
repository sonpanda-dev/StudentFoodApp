package com.example.studentfood.domain.model;

import java.util.Objects;

public class Post extends Content {

    private String location;   // Tên địa điểm hiển thị
    private String locationId; // Khóa ngoại từ DB
    private String placeId;    // Khóa ngoại từ DB

    private int likeCount;
    private int dislikeCount;
    private int commentCount;
    private int shareCount;
    private boolean isEdited;
    private boolean isLiked;

    public Post() {
        super();
    }

    @Override
    public Type getContentType() {
        return Type.POST;
    }

    @Override
    protected String getDeletedContentMessage() {
        return "Bài viết này không còn tồn tại.";
    }

    // Getters & Setters
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getLocationId() { return locationId; }
    public void setLocationId(String locationId) { this.locationId = locationId; }

    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public int getDislikeCount() { return dislikeCount; }
    public void setDislikeCount(int dislikeCount) { this.dislikeCount = dislikeCount; }

    public int getCommentCount() { return commentCount; }
    public void setCommentCount(int commentCount) { this.commentCount = commentCount; }

    public int getShareCount() { return shareCount; }
    public void setShareCount(int shareCount) { this.shareCount = shareCount; }

    public boolean isEdited() { return isEdited; }
    public void setEdited(boolean edited) { isEdited = edited; }

    public boolean isLiked() { return isLiked; }
    public void setLiked(boolean liked) { isLiked = liked; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Post)) return false;
        Post post = (Post) o;
        return Objects.equals(id, post.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // Alias methods for compatibility
    public String getPostId() { return getId(); }
    public void setPostId(String id) { setId(id); }

    public long getTimestamp() { return getCreatedAt(); }
    public void setTimestamp(long timestamp) { setCreatedAt(timestamp); }

    private float rating;
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public void toggleLike() {
        this.isLiked = !this.isLiked;
        if (this.isLiked) this.likeCount++;
        else this.likeCount--;
    }

    public void toggleShare() {
        this.shareCount++;
    }

    private String videoUrl;
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
}
