package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.PostEntity;
import com.example.studentfood.domain.model.Post;

public class PostMapper {

    // ========================== ENTITY -> DOMAIN ==========================

    public static Post toDomain(PostEntity e) {
        if (e == null) return null;

        Post p = new Post();

        // ===== Content base fields =====
        p.setId(e.getPostId());
        p.setUserId(e.getUserId());
        p.setContent(e.getContent());
        p.setCreatedAt(e.getDate());
        p.setUpdatedAt(e.getUpdatedAt());
        p.setDeleted(e.isDeleted());

        // ===== Post specific fields =====
        p.setLocationId(e.getLocationId());
        p.setPlaceId(e.getPlaceId());

        p.setLikeCount(e.getLikeCount());
        p.setDislikeCount(e.getDislikeCount());
        p.setCommentCount(e.getCommentCount());
        p.setShareCount(e.getShareCount());
        p.setEdited(e.isEdited());

        return p;
    }

    // ========================== DOMAIN -> ENTITY ==========================

    public static PostEntity toEntity(Post p) {
        if (p == null) return null;

        PostEntity e = new PostEntity();

        // ===== Content base fields =====
        e.setPostId(p.getId());
        e.setUserId(p.getUserId());
        e.setContent(p.getContent());
        e.setDate(p.getCreatedAt());
        e.setUpdatedAt(p.getUpdatedAt());
        e.setDeleted(p.isDeleted());

        // ===== Post specific fields =====
        e.setLocationId(p.getLocationId());
        e.setPlaceId(p.getPlaceId());

        e.setLikeCount(p.getLikeCount());
        e.setDislikeCount(p.getDislikeCount());
        e.setCommentCount(p.getCommentCount());
        e.setShareCount(p.getShareCount());
        e.setEdited(p.isEdited());

        return e;
    }
}