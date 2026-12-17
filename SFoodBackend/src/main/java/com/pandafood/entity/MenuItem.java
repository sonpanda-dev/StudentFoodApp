package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "menu_items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItem extends BaseEntity {

    @Id
    @Column(name = "item_id", length = 36)
    private String itemId;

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
    @JoinColumn(name = "menu_category_id")
    private MenuCategory category;

    @Column(name = "item_name", nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "original_price", precision = 12, scale = 2)
    private BigDecimal originalPrice;
    @Column(name = "discount_percent", nullable = false)
    @Builder.Default
    private int discountPercent = 0;
    @Column(name = "media_urls", columnDefinition = "JSON")
    private String mediaUrls;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "sold_count", nullable = false)
    @Builder.Default
    private Integer soldCount = 0;

    @Column(name = "recommend_count", nullable = false)
    @Builder.Default
    private Integer recommendCount = 0;

    @Column(name = "is_signature", nullable = false)
    @Builder.Default
    private boolean signature = false;

    @Column(name = "is_available", nullable = false)
    @Builder.Default
    private boolean available = true;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    // Compatibility aliases
    public String getPhotoUrl() {
        return imageUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.imageUrl = photoUrl;
    }

    public BigDecimal getDiscountPrice() {
        return originalPrice;
    }

    public void setDiscountPrice(BigDecimal discountPrice) {
        this.originalPrice = discountPrice;
    }
}
