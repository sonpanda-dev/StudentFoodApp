package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.AttachmentDao;
import com.example.studentfood.data.local.entity.AttachmentEntity;
import com.example.studentfood.data.local.mapper.AttachmentMapper;
import com.example.studentfood.domain.model.Attachment;

import java.util.ArrayList;
import java.util.List;

public class AttachmentRepository {

    private final AttachmentDao attachmentDao;

    public AttachmentRepository(AttachmentDao attachmentDao) {
        this.attachmentDao = attachmentDao;
    }

    // ========================== WRITE ==========================

    public void insert(Attachment attachment) {
        attachmentDao.insert(AttachmentMapper.toEntity(attachment));
    }

    public void insertAll(List<Attachment> attachments) {
        List<AttachmentEntity> entities = new ArrayList<>();
        for (Attachment a : attachments) {
            entities.add(AttachmentMapper.toEntity(a));
        }
        attachmentDao.insertAll(entities);
    }

    public void deleteAttachment(String attachmentId) {
        attachmentDao.deleteById(attachmentId);
    }

    public void deleteByMessageId(String messageId) {
        attachmentDao.deleteByMessageId(messageId);
    }

    // ========================== READ ==========================

    public Attachment getAttachment(String attachmentId) {
        return AttachmentMapper.toDomain(attachmentDao.getById(attachmentId));
    }

    public List<Attachment> getByMessageId(String messageId) {
        return mapList(attachmentDao.getByMessageId(messageId));
    }

    public List<Attachment> getByType(Attachment.AttachmentType type) {
        return mapList(attachmentDao.getByType(type.name()));
    }

    public List<Attachment> getByMessageAndType(String messageId, Attachment.AttachmentType type) {
        return mapList(attachmentDao.getByMessageAndType(messageId, type.name()));
    }

    // ========================== HELPER ==========================

    private List<Attachment> mapList(List<AttachmentEntity> entities) {
        List<Attachment> result = new ArrayList<>();
        if (entities == null) return result;

        for (AttachmentEntity e : entities) {
            result.add(AttachmentMapper.toDomain(e));
        }
        return result;
    }
}
