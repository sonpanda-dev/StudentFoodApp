package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "foodie_meetups")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodieMeetup implements Serializable {

    @Id
    @Column(name = "meetup_id", length = 36)
    private String meetupId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "squad_id", nullable = false)
    private FoodieSquad squad;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id")
    private Restaurant restaurant;

    public Restaurant getPlace() {
        return restaurant;
    }

    public void setPlace(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "date_time", nullable = false, length = 100)
    private String dateTime;

    @Column(name = "target_members", nullable = false)
    @Builder.Default
    private Integer targetMembers = 4;

    @Column(nullable = false, columnDefinition = "ENUM('OPEN', 'FULL', 'COMPLETED', 'CANCELLED')")
    @Builder.Default
    private String status = "OPEN"; // OPEN, FULL, COMPLETED, CANCELLED

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Transient
    private Instant updatedAt;
}
