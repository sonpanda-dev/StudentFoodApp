package com.example.studentfood.domain.model;

import java.io.Serializable;
import java.util.Locale;

/**
 * Model CommunityGroup: Nhóm cộng đồng sinh viên chia sẻ về món ăn/địa điểm.
 */
public class CommunityGroup implements Serializable {

    private String groupId;
    private String userId;      // Creator / Owner của nhóm
    private String groupName;
    private boolean isActive;
    private String description;
    private String coverImageUrl;
    private int memberCount;
    private int postCount;
    private String category;
    private long createdAt;
    private long updatedAt;

    // UI state (Non-persistent)
    private boolean isJoined;

    public CommunityGroup() {
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
        this.isActive = true;
    }

    public CommunityGroup(String groupId, String groupName, String description, String coverImageUrl, int memberCount, int postCount, String category) {
        this();
        this.groupId = groupId;
        this.groupName = groupName;
        this.description = description;
        this.coverImageUrl = coverImageUrl;
        this.memberCount = memberCount;
        this.postCount = postCount;
        this.category = category;
    }

    // ================== GETTERS & SETTERS ==================

    public String getGroupId() { return groupId; }
    public void setGroupId(String groupId) { this.groupId = groupId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCoverImageUrl() { return coverImageUrl; }
    public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }

    public int getMemberCount() { return memberCount; }
    public void setMemberCount(int memberCount) { this.memberCount = memberCount; }

    public int getPostCount() { return postCount; }
    public void setPostCount(int postCount) { this.postCount = postCount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public boolean isJoined() { return isJoined; }
    public void setJoined(boolean joined) { isJoined = joined; }

    // ================== HELPER ==================

    public String getFormattedMembers() {
        if (memberCount >= 1000) return String.format(Locale.getDefault(), "%.1fK thành viên", memberCount / 1000.0);
        return memberCount + " thành viên";
    }
}
