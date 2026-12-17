package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "foodie_squads")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodieSquad extends BaseEntity {

    @Id
    @Column(name = "squad_id", length = 36)
    private String squadId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "university_id")
    private University university;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "avatar_icon", length = 50)
    @Builder.Default
    private String avatarIcon = "🍲";

    @Column(name = "member_count", nullable = false)
    @Builder.Default
    private Integer memberCount = 1;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // ==========================================
    // Backward compatibility aliases & transient fields
    // ==========================================
    @Transient
    private String avatarUrl;

    @Transient
    @Builder.Default
    private String category = "Ẩm thực";

    @Transient
    @Builder.Default
    private String location = "Hà Nội";

    @Transient
    private String rules;

    @Transient
    @Builder.Default
    private Integer maxMembers = 50;

    @Transient
    @Builder.Default
    private boolean isPrivate = false;

    public String getEmoji() {
        return avatarIcon != null ? avatarIcon : "🍲";
    }

    public void setEmoji(String emoji) {
        this.avatarIcon = emoji;
    }
}
