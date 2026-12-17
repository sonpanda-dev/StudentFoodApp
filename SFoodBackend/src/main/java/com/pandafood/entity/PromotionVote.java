package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Bình chọn xác nhận ưu đãi từ cộng đồng sinh viên:
 * STILL_VALID ("Còn áp dụng") hoặc EXPIRED ("Đã hết ưu đãi").
 */
@Entity
@Table(name = "promotion_votes", indexes = {
        @Index(name = "idx_promo_vote_user", columnList = "user_id"),
        @Index(name = "idx_promo_vote_type", columnList = "promo_id, vote_type")
})
@IdClass(PromotionVoteId.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionVote {

    @Id
    @Column(name = "promo_id", length = 36)
    private String promoId;

    @Id
    @Column(name = "user_id", length = 36)
    private String userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promo_id", insertable = false, updatable = false)
    private Promotion promotion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @Column(name = "vote_type", nullable = false, columnDefinition = "ENUM('STILL_VALID', 'EXPIRED')")
    private String voteType;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();
}
