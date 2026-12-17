package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Bảng tin Ưu đãi / Deal tại quán dành cho sinh viên (O2O thông tin thực tế, không gắn giỏ hàng).
 */
@Entity
@Table(name = "promotions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Promotion extends BaseEntity {

    @Id
    @Column(name = "promo_id", length = 36)
    private String promoId;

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

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "deal_tag", length = 60)
    private String dealTag;

    @Column(name = "condition_text", length = 255)
    private String conditionText;

    @Column(name = "promo_code", length = 50)
    private String promoCode;

    @Column(name = "discount_type", nullable = false, length = 30)
    @Builder.Default
    private String discountType = "INFO"; // INFO, PERCENT, FIXED, FREEBIE, COMBO

    @Column(name = "discount_value", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal discountValue = BigDecimal.ZERO;

    @Column(name = "min_order_value", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal minOrderValue = BigDecimal.ZERO;

    @Column(name = "quantity", nullable = false)
    @Builder.Default
    private Integer quantity = 0;

    @Column(name = "used_count", nullable = false)
    @Builder.Default
    private Integer usedCount = 0;

    @Column(name = "confirm_count", nullable = false)
    @Builder.Default
    private Integer confirmCount = 0;

    @Column(name = "report_expired_count", nullable = false)
    @Builder.Default
    private Integer reportExpiredCount = 0;

    @Column(name = "save_count", nullable = false)
    @Builder.Default
    private Integer saveCount = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "start_date")
    private Instant startDate;

    @Column(name = "end_date")
    private Instant endDate;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "approval_status", length = 20)
    @Builder.Default
    private String approvalStatus = "APPROVED"; // PENDING, APPROVED, REJECTED

    @Column(name = "reviewed_by", length = 36)
    private String reviewedBy;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    // Compatibility aliases
    public String getCode() {
        return promoCode;
    }

    public void setCode(String code) {
        this.promoCode = code;
    }

    public Integer getUsageLimit() {
        return quantity;
    }

    public void setUsageLimit(Integer usageLimit) {
        this.quantity = usageLimit;
    }
}
