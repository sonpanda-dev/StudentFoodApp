package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "place_contributions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceContribution extends BaseEntity {

    @Id
    @Column(name = "contribution_id", length = 36)
    private String contributionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id", nullable = false)
    private Restaurant restaurant;

    public Restaurant getPlace() {
        return restaurant;
    }

    public void setPlace(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    public String getPlaceId() {
        return restaurant != null ? restaurant.getPlaceId() : null;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public String getUserId() {
        return user != null ? user.getUserId() : null;
    }

    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Column(length = 255)
    private String caption;

    @Column(name = "is_cover", nullable = false)
    @Builder.Default
    private boolean cover = false;

    @Column(nullable = false, columnDefinition = "ENUM('PENDING', 'APPROVED', 'REJECTED')")
    @Builder.Default
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    // Compatibility aliases
    public String getPhotoUrl() {
        return imageUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.imageUrl = photoUrl;
    }

    public String getAdminId() {
        return reviewedBy != null ? reviewedBy.getUserId() : null;
    }
}
