package com.example.studentfood.domain.model;

/**
 * Model Comment: Chuẩn hóa Clean Architecture.
 */
public class Comment extends Content {

    public enum TargetType {
        POST, REVIEW, COMMENT, PLACE;
        public static TargetType fromString(String s) {
            try { return valueOf(s.toUpperCase()); } catch (Exception e) { return POST; }
        }
    }

    // ================== PERSISTENCE PROPERTIES (DB) ==================
    private String targetId;        
    private String targetType;  // POST / REVIEW / COMMENT
    private String parentId; 
    private String replyToUserId;   
    private boolean isEdited;
    
    // Caching fields
    private int likeCount;          
    private int dislikeCount;

    // ================== UI / JOINED FIELDS (RUNTIME ONLY) ==================
    private String replyToUserName; 
    private boolean isLiked;        
    private boolean isDisliked;

    public Comment() {
        super();
    }

    @Override
    public Type getContentType() {
        return Type.COMMENT;
    }

    @Override
    protected String getDeletedContentMessage() {
        return "Bình luận này đã bị xóa.";
    }

    // ================== GETTER & SETTER ==================

    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }

    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }

    public String getParentId() { return parentId; }
    public void setParentId(String parentId) { this.parentId = parentId; }

    public String getReplyToUserId() { return replyToUserId; }
    public void setReplyToUserId(String replyToUserId) { this.replyToUserId = replyToUserId; }

    public boolean isEdited() { return isEdited; }
    public void setEdited(boolean edited) { isEdited = edited; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public int getDislikeCount() { return dislikeCount; }
    public void setDislikeCount(int dislikeCount) { this.dislikeCount = dislikeCount; }

    public String getReplyToUserName() { return replyToUserName; }
    public void setReplyToUserName(String replyToUserName) { this.replyToUserName = replyToUserName; }

    public boolean isLiked() { return isLiked; }
    public void setLiked(boolean liked) { isLiked = liked; }

    public boolean isDisliked() { return isDisliked; }
    public void setDisliked(boolean disliked) { isDisliked = disliked; }

    // Alias methods
    public String getCommentId() { return getId(); }
    public void setCommentId(String id) { setId(id); }

    public long getTimestamp() { return getCreatedAt(); }
    public void setTimestamp(long timestamp) { setCreatedAt(timestamp); }

    public String getParentCommentId() { return getParentId(); }
    public void setParentCommentId(String id) { setParentId(id); }
}
