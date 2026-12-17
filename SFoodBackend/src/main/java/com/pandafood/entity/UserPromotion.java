package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "user_promotions", uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_promo", columnNames = {"promo_id", "user_id"})
}, indexes = {
        @Index(name = "idx_user_promo_user", columnList = "user_id, status")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPromotion {

    @Id
    @Column(name = "user_promo_id", length = 36)
    private String userPromoId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promo_id", nullable = false)
    private Promotion promotion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "SAVED"; // SAVED, EXPIRED

    @Column(name = "claimed_at", nullable = false)
    @Builder.Default
    private Instant claimedAt = Instant.now();
}
