package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.ReviewEntity;
import com.example.studentfood.domain.model.Review;

public class ReviewMapper {

    // ================= ENTITY -> DOMAIN =================
    public static Review toDomain(ReviewEntity e) {
        if (e == null) return null;

        Review r = new Review();

        r.setId(e.getReviewId());
        r.setTargetId(e.getTargetId());
        r.setRating(e.getRating());
        r.setEdited(e.isEdited());
        r.setLikeCount(e.getLikeCount());
        r.setDislikeCount(e.getDislikeCount());
        r.setCommentCount(e.getCommentCount());
        r.setReplyTimestamp(e.getUpdatedAt());

        r.setTargetType(
                Review.TargetType.fromString(e.getTargetType())
        );

        // images sẽ map từ ImageDao riêng (refType = REVIEW)

        return r;
    }

    // ================= DOMAIN -> ENTITY =================
    public static ReviewEntity toEntity(Review r) {
        if (r == null) return null;

        ReviewEntity e = new ReviewEntity();

        e.setReviewId(e.getReviewId());
        e.setTargetId(r.getTargetId());
        e.setRating(r.getRating());
        e.setEdited(r.isEdited());
        e.setLikeCount(r.getLikeCount());
        e.setDislikeCount(r.getDislikeCount());
        e.setCommentCount(r.getCommentCount());

        e.setTargetType(r.getTargetTypeString());
        e.setUpdatedAt(r.getReplyTimestamp());

        return e;
    }
}