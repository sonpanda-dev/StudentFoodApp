package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "owner_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OwnerProfile extends BaseEntity {

    @Id
    @Column(name = "user_id", length = 36)
    private String userId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "business_license", length = 100)
    private String businessLicense;

    @Transient
    private String phone;

    @Column(name = "is_verified", nullable = false)
    @Builder.Default
    private boolean verified = false;

    @Column(name = "place_id", length = 36)
    private String placeId;

    @Column(name = "rating_average", precision = 3, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal ratingAverage = BigDecimal.ZERO;
}
