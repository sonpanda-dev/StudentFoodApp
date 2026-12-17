package com.pandafood.dto.report;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportResponse {

    private Long reportId;
    private String targetType;
    private String targetId;
    private String targetName;
    private String reportedByUserId;
    private String reporterName;
    private String reportType;
    private String reportTypeCustom;
    private String description;
    private List<String> evidenceImages;
    private String status; // PENDING, REVIEWING, RESOLVED, REJECTED
    private String reviewedBy;
    private String adminNote;
    private String resolutionAction;
    private Instant resolvedAt;
    private Instant createdAt;
    private Instant updatedAt;
}
