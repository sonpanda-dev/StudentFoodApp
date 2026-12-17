package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Thực thể lưu lượt bình chọn "Món nên thử" từ sinh viên (1 lượt/sinh viên/món).
 */
@Entity
@Table(name = "menu_item_votes", indexes = {
        @Index(name = "idx_menu_vote_user", columnList = "user_id")
})
@IdClass(MenuItemVoteId.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemVote {

    @Id
    @Column(name = "item_id", length = 36)
    private String itemId;

    @Id
    @Column(name = "user_id", length = 36)
    private String userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", insertable = false, updatable = false)
    private MenuItem menuItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
