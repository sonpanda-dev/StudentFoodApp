package com.example.studentfood.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "place_claim",
        foreignKeys = {

                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "owner_id",
                        onDelete = ForeignKey.CASCADE
                ),

                @ForeignKey(
                        entity = PlaceEntity.class,
                        parentColumns = "placeId",
                        childColumns = "place_id",
                        onDelete = ForeignKey.CASCADE
                ),

                @ForeignKey(
                        entity = AdminEntity.class,
                        parentColumns = "userId",
                        childColumns = "reviewed_by",
                        onDelete = ForeignKey.SET_NULL
                )
        },
        indices = {

                // idx_claim_owner
                @Index(value = {"owner_id"}),

                // idx_claim_place
                @Index(value = {"place_id"}),

                // idx_claim_status
                @Index(value = {"status"}),

                // idx_claim_status_time
                @Index(value = {"status", "created_at"}),

                // idx_claim_reviewed_by
                @Index(value = {"reviewed_by"}),

                // idx_claim_owner_place
                @Index(value = {"owner_id", "place_id"})
        }
)
public class PlaceClaimEntity {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "claim_id")
    private int claimId;

    @ColumnInfo(name = "owner_id")
    private String ownerId;

    @ColumnInfo(name = "place_id")
    private String placeId;

    @ColumnInfo(name = "note")
    private String note;

    @ColumnInfo(name = "status")
    private String status;

    @ColumnInfo(name = "reviewed_by")
    private String reviewedBy;

    @ColumnInfo(name = "reject_reason")
    private String rejectReason;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    @ColumnInfo(name = "updated_at")
    private long updatedAt;

    public PlaceClaimEntity() {
    }

    public int getClaimId() {
        return claimId;
    }

    public void setClaimId(int claimId) {
        this.claimId = claimId;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}