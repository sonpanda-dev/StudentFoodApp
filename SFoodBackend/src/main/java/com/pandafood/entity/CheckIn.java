package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "check_ins", indexes = {
        @Index(name = "idx_checkin_place", columnList = "place_id"),
        @Index(name = "idx_checkin_user", columnList = "user_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckIn {

    @Id
    @Column(name = "checkin_id", length = 36)
    private String checkinId;

    @Column(name = "place_id", nullable = false, length = 64)
    private String placeId;

    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @Column(name = "user_name", length = 100)
    private String userName;

    @Column(name = "user_avatar", length = 500)
    private String userAvatar;

    @Column(name = "place_name", length = 200)
    private String placeName;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
