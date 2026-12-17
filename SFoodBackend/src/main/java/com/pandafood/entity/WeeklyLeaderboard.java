package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "weekly_leaderboards", uniqueConstraints = {
        @UniqueConstraint(name = "uk_week_board_target", columnNames = {"week_key", "board_type", "target_id"})
}, indexes = {
        @Index(name = "idx_lb_week_type_rank", columnList = "week_key, board_type, rank_position")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeeklyLeaderboard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "snapshot_id")
    private Long snapshotId;

    @Column(name = "week_key", nullable = false, length = 20)
    private String weekKey;

    @Column(name = "board_type", nullable = false, columnDefinition = "ENUM('REVIEW', 'POST', 'USER', 'PLACE', 'UNIVERSITY')")
    private String boardType; // REVIEW, POST, USER, PLACE, UNIVERSITY

    @Column(name = "target_id", nullable = false, length = 36)
    private String targetId;

    @Column(nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal score = BigDecimal.ZERO;

    @Column(name = "rank_position", nullable = false)
    private Integer rankPosition;

    @Column(columnDefinition = "JSON")
    private String metadata;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
