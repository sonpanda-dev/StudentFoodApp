package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "food_buddy_interests", indexes = {
        @Index(name = "idx_fbi_user", columnList = "user_id")
})
@IdClass(FoodBuddyInterestId.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodBuddyInterest {

    @Id
    @Column(name = "request_id", length = 36)
    private String requestId;

    @Id
    @Column(name = "user_id", length = 36)
    private String userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", insertable = false, updatable = false)
    private FoodBuddyRequest request;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @Column(nullable = false, columnDefinition = "ENUM('PENDING', 'ACCEPTED', 'DECLINED')")
    @Builder.Default
    private String status = "PENDING"; // PENDING, ACCEPTED, DECLINED

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
