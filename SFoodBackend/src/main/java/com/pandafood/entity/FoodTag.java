package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "tags", uniqueConstraints = {
        @UniqueConstraint(name = "uk_tag_name_type", columnNames = {"name", "type"}),
        @UniqueConstraint(name = "uk_tags_code", columnNames = {"code"})
}, indexes = {
        @Index(name = "idx_tags_active", columnList = "is_active, sort_order"),
        @Index(name = "idx_tags_group", columnList = "group_type, is_active")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodTag {

    @Id
    @Column(name = "tag_id", length = 36)
    private String tagId;

    @Column(name = "code", length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "group_type", nullable = false, columnDefinition = "ENUM('SPACE', 'FACILITY', 'VIBE')")
    @Builder.Default
    private String groupType = "FACILITY";

    @Column(name = "icon", length = 500)
    private String icon;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String type = "GENERAL";

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
