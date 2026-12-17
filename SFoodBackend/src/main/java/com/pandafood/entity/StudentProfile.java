package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "student_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfile extends BaseEntity {

    @Id
    @Column(name = "user_id", length = 36)
    private String userId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "reward_points", nullable = false)
    @Builder.Default
    private Integer rewardPoints = 0;

    @Column(name = "total_reviews", nullable = false)
    @Builder.Default
    private Integer totalReviews = 0;

    @Column(name = "reviewer_badge", nullable = false, length = 100)
    @Builder.Default
    private String reviewerBadge = "Tân binh sành ăn";

    @Column(name = "current_title_id", length = 36)
    private String currentTitleId;

    @Column(name = "equipped_title_id", length = 36)
    private String equippedTitleId;

    @Column(name = "title_updated_at")
    private java.time.Instant titleUpdatedAt;

    @Column(name = "favorite_shop_ids", columnDefinition = "JSON")
    private String favoriteShopIds;

    @Column(name = "search_history", columnDefinition = "JSON")
    private String searchHistory;

    @PrePersist
    @PreUpdate
    public void refreshReviewerBadge() {
        if (this.reviewerBadge == null || this.reviewerBadge.isBlank()) {
            int pts = rewardPoints != null ? rewardPoints : 0;
            int revs = totalReviews != null ? totalReviews : 0;
            this.reviewerBadge = resolveBadge(pts, revs);
        }
    }

    public static String resolveBadge(int rewardPoints, int totalReviews) {
        if (rewardPoints >= 500 || totalReviews >= 25) {
            return "Đại sứ Ẩm thực Sinh viên";
        }
        if (rewardPoints >= 200 || totalReviews >= 10) {
            return "Thổ địa Bách-Kinh-Xây";
        }
        if (rewardPoints >= 80 || totalReviews >= 3) {
            return "Tín đồ Quán ngon";
        }
        return "Tân binh sành ăn";
    }
}
