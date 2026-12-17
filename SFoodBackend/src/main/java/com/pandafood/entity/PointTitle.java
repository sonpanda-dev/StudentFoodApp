package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "point_titles", indexes = {
        @Index(name = "idx_point_titles_min_points", columnList = "min_points")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointTitle extends BaseEntity {

    @Id
    @Column(name = "title_id", length = 36)
    private String titleId;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "min_points", nullable = false)
    @Builder.Default
    private Integer minPoints = 0;

    @Column(name = "badge_icon", nullable = false, length = 50)
    @Builder.Default
    private String badgeIcon = "STAR";

    @Column(name = "badge_color", nullable = false, length = 20)
    @Builder.Default
    private String badgeColor = "#2E7D32";

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;
}
