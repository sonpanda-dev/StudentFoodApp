package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "place_claims")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceClaim extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "claim_id")
    private Integer claimId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id", nullable = false)
    private Restaurant restaurant;

    public Restaurant getPlace() {
        return restaurant;
    }

    public void setPlace(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    @Column(name = "place_name", length = 255)
    private String placeName;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "proof_image", nullable = false, length = 500)
    private String proofImage;

    @Column(name = "proof_images", columnDefinition = "TEXT")
    private String proofImages;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(nullable = false, columnDefinition = "ENUM('PENDING', 'APPROVED', 'REJECTED')")
    @Builder.Default
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED

    @Column(name = "reviewed_by", length = 36)
    private String reviewedBy;

    @Column(name = "reject_reason", length = 255)
    private String rejectReason;

    // ==========================================
    // Backward compatibility aliases & transient fields
    // ==========================================
    @Transient
    private String idCardUrl;

    @Transient
    private String facadePhotoUrl;

    public String getLicenseUrl() {
        return proofImage;
    }

    public void setLicenseUrl(String licenseUrl) {
        this.proofImage = licenseUrl;
    }

    public String getAdditionalNotes() {
        return note;
    }

    public void setAdditionalNotes(String additionalNotes) {
        this.note = additionalNotes;
    }

    public String getAdminId() {
        return reviewedBy;
    }

    public void setAdminId(String adminId) {
        this.reviewedBy = adminId;
    }

    public String getAdminNotes() {
        return rejectReason;
    }

    public void setAdminNotes(String adminNotes) {
        this.rejectReason = adminNotes;
    }

    public Instant getSubmittedAt() {
        return getCreatedAt();
    }

    public void setSubmittedAt(Instant submittedAt) {
        setCreatedAt(submittedAt);
    }

    public Instant getReviewedAt() {
        return getUpdatedAt();
    }

    public void setReviewedAt(Instant reviewedAt) {
        setUpdatedAt(reviewedAt);
    }
}
