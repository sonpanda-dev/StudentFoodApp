package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "favorites")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Favorite {

    @Id
    @Column(name = "favorite_id", length = 36)
    private String favoriteId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "target_id", nullable = false, length = 36)
    private String targetId;

    @Column(name = "target_type", nullable = false, columnDefinition = "ENUM('PLACE', 'ITEM_FOOD', 'POST', 'REVIEW', 'VIDEO')")
    @Builder.Default
    private String targetType = "PLACE"; // PLACE, ITEM_FOOD, POST, REVIEW, VIDEO

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
