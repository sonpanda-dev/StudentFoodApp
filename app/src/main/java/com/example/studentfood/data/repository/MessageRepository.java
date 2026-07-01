package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.MessageDao;
import com.example.studentfood.data.local.entity.MessageEntity;
import com.example.studentfood.data.local.mapper.MessageMapper;
import com.example.studentfood.domain.model.Message;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import java.util.ArrayList;
import java.util.List;

public class MessageRepository {

    private final MessageDao messageDao;

    public MessageRepository(MessageDao messageDao) {
        this.messageDao = messageDao;
    }

    // ========================== WRITE ==========================

    public void insert(Message message) {
        messageDao.insert(MessageMapper.toEntity(message));
    }

    public void insertAll(List<Message> messages) {
        List<MessageEntity> entities = new ArrayList<>();
        for (Message m : messages) {
            entities.add(MessageMapper.toEntity(m));
        }
        messageDao.insertAll(entities);
    }

    public void update(Message message) {
        messageDao.update(MessageMapper.toEntity(message));
    }

    public void markAsRead(String conversationId, String currentUserId) {
        messageDao.markAsRead(conversationId, currentUserId);
    }

    public void deleteMessage(String messageId) {
        messageDao.deleteById(messageId);
    }

    // ========================== READ ==========================

    public Message getMessage(String messageId) {
        return MessageMapper.toDomain(messageDao.getById(messageId));
    }

    public LiveData<List<Message>> getMessagesByConversation(String conversationId) {
        return Transformations.map(messageDao.getByConversationId(conversationId), this::mapList);
    }

    public List<Message> getMessagesPaginated(String conversationId, int limit, int offset) {
        return mapList(messageDao.getByConversationWithPagination(conversationId, limit, offset));
    }

    public List<Message> getMessagesByType(String conversationId, Message.MessageType type) {
        return mapList(messageDao.getMessagesByType(conversationId, type.name()));
    }

    public int getUnreadCount(String conversationId, String currentUserId) {
        return messageDao.getUnreadCount(conversationId, currentUserId);
    }

    // ========================== HELPER ==========================

    private List<Message> mapList(List<MessageEntity> entities) {
        List<Message> result = new ArrayList<>();
        if (entities == null) return result;

        for (MessageEntity e : entities) {
            result.add(MessageMapper.toDomain(e));
        }
        return result;
    }
}
