package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "reviews")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Review extends BaseEntity {

    @Id
    @Column(name = "review_id", length = 36)
    private String reviewId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id", nullable = false)
    private Restaurant restaurant;

    public Restaurant getPlace() {
        return restaurant;
    }

    public void setPlace(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    public String getPlaceId() {
        return restaurant != null ? restaurant.getPlaceId() : null;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public String getUserId() {
        return user != null ? user.getUserId() : null;
    }

    @Column(nullable = false, precision = 2, scale = 1)
    private BigDecimal rating; // 1.0 to 5.0

    @Column(name = "taste_rating", precision = 2, scale = 1)
    private BigDecimal tasteRating;

    @Column(name = "price_rating", precision = 2, scale = 1)
    private BigDecimal priceRating;

    @Column(name = "space_rating", precision = 2, scale = 1)
    private BigDecimal spaceRating;

    @Column(name = "service_rating", precision = 2, scale = 1)
    private BigDecimal serviceRating;

    @Column(name = "spent_amount", precision = 12, scale = 2)
    private BigDecimal spentAmount;

    @Column(name = "ordered_items", columnDefinition = "JSON")
    private String orderedItems;

    @Column(length = 255)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(length = 255)
    private String tags;

    @Column(name = "media_urls", columnDefinition = "JSON")
    private String mediaUrls;

    @Column(name = "like_count", nullable = false)
    @Builder.Default
    private Integer likeCount = 0;

    @Column(name = "comment_count", nullable = false)
    @Builder.Default
    private Integer commentCount = 0;

    @Column(name = "save_count", nullable = false)
    @Builder.Default
    private Integer saveCount = 0;

    @Column(name = "share_count", nullable = false)
    @Builder.Default
    private Integer shareCount = 0;

    @Column(name = "helpful_count", nullable = false)
    @Builder.Default
    private Integer helpfulCount = 0;

    @Column(name = "is_verified_checkin", nullable = false)
    @Builder.Default
    private boolean verifiedCheckin = false;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "owner_reply", columnDefinition = "TEXT")
    private String ownerReply;

    @Column(name = "owner_reply_at")
    private Instant replyTimestamp;

    // Compatibility aliases
    public String getPhotos() {
        return mediaUrls;
    }

    public void setPhotos(String photos) {
        this.mediaUrls = photos;
    }

    public String getReplyContent() {
        return ownerReply;
    }

    public void setReplyContent(String replyContent) {
        this.ownerReply = replyContent;
    }

    public Instant getReplyDate() {
        return replyTimestamp;
    }

    public void setReplyDate(Instant replyDate) {
        this.replyTimestamp = replyDate;
    }

    public Integer getLikesCount() {
        return likeCount;
    }

    public void setLikesCount(Integer likesCount) {
        this.likeCount = likesCount;
    }
}
