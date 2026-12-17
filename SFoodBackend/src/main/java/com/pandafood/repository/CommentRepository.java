package com.pandafood.repository;

import com.pandafood.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, String> {

    List<Comment> findByTargetIdAndTargetTypeAndDeletedFalseOrderByCreatedAtAsc(String targetId, String targetType);

    List<Comment> findByTargetIdAndTargetTypeAndParentCommentIsNullAndDeletedFalseOrderByCreatedAtAsc(String targetId, String targetType);

    List<Comment> findByParentCommentCommentIdAndDeletedFalseOrderByCreatedAtAsc(String parentCommentId);

    Long countByTargetIdAndTargetTypeAndDeletedFalse(String targetId, String targetType);
}
