package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.CommentEntity;
import com.example.studentfood.domain.model.Comment;

public class CommentMapper {

    // ========================== ENTITY -> DOMAIN ==========================

    public static Comment toDomain(CommentEntity e) {
        if (e == null) return null;

        Comment c = new Comment();

        // ===== Content base fields =====
        c.setId(e.getCommentId());
        c.setUserId(e.getUserId());
        c.setContent(e.getContent());
        c.setCreatedAt(e.getCreatedAt());
        c.setUpdatedAt(e.getUpdatedAt());
        c.setDeleted(e.isDeleted());

        // ===== Comment specific fields =====
        c.setTargetId(e.getTargetId());
        c.setTargetType(e.getTargetType());
        c.setParentId(e.getParentId());
        c.setReplyToUserId(e.getReplyToUserId());

        c.setLikeCount(e.getLikeCount());
        c.setDislikeCount(e.getDislikeCount());
        c.setEdited(e.isEdited());

        return c;
    }

    // ========================== DOMAIN -> ENTITY ==========================

    public static CommentEntity toEntity(Comment c) {
        if (c == null) return null;

        CommentEntity e = new CommentEntity();

        // ===== Content base fields =====
        e.setCommentId(c.getId());
        e.setUserId(c.getUserId());
        e.setContent(c.getContent());
        e.setCreatedAt(c.getCreatedAt());
        e.setUpdatedAt(c.getUpdatedAt());
        e.setDeleted(c.isDeleted());

        // ===== Comment specific fields =====
        e.setTargetId(c.getTargetId());
        e.setTargetType(c.getTargetType());
        e.setParentId(c.getParentId());
        e.setReplyToUserId(c.getReplyToUserId());

        e.setLikeCount(c.getLikeCount());
        e.setDislikeCount(c.getDislikeCount());
        e.setEdited(c.isEdited());

        return e;
    }
}