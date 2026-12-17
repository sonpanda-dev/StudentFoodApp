package com.pandafood.dto.owner;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceClaimResponse {

    private Integer claimId;
    private String ownerId;
    private String ownerName;
    private String placeId;
    private String placeName;
    private String address;
    private String phone;
    private String proofImage;
    private List<String> proofImages;
    private String note;
    private String status; // PENDING, APPROVED, REJECTED
    private String reviewedBy;
    private String rejectReason;
    private Instant createdAt;
    private Instant updatedAt;

    // Backward compatibility aliases
    public String getLicenseUrl() {
        return proofImage;
    }

    public String getAdditionalNotes() {
        return note;
    }

    public String getAdminId() {
        return reviewedBy;
    }

    public String getAdminNotes() {
        return rejectReason;
    }

    public Instant getSubmittedAt() {
        return createdAt;
    }

    public Instant getReviewedAt() {
        return updatedAt;
    }
}
