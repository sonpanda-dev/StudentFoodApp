package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "places")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Restaurant extends BaseEntity {

    @Id
    @Column(name = "place_id", length = 36)
    private String placeId;

    public String getId() {
        return placeId;
    }

    public void setId(String id) {
        this.placeId = id;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "university_id")
    private University university;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(length = 100)
    private String district;

    @Column(length = 100)
    private String ward;

    @Column(length = 100)
    private String city;

    @Column(nullable = false, precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "phone", length = 20)
    private String phone;

    public String getPhoneNumber() {
        return phone;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phone = phoneNumber;
    }

    @Column(name = "website", length = 255)
    private String website;

    @Column(name = "opening_hours", length = 100)
    private String openingHours;

    // Helper to check if the restaurant is open now based on openingHours (e.g., "08:00-22:00")
    public boolean isOpenNow() {
        if (openingHours == null || openingHours.isBlank()) return false;
        try {
            String[] parts = openingHours.split("-");
            if (parts.length != 2) return false;
            java.time.LocalTime start = java.time.LocalTime.parse(parts[0].trim());
            java.time.LocalTime end = java.time.LocalTime.parse(parts[1].trim());
            java.time.LocalTime now = java.time.LocalTime.now();
            if (end.isAfter(start)) {
                return !now.isBefore(start) && !now.isAfter(end);
            } else { // crosses midnight
                return !now.isBefore(start) || !now.isAfter(end);
            }
        } catch (Exception e) {
            return false;
        }
    }

    @Column(name = "type", length = 50)
    private String type; // RESTAURANT, CAFE, STREET_FOOD, CANTEEN, BAKERY, FAST_FOOD

    @Column(name = "spot_type", length = 30)
    @Builder.Default
    private String spotType = "FIXED_SHOP"; // FIXED_SHOP, STREET_STALL, MOBILE_CART

    @Column(name = "landmark_hint", length = 255)
    private String landmarkHint; // Mốc tìm đường cho quán vỉa hè (VD: "Trước cổng phụ UTC, cạnh cây ATM")

    @Column(name = "time_slots", length = 255)
    private String timeSlots; // Khung giờ bán (VD: "MORNING,AFTERNOON" hoặc "EVENING,LATE_NIGHT")

    @Column(name = "live_status", length = 30)
    private String liveStatus; // SELLING_NOW, SOLD_OUT, CLOSED_TODAY

    @Column(name = "live_status_updated_at")
    private java.time.Instant liveStatusUpdatedAt;

    @Column(name = "live_status_reporter_name", length = 100)
    private String liveStatusReporterName;

    public String getEffectiveLiveStatus() {
        if (liveStatus == null || liveStatus.isBlank() || liveStatusUpdatedAt == null) return null;
        // Trạng thái vỉa hè sống có hiệu lực trong 4 tiếng gần nhất
        if (liveStatusUpdatedAt.isBefore(java.time.Instant.now().minus(java.time.Duration.ofHours(4)))) {
            return null;
        }
        return liveStatus;
    }

    @Column(name = "cuisine", length = 255)
    private String cuisine;

    @Column(name = "rating", precision = 3, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal rating = BigDecimal.ZERO;

    public BigDecimal getRatingAverage() {
        return rating;
    }

    public void setRatingAverage(BigDecimal ratingAverage) {
        this.rating = ratingAverage;
    }

    @Column(name = "total_reviews", nullable = false)
    @Builder.Default
    private Integer totalReviews = 0;

    @Column(name = "check_in_count", nullable = false)
    @Builder.Default
    private Integer checkInCount = 0;

    @Column(name = "view_count", nullable = false)
    @Builder.Default
    private Integer viewCount = 0;

    @Column(name = "favorite_count", nullable = false)
    @Builder.Default
    private Integer favoriteCount = 0;

    public Integer getReviewCount() {
        return totalReviews;
    }

    public void setReviewCount(Integer reviewCount) {
        this.totalReviews = reviewCount;
    }

    @Column(name = "min_price", precision = 12, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal minPrice = BigDecimal.ZERO;

    public BigDecimal getPriceMin() {
        return minPrice;
    }

    public void setPriceMin(BigDecimal priceMin) {
        this.minPrice = priceMin;
    }

    @Column(name = "max_price", precision = 12, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal maxPrice = BigDecimal.ZERO;

    @Column(name = "avg_price_per_person", precision = 12, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal avgPricePerPerson = BigDecimal.ZERO;

    public BigDecimal getPriceMax() {
        return maxPrice;
    }

    public void setPriceMax(BigDecimal priceMax) {
        this.maxPrice = priceMax;
    }

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "cover_url", length = 500)
    private String coverUrl;

    @Column(name = "photos", columnDefinition = "TEXT")
    private String photos;

    @Column(name = "amenities", columnDefinition = "JSON")
    private String amenities;

    @Column(name = "student_discount_note", length = 255)
    private String studentDiscountNote;

    @Column(name = "group_friendly", nullable = false)
    @Builder.Default
    private boolean groupFriendly = false;

    @Column(name = "study_friendly", nullable = false)
    @Builder.Default
    private boolean studyFriendly = false;

    @Column(name = "best_for_tags", columnDefinition = "JSON")
    private String bestForTags;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "is_partner", nullable = false)
    @Builder.Default
    private boolean partner = false;

    @Column(name = "verification_status", nullable = false, columnDefinition = "ENUM('PENDING', 'APPROVED', 'REJECTED', 'HIDDEN')")
    @Builder.Default
    private String verificationStatus = "APPROVED"; // PENDING, APPROVED, REJECTED, HIDDEN

    public boolean isVerified() {
        return "APPROVED".equalsIgnoreCase(verificationStatus);
    }

    public void setVerified(boolean verified) {
        this.verificationStatus = verified ? "APPROVED" : "PENDING";
    }

    @Column(name = "source", length = 50)
    @Builder.Default
    private String source = "INTERNAL";

    @Column(name = "external_id", length = 64)
    private String externalId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suggested_by")
    private User suggestedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @Column(name = "review_note", columnDefinition = "TEXT")
    private String reviewNote;
}
