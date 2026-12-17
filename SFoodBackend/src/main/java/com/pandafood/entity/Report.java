package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "reports")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Report extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Long reportId;

    @Column(name = "target_type", nullable = false, columnDefinition = "ENUM('PLACE', 'USER', 'POST', 'REVIEW', 'COMMENT')")
    private String targetType; // PLACE, USER, POST, REVIEW, COMMENT

    @Column(name = "target_id", nullable = false, length = 36)
    private String targetId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_by", nullable = false)
    private User reporter;

    @Column(name = "report_type", nullable = false, columnDefinition = "ENUM('CLOSED', 'WRONG_LOCATION', 'WRONG_NAME', 'INCORRECT_INFO', 'DUPLICATE', 'SPAM', 'HARASSMENT', 'FAKE_ACCOUNT', 'SCAM', 'INAPPROPRIATE_CONTENT', 'OTHER')")
    private String reportType; // CLOSED, WRONG_LOCATION, WRONG_NAME, INCORRECT_INFO, DUPLICATE, SPAM, OTHER

    public String getReason() {
        return reportType;
    }

    public void setReason(String reason) {
        this.reportType = reason;
    }

    @Column(name = "report_type_custom", length = 255)
    private String reportTypeCustom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "evidence_images", columnDefinition = "JSON")
    private String evidenceImages;

    @Column(nullable = false, columnDefinition = "ENUM('PENDING', 'REVIEWING', 'RESOLVED', 'REJECTED')")
    @Builder.Default
    private String status = "PENDING"; // PENDING, REVIEWING, RESOLVED, REJECTED

    @Column(name = "reviewed_by", length = 36)
    private String reviewedBy;

    public String getAdminId() {
        return reviewedBy;
    }

    public void setAdminId(String adminId) {
        this.reviewedBy = adminId;
    }

    @Column(name = "admin_note", columnDefinition = "TEXT")
    private String adminNote;

    @Column(name = "resolution_action", columnDefinition = "ENUM('PLACE_UPDATED', 'PLACE_HIDDEN', 'PLACE_DELETED', 'DUPLICATE_MERGED', 'USER_WARNED', 'USER_SUSPENDED', 'USER_BANNED', 'CONTENT_HIDDEN', 'CONTENT_DELETED', 'REPORT_IGNORED')")
    private String resolutionAction;

    @Column(name = "resolved_at")
    private Instant resolvedAt;
}
