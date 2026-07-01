package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.ConversationDao;
import com.example.studentfood.data.local.entity.ConversationEntity;
import com.example.studentfood.data.local.mapper.ConversationMapper;
import com.example.studentfood.domain.model.Conversation;

import java.util.ArrayList;
import java.util.List;

public class ConversationRepository {

    private final ConversationDao conversationDao;

    public ConversationRepository(ConversationDao conversationDao) {
        this.conversationDao = conversationDao;
    }

    // ========================== WRITE ==========================

    public void insert(Conversation conversation) {
        conversationDao.insert(ConversationMapper.toEntity(conversation));
    }

    public void insertAll(List<Conversation> conversations) {
        List<ConversationEntity> entities = new ArrayList<>();
        for (Conversation c : conversations) {
            entities.add(ConversationMapper.toEntity(c));
        }
        conversationDao.insertAll(entities);
    }

    public void update(Conversation conversation) {
        conversationDao.update(ConversationMapper.toEntity(conversation));
    }

    public void updateTimestamp(String conversationId, long updatedAt) {
        conversationDao.updateTimestamp(conversationId, updatedAt);
    }

    public void delete(String conversationId) {
        conversationDao.deleteById(conversationId);
    }

    // ========================== READ ==========================

    public Conversation getById(String conversationId) {
        return ConversationMapper.toDomain(conversationDao.getById(conversationId));
    }

    public List<Conversation> getAll() {
        return mapList(conversationDao.getAll());
    }

    public List<Conversation> getByType(Conversation.ConversationType type) {
        return mapList(conversationDao.getByType(type.name()));
    }

    // ========================== HELPER ==========================

    private List<Conversation> mapList(List<ConversationEntity> entities) {
        List<Conversation> result = new ArrayList<>();
        if (entities == null) return result;

        for (ConversationEntity e : entities) {
            result.add(ConversationMapper.toDomain(e));
        }
        return result;
    }
}
