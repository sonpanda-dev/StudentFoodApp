package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Model Report: Báo cáo vi phạm (Review, Post, Comment).
 */
public class Report implements Serializable {

    public enum ReportTargetType {
        REVIEW, POST, COMMENT
    }

    public enum ReportStatus {
        PENDING, RESOLVED, REJECTED
    }

    private String reportId;
    private String userId;       // Người báo cáo
    private String targetId;     // Đối tượng bị báo cáo (ReviewId, PostId, CommentId)
    private ReportTargetType targetType;   // REVIEW, POST, COMMENT
    private String reason;
    private ReportStatus status;       // PENDING, RESOLVED, REJECTED
    private long createdAt;

    public Report() {
        this.createdAt = System.currentTimeMillis();
        this.status = ReportStatus.PENDING;
    }

    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }

    public ReportTargetType getTargetType() { return targetType; }
    public void setTargetType(ReportTargetType targetType) { this.targetType = targetType; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public ReportStatus getStatus() { return status; }
    public void setStatus(ReportStatus status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
