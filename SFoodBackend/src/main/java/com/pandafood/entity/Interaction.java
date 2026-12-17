package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "interactions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Interaction {

    @Id
    @Column(name = "interaction_id", length = 36)
    private String interactionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "ref_id", nullable = false, length = 36)
    private String refId;

    public String getTargetId() {
        return refId;
    }

    public void setTargetId(String targetId) {
        this.refId = targetId;
    }

    @Column(name = "ref_type", nullable = false, columnDefinition = "ENUM('PLACE', 'POST', 'REVIEW', 'COMMENT')")
    private String refType; // POST, REVIEW, PLACE, COMMENT

    public String getTargetType() {
        return refType;
    }

    public void setTargetType(String targetType) {
        this.refType = targetType;
    }

    @Column(name = "interaction_type", nullable = false, columnDefinition = "ENUM('LIKE', 'DISLIKE', 'SHARE', 'VIEW', 'SAVE', 'HELPFUL')")
    private String interactionType; // LIKE, DISLIKE, SHARE, VIEW, SAVE, HELPFUL

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
