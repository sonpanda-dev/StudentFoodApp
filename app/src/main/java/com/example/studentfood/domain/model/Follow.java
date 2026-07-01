package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Model Follow: Quan hệ theo dõi giữa người dùng.
 */
public class Follow implements Serializable {

    private String followerId;  // Người bấm theo dõi
    private String followingId; // Người được theo dõi
    private long createdAt;

    public Follow() {
        this.createdAt = System.currentTimeMillis();
    }

    public String getFollowerId() { return followerId; }
    public void setFollowerId(String followerId) { this.followerId = followerId; }

    public String getFollowingId() { return followingId; }
    public void setFollowingId(String followingId) { this.followingId = followingId; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
