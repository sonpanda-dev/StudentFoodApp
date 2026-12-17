package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "posts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Post extends BaseEntity {

    @Id
    @Column(name = "post_id", length = 36)
    private String postId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id")
    private Restaurant restaurant;

    public Restaurant getPlace() {
        return restaurant;
    }

    public void setPlace(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "university_id")
    private University university;

    @Column(length = 255)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "media_urls", columnDefinition = "TEXT")
    private String mediaUrls;

    @Transient
    private String videoUrl;

    @Transient
    private String thumbnailUrl;

    @Column(name = "like_count", nullable = false)
    @Builder.Default
    private Integer likeCount = 0;

    @Column(name = "comment_count", nullable = false)
    @Builder.Default
    private Integer commentCount = 0;

    @Column(name = "share_count", nullable = false)
    @Builder.Default
    private Integer shareCount = 0;

    @Transient
    @Builder.Default
    private Integer saveCount = 0;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // Compatibility aliases
    public Integer getLikesCount() {
        return likeCount;
    }

    public void setLikesCount(Integer likesCount) {
        this.likeCount = likesCount;
    }

    public Integer getCommentsCount() {
        return commentCount;
    }

    public void setCommentsCount(Integer commentsCount) {
        this.commentCount = commentsCount;
    }

    public String getStatus() {
        return Boolean.TRUE.equals(isActive) ? "PUBLISHED" : "DELETED";
    }

    public void setStatus(String status) {
        this.isActive = "PUBLISHED".equalsIgnoreCase(status);
    }
}
