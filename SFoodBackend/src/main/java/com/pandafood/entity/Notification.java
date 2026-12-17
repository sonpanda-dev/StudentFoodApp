package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @Column(name = "notification_id", length = 36)
    private String notificationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "sender_id", length = 36)
    private String senderId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, columnDefinition = "ENUM('ORDER', 'PROMO', 'FRIEND', 'CHAT', 'GROUP', 'PLACE', 'SYSTEM')")
    @Builder.Default
    private String type = "SYSTEM"; // ORDER, PROMO, FRIEND, CHAT, GROUP, PLACE, SYSTEM

    @Column(name = "ref_id", length = 36)
    private String refId;

    @Column(name = "ref_type", length = 50)
    private String refType;

    @Column(name = "action_type", length = 50)
    private String actionType;

    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private boolean read = false;

    @Column(name = "send_date", nullable = false)
    @Builder.Default
    private Instant sendDate = Instant.now();

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
