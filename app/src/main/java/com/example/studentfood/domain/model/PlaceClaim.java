package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Model PlaceClaim: Yêu cầu xác nhận chủ sở hữu quán ăn.
 */
public class PlaceClaim implements Serializable {

    private int claimId;       // SQLite sử dụng INTEGER PRIMARY KEY AUTOINCREMENT
    private String ownerId;    // userId của người yêu cầu
    private String placeId;
    private String proofImage; // URL/Path ảnh minh chứng (giấy phép kinh doanh,...)
    private String note;
    private String status;     // PENDING, APPROVED, REJECTED
    private String reviewedBy; // userId (Admin) đã duyệt
    private String rejectReason;
    private long createdAt;
    private long updatedAt;

    public PlaceClaim() {
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
        this.status = "PENDING";
    }

    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }

    public String getProofImage() { return proofImage; }
    public void setProofImage(String proofImage) { this.proofImage = proofImage; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }

    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
