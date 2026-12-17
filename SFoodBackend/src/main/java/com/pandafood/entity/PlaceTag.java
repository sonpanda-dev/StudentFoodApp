package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "place_tags", indexes = {
        @Index(name = "idx_pt_filter", columnList = "tag_id, vote_count, place_id")
})
@IdClass(PlaceTagId.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceTag {

    @Id
    @Column(name = "place_id", nullable = false, length = 36)
    private String placeId;

    @Id
    @Column(name = "tag_id", nullable = false, length = 36)
    private String tagId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id", insertable = false, updatable = false)
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tag_id", insertable = false, updatable = false)
    private FoodTag tag;

    @Column(name = "vote_count", nullable = false)
    @Builder.Default
    private Integer voteCount = 1;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (voteCount == null || voteCount < 1) voteCount = 1;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
