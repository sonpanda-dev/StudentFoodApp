package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "friends", indexes = {
        @Index(name = "idx_friends_friend", columnList = "friend_id"),
        @Index(name = "idx_friends_status", columnList = "status")
})
@IdClass(FriendId.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Friend extends BaseEntity {

    @Id
    @Column(name = "user_id", length = 36)
    private String userId;

    @Id
    @Column(name = "friend_id", length = 36)
    private String friendId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "friend_id", insertable = false, updatable = false)
    private User friendUser;

    @Column(nullable = false, columnDefinition = "ENUM('PENDING', 'ACCEPTED', 'BLOCKED')")
    @Builder.Default
    private String status = "PENDING"; // PENDING, ACCEPTED, BLOCKED

    @Column(name = "established_at")
    private Instant establishedAt;
}
