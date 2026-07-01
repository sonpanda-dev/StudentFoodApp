package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "reports",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"userId", "targetId", "targetType"}, unique = true),
                @Index(value = {"status"}, name = "idx_report_status"),
                @Index(value = {"targetId"}, name = "idx_report_target"),
                @Index(value = {"userId"}, name = "idx_report_user")
        }
)
public class ReportEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "reportId")
    private String reportId;

    @NonNull
    @ColumnInfo(name = "userId")
    private String userId;

    @NonNull
    @ColumnInfo(name = "targetId")
    private String targetId;

    @NonNull
    @ColumnInfo(name = "targetType")
    private String targetType; // REVIEW, POST, COMMENT

    @NonNull
    @ColumnInfo(name = "reason")
    private String reason;

    @ColumnInfo(name = "status")
    private String status; // PENDING, RESOLVED, REJECTED

    @ColumnInfo(name = "createdAt")
    private long createdAt;

    public ReportEntity() {}

    @NonNull
    public String getReportId() { return reportId; }
    public void setReportId(@NonNull String reportId) { this.reportId = reportId; }

    @NonNull
    public String getUserId() { return userId; }
    public void setUserId(@NonNull String userId) { this.userId = userId; }

    @NonNull
    public String getTargetId() { return targetId; }
    public void setTargetId(@NonNull String targetId) { this.targetId = targetId; }

    @NonNull
    public String getTargetType() { return targetType; }
    public void setTargetType(@NonNull String targetType) { this.targetType = targetType; }

    @NonNull
    public String getReason() { return reason; }
    public void setReason(@NonNull String reason) { this.reason = reason; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
