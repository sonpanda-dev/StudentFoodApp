package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "follows", indexes = {
        @Index(name = "idx_follower", columnList = "follower_id"),
        @Index(name = "idx_following", columnList = "following_id")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_follower_following", columnNames = {"follower_id", "following_id"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Follow {

    @Id
    @Column(name = "follow_id", length = 75)
    private String followId;

    @Column(name = "follower_id", nullable = false, length = 36)
    private String followerId;

    @Column(name = "following_id", nullable = false, length = 36)
    private String followingId;

    @Column(name = "follower_name", length = 100)
    private String followerName;

    @Column(name = "follower_avatar", length = 500)
    private String followerAvatar;

    @Column(name = "following_name", length = 100)
    private String followingName;

    @Column(name = "following_avatar", length = 500)
    private String followingAvatar;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
