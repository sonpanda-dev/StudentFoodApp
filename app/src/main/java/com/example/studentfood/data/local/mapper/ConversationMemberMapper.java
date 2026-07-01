package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.ConversationMemberEntity;
import com.example.studentfood.domain.model.ConversationMember;

public class ConversationMemberMapper {

    public static ConversationMember toDomain(ConversationMemberEntity e) {
        if (e == null) return null;

        ConversationMember m = new ConversationMember();
        m.setConversationId(e.getConversationId());
        m.setUserId(e.getUserId());
        
        // Chuyển String (DB) -> Enum (Domain)
        if (e.getRole() != null) {
            try {
                m.setRole(ConversationMember.MemberRole.valueOf(e.getRole()));
            } catch (IllegalArgumentException ex) {
                m.setRole(ConversationMember.MemberRole.MEMBER);
            }
        }

        m.setJoinedAt(e.getJoinedAt());

        return m;
    }

    public static ConversationMemberEntity toEntity(ConversationMember m) {
        if (m == null) return null;

        ConversationMemberEntity e = new ConversationMemberEntity();
        e.setConversationId(m.getConversationId());
        e.setUserId(m.getUserId());
        
        // Chuyển Enum (Domain) -> String (DB)
        if (m.getRole() != null) {
            e.setRole(m.getRole().name());
        }

        e.setJoinedAt(m.getJoinedAt());

        return e;
    }
}
