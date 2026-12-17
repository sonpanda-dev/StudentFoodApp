package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "place_edit_suggestions", indexes = {
        @Index(name = "idx_edit_sug_place", columnList = "place_id, status"),
        @Index(name = "idx_edit_sug_user", columnList = "suggested_by"),
        @Index(name = "idx_edit_sug_status", columnList = "status, created_at")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceEditSuggestion extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "edit_suggestion_id")
    private Long editSuggestionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id", nullable = false)
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suggested_by", nullable = false)
    private User suggestedBy;

    @Column(name = "new_place_name", length = 255)
    private String newPlaceName;

    @Column(name = "new_address", length = 255)
    private String newAddress;

    @Column(name = "new_latitude", precision = 10, scale = 8)
    private BigDecimal newLatitude;

    @Column(name = "new_longitude", precision = 11, scale = 8)
    private BigDecimal newLongitude;

    @Column(name = "new_phone", length = 20)
    private String newPhone;

    @Column(name = "new_website", length = 255)
    private String newWebsite;

    @Column(name = "new_opening_hours", length = 100)
    private String newOpeningHours;

    @Column(name = "new_price_range", length = 100)
    private String newPriceRange;

    @Column(name = "new_cuisine", length = 100)
    private String newCuisine;

    @Column(name = "new_description", columnDefinition = "TEXT")
    private String newDescription;

    @Column(name = "new_place_type", length = 50)
    private String newPlaceType;

    @Column(name = "new_images_json", columnDefinition = "JSON")
    private String newImagesJson;

    @Column(name = "new_osm_tags_json", columnDefinition = "JSON")
    private String newOsmTagsJson;

    @Column(name = "edit_reason", columnDefinition = "TEXT")
    private String editReason;

    @Column(nullable = false, columnDefinition = "ENUM('PENDING', 'APPROVED', 'REJECTED', 'REQUEST_MORE_INFO')")
    @Builder.Default
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED, REQUEST_MORE_INFO

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @Column(name = "review_note", columnDefinition = "TEXT")
    private String reviewNote;

    @Column(name = "applied_at")
    private Instant appliedAt;
}
