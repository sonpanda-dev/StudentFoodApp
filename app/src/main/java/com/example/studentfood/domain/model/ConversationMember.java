package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Model ConversationMember: Thành viên trong một cuộc hội thoại.
 */
public class ConversationMember implements Serializable {

    public enum MemberRole {
        OWNER, ADMIN, MEMBER
    }

    private String conversationId;
    private String userId;
    private MemberRole role; // OWNER, ADMIN, MEMBER
    private long joinedAt;

    public ConversationMember() {
        this.joinedAt = System.currentTimeMillis();
        this.role = MemberRole.MEMBER;
    }

    public String getConversationId() { return conversationId; }
    public void setConversationId(String conversationId) { this.conversationId = conversationId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public MemberRole getRole() { return role; }
    public void setRole(MemberRole role) { this.role = role; }

    public long getJoinedAt() { return joinedAt; }
    public void setJoinedAt(long joinedAt) { this.joinedAt = joinedAt; }
}
