package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "food_buddy_requests")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodBuddyRequest extends BaseEntity {

    @Id
    @Column(name = "request_id", length = 36)
    private String requestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "university_id")
    private University university;

    @Transient
    private Restaurant restaurant;

    public Restaurant getPlace() {
        return restaurant;
    }

    public void setPlace(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    @Column(name = "meal_type", nullable = false, columnDefinition = "ENUM('LUNCH', 'DINNER', 'SNACK', 'COFFEE')")
    private String mealType; // LUNCH, DINNER, SNACK, COFFEE

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    @Column(length = 255)
    private String location;

    @Column(nullable = false, columnDefinition = "ENUM('FINDING', 'MATCHED', 'EXPIRED')")
    @Builder.Default
    private String status = "FINDING"; // FINDING, MATCHED, EXPIRED

    @Column(name = "interested_user_ids", columnDefinition = "JSON")
    private String interestedUserIds; // JSON array of user IDs

    @Transient
    private Instant proposedTime;

    @Transient
    private BigDecimal budgetMin;

    @Transient
    private BigDecimal budgetMax;

    @Transient
    private String note;
}
