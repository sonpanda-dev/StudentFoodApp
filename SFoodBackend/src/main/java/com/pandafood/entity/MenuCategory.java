package com.pandafood.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "menu_categories")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuCategory implements Serializable {

    @Id
    @Column(name = "menu_category_id", length = 36)
    private String menuCategoryId;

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

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = false)
    @Builder.Default
    private List<MenuItem> items = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Transient
    private Instant updatedAt;
}
