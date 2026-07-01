package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Model GroupMember: Quan hệ giữa người dùng và nhóm cộng đồng.
 */
public class GroupMember implements Serializable {

    // ================== ENUMS ==================
    public enum Role {
        OWNER, MODERATOR, MEMBER;
        public static Role fromString(String value) {
            try { return Role.valueOf(value); } catch (Exception e) { return MEMBER; }
        }
    }

    public enum Status {
        ACTIVE, LEFT, BANNED, PENDING;
        public static Status fromString(String value) {
            try { return Status.valueOf(value); } catch (Exception e) { return ACTIVE; }
        }
    }

    // ================== PROPERTIES ==================
    private String groupId;
    private String userId;
    private Role role;     
    private Status status;   
    private long joinedAt;
    private long updatedAt;

    public GroupMember() {
        long now = System.currentTimeMillis();
        this.joinedAt = now;
        this.updatedAt = now;
        this.status = Status.ACTIVE;
        this.role = Role.MEMBER;
    }

    // ================== GETTERS & SETTERS ==================
    public String getGroupId() { return groupId; }
    public void setGroupId(String groupId) { this.groupId = groupId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public long getJoinedAt() { return joinedAt; }
    public void setJoinedAt(long joinedAt) { this.joinedAt = joinedAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    // Helper cho Database
    public String getRoleString() { return role != null ? role.name() : Role.MEMBER.name(); }
    public String getStatusString() { return status != null ? status.name() : Status.ACTIVE.name(); }
}
