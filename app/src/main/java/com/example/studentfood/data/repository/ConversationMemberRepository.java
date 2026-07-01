package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.ConversationMemberDao;
import com.example.studentfood.data.local.entity.ConversationMemberEntity;
import com.example.studentfood.data.local.mapper.ConversationMemberMapper;
import com.example.studentfood.domain.model.ConversationMember;

import java.util.ArrayList;
import java.util.List;

public class ConversationMemberRepository {

    private final ConversationMemberDao conversationMemberDao;

    public ConversationMemberRepository(ConversationMemberDao conversationMemberDao) {
        this.conversationMemberDao = conversationMemberDao;
    }

    // ========================== WRITE ==========================

    public void insert(ConversationMember member) {
        conversationMemberDao.insert(ConversationMemberMapper.toEntity(member));
    }

    public void insertAll(List<ConversationMember> members) {
        List<ConversationMemberEntity> entities = new ArrayList<>();
        for (ConversationMember m : members) {
            entities.add(ConversationMemberMapper.toEntity(m));
        }
        conversationMemberDao.insertAll(entities);
    }

    public void update(ConversationMember member) {
        conversationMemberDao.update(ConversationMemberMapper.toEntity(member));
    }

    public void removeMember(String conversationId, String userId) {
        conversationMemberDao.removeMember(conversationId, userId);
    }

    public void removeAllMembers(String conversationId) {
        conversationMemberDao.removeAllMembers(conversationId);
    }

    // ========================== READ ==========================

    public ConversationMember getMember(String conversationId, String userId) {
        return ConversationMemberMapper.toDomain(conversationMemberDao.getMember(conversationId, userId));
    }

    public List<ConversationMember> getMembersByConversation(String conversationId) {
        return mapList(conversationMemberDao.getMembersByConversation(conversationId));
    }

    public List<ConversationMember> getConversationsByUser(String userId) {
        return mapList(conversationMemberDao.getConversationsByUser(userId));
    }

    public List<ConversationMember> getMembersByRole(String conversationId, ConversationMember.MemberRole role) {
        return mapList(conversationMemberDao.getMembersByRole(conversationId, role.name()));
    }

    public int getMemberCount(String conversationId) {
        return conversationMemberDao.getMemberCount(conversationId);
    }

    // ========================== HELPER ==========================

    private List<ConversationMember> mapList(List<ConversationMemberEntity> entities) {
        List<ConversationMember> result = new ArrayList<>();
        if (entities == null) return result;

        for (ConversationMemberEntity e : entities) {
            result.add(ConversationMemberMapper.toDomain(e));
        }
        return result;
    }
}
