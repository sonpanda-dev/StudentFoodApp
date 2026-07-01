package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.CommentDao;
import com.example.studentfood.data.local.entity.CommentEntity;
import com.example.studentfood.data.local.mapper.CommentMapper;
import com.example.studentfood.domain.model.Comment;

import java.util.ArrayList;
import java.util.List;

public class CommentRepository {

    private final CommentDao dao;
    private static volatile CommentRepository instance;

    public CommentRepository(CommentDao dao) {
        this.dao = dao;
    }

    public static CommentRepository getInstance(CommentDao dao) {
        if (instance == null) {
            synchronized (CommentRepository.class) {
                if (instance == null) {
                    instance = new CommentRepository(dao);
                }
            }
        }
        return instance;
    }

    // This is for legacy code that doesn't pass a DAO
    public static CommentRepository getInstance() {
        return instance;
    }

    // ========================== INSERT ==========================

    public void insert(Comment comment) {
        dao.insert(CommentMapper.toEntity(comment));
    }

    public void insertAll(List<Comment> comments) {
        List<CommentEntity> entities = new ArrayList<>();
        for (Comment c : comments) {
            entities.add(CommentMapper.toEntity(c));
        }
        dao.insertAll(entities);
    }

    // ========================== GET BY ID ==========================

    public Comment getById(String commentId) {
        return CommentMapper.toDomain(dao.getById(commentId));
    }

    // ========================== TARGET COMMENTS ==========================

    public List<Comment> getByTarget(String targetId, String targetType) {
        return mapList(dao.getByTarget(targetId, targetType));
    }

    public List<Comment> getByTargetPaging(String targetId, String targetType, int limit, int offset) {
        return mapList(dao.getByTargetPaging(targetId, targetType, limit, offset));
    }

    // ========================== ROOT COMMENTS ==========================

    public List<Comment> getRootComments(String targetId, String targetType, int limit, int offset) {
        return mapList(dao.getRootComments(targetId, targetType, limit, offset));
    }

    // ========================== REPLIES ==========================

    public List<Comment> getReplies(String parentId) {
        return mapList(dao.getReplies(parentId));
    }

    public List<Comment> getRepliesPaging(String parentId, int limit, int offset) {
        return mapList(dao.getRepliesPaging(parentId, limit, offset));
    }

    // ========================== USER COMMENTS ==========================

    public List<Comment> getByUser(String userId, int limit, int offset) {
        return mapList(dao.getByUser(userId, limit, offset));
    }

    // ========================== COUNT ==========================

    public int countByTarget(String targetId, String targetType) {
        return dao.countByTarget(targetId, targetType);
    }

    public int countReplies(String parentId) {
        return dao.countReplies(parentId);
    }

    // ========================== UPDATE ==========================

    public void update(Comment comment) {
        dao.update(CommentMapper.toEntity(comment));
    }

    public void editComment(String commentId, String content, long updatedAt) {
        dao.editComment(commentId, content, updatedAt);
    }

    public void updateLikeCount(String commentId, int likeCount) {
        dao.updateLikeCount(commentId, likeCount);
    }

    public void updateDislikeCount(String commentId, int dislikeCount) {
        dao.updateDislikeCount(commentId, dislikeCount);
    }

    // ========================== SOFT DELETE ==========================

    public void softDelete(String commentId, long updatedAt) {
        dao.softDelete(commentId, updatedAt);
    }

    public void restore(String commentId) {
        dao.restore(commentId);
    }

    // ========================== HARD DELETE ==========================

    public void hardDelete(String commentId) {
        dao.hardDelete(commentId);
    }

    public void deleteAll() {
        dao.deleteAll();
    }

    // ========================== HELPER ==========================

    private List<Comment> mapList(List<CommentEntity> entities) {
        List<Comment> result = new ArrayList<>();
        if (entities == null) return result;

        for (CommentEntity e : entities) {
            result.add(CommentMapper.toDomain(e));
        }
        return result;
    }
}