package com.example.studentfood.domain.model;

import java.util.ArrayList;
import java.util.List;

public class Review extends Content {

    public enum TargetType {
        PLACE, MENU_ITEM, POST;
        public static TargetType fromString(String val) {
            try { return TargetType.valueOf(val); } catch (Exception e) { return PLACE; }
        }
    }

    private String targetId;
    private TargetType targetType;
    private float rating;
    private boolean isEdited;
    private int likeCount;
    private int dislikeCount;
    private int commentCount;

    private boolean isLiked;
    private boolean isDisliked;
    private String ownerReply;
    private long replyTimestamp;
    private List<Comment> topComments = new ArrayList<>();

    public Review() {
        super();
        this.targetType = TargetType.PLACE;
    }

    @Override public Type getContentType() { return Type.REVIEW; }
    @Override protected String getDeletedContentMessage() { return "Đánh giá này đã bị xóa."; }

    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }
    
    public TargetType getTargetType() { return targetType; }
    public void setTargetType(TargetType targetType) { this.targetType = targetType; }
    public String getTargetTypeString() { return targetType != null ? targetType.name() : TargetType.PLACE.name(); }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
    public boolean isEdited() { return isEdited; }
    public void setEdited(boolean edited) { isEdited = edited; }
    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }
    public int getDislikeCount() { return dislikeCount; }
    public void setDislikeCount(int dislikeCount) { this.dislikeCount = dislikeCount; }
    public int getCommentCount() { return commentCount; }
    public void setCommentCount(int commentCount) { this.commentCount = commentCount; }
    public boolean isLiked() { return isLiked; }
    public void setLiked(boolean liked) { isLiked = liked; }
    public boolean isDisliked() { return isDisliked; }
    public void setDisliked(boolean disliked) { isDisliked = disliked; }
    public String getOwnerReply() { return ownerReply; }
    public void setOwnerReply(String ownerReply) { this.ownerReply = ownerReply; }
    public long getReplyTimestamp() { return replyTimestamp; }
    public void setReplyTimestamp(long replyTimestamp) { this.replyTimestamp = replyTimestamp; }
    public List<Comment> getTopComments() { return topComments; }
    public void setTopComments(List<Comment> topComments) { this.topComments = topComments; }

    // Alias methods for compatibility with legacy code
    public String getReviewId() { return getId(); }
    public void setReviewId(String id) { setId(id); }

    public String getRestaurantId() { return getTargetId(); }
    public void setRestaurantId(String id) { setTargetId(id); }

    public String getReviewText() { return getContent(); }
    public void setReviewText(String text) { setContent(text); }

    public long getTimestamp() { return getCreatedAt(); }
    public void setTimestamp(long timestamp) { setCreatedAt(timestamp); }

    private String tag;
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public void toggleLike() {
        this.isLiked = !this.isLiked;
        if (this.isLiked) {
            this.likeCount++;
            if (this.isDisliked) {
                this.isDisliked = false;
                this.dislikeCount--;
            }
        } else {
            this.likeCount--;
        }
    }

    public void toggleDislike() {
        this.isDisliked = !this.isDisliked;
        if (this.isDisliked) {
            this.dislikeCount++;
            if (this.isLiked) {
                this.isLiked = false;
                this.likeCount--;
            }
        } else {
            this.dislikeCount--;
        }
    }
}
