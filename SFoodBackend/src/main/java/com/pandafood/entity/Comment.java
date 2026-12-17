package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "comments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Comment extends BaseEntity {

    @Id
    @Column(name = "comment_id", length = 36)
    private String commentId;

    @Column(name = "target_id", nullable = false, length = 36)
    private String targetId;

    @Column(name = "target_type", nullable = false, columnDefinition = "ENUM('POST', 'REVIEW')")
    private String targetType; // POST, REVIEW

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public String getUserId() {
        return user != null ? user.getUserId() : null;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private Comment parentComment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reply_to_user_id")
    private User replyToUser;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, columnDefinition = "TINYINT")
    @Builder.Default
    private Integer depth = 0; // 0: root, 1: reply, 2: sub-reply

    @Column(name = "like_count", nullable = false)
    @Builder.Default
    private Integer likeCount = 0;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private boolean deleted = false;

    // Compatibility aliases
    public String getParentId() {
        return parentComment != null ? parentComment.getCommentId() : null;
    }

    public Integer getLevel() {
        return depth;
    }

    public void setLevel(Integer level) {
        this.depth = level;
    }

    public Integer getLikesCount() {
        return likeCount;
    }

    public void setLikesCount(Integer likesCount) {
        this.likeCount = likesCount;
    }
}
