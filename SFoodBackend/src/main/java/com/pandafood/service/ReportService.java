package com.pandafood.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.BusinessException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.report.CreateReportRequest;
import com.pandafood.dto.report.ReportResponse;
import com.pandafood.dto.report.ResolveReportRequest;
import com.pandafood.entity.*;
import com.pandafood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final PostRepository postRepository;
    private final ReviewRepository reviewRepository;
    private final CommentRepository commentRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ==========================================
    // 1. CREATE REPORT (UC-51)
    // ==========================================
    @Transactional
    public ReportResponse createReport(CreateReportRequest request, String currentUserId) {
        User reporter = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        String targetType = request.getTargetType().toUpperCase();
        String targetId = request.getTargetId();

        // 1. Kiểm tra đối tượng bị báo cáo tồn tại
        String targetName = validateAndGetTargetName(targetType, targetId, currentUserId);

        // 2. Chống spam gửi trùng báo cáo
        if (reportRepository.existsByReporterUserIdAndTargetTypeAndTargetIdAndStatus(currentUserId, targetType, targetId, "PENDING")) {
            throw new BusinessException(ErrorCode.DUPLICATE_REPORT);
        }

        String evidenceJson = null;
        if (request.getEvidenceImages() != null && !request.getEvidenceImages().isEmpty()) {
            try {
                evidenceJson = objectMapper.writeValueAsString(request.getEvidenceImages());
            } catch (Exception ignored) {}
        }

        Report report = Report.builder()
                .targetType(targetType)
                .targetId(targetId)
                .reporter(reporter)
                .reportType(request.getReportType().toUpperCase())
                .reportTypeCustom(request.getReportTypeCustom())
                .description(request.getDescription())
                .evidenceImages(evidenceJson)
                .status("PENDING")
                .build();

        Report saved = reportRepository.save(report);
        log.info("User {} created report #{} for {} {}", currentUserId, saved.getReportId(), targetType, targetId);

        // Chống review giả / spam: nếu bài REVIEW bị >= 3 sinh viên khác nhau báo cáo PENDING -> tạm ẩn chờ Admin duyệt
        if ("REVIEW".equals(targetType)) {
            long pendingDistinctReporters = reportRepository.countDistinctReportersByTargetAndStatus("REVIEW", targetId, "PENDING");
            if (pendingDistinctReporters >= 3) {
                reviewRepository.findById(targetId).ifPresent(review -> {
                    if (review.isActive()) {
                        review.setActive(false);
                        reviewRepository.save(review);
                        recalculatePlaceRatingSafe(review.getRestaurant());
                        log.warn("Auto-moderation: Temporarily hidden review {} after {} distinct pending reports",
                                targetId, pendingDistinctReporters);
                    }
                });
            }
        }

        return toReportResponse(saved, targetName);
    }

    // ==========================================
    // 2. GET REPORTS (UC-51)
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<ReportResponse> getReports(String status, String targetType, Pageable pageable) {
        Page<Report> page;

        if (status != null && !status.isBlank() && targetType != null && !targetType.isBlank()) {
            page = reportRepository.findByTargetTypeAndStatusOrderByCreatedAtDesc(targetType.toUpperCase(), status.toUpperCase(), pageable);
        } else if (status != null && !status.isBlank()) {
            page = reportRepository.findByStatusOrderByCreatedAtDesc(status.toUpperCase(), pageable);
        } else if (targetType != null && !targetType.isBlank()) {
            page = reportRepository.findByTargetTypeOrderByCreatedAtDesc(targetType.toUpperCase(), pageable);
        } else {
            page = reportRepository.findAllByOrderByCreatedAtDesc(pageable);
        }

        List<ReportResponse> content = page.getContent().stream()
                .map(r -> toReportResponse(r, null))
                .collect(Collectors.toList());

        return PageResponse.<ReportResponse>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isLast(page.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<ReportResponse> getUserReports(String userId, Pageable pageable) {
        Page<Report> page = reportRepository.findByReporterUserIdOrderByCreatedAtDesc(userId, pageable);
        List<ReportResponse> content = page.getContent().stream()
                .map(r -> toReportResponse(r, null))
                .collect(Collectors.toList());

        return PageResponse.<ReportResponse>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isLast(page.isLast())
                .build();
    }

    // ==========================================
    // 3. GET REPORT DETAIL
    // ==========================================
    @Transactional(readOnly = true)
    public ReportResponse getReportDetail(Long reportId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REPORT_NOT_FOUND));
        return toReportResponse(report, null);
    }

    // ==========================================
    // 4. RESOLVE REPORT (UC-51)
    // ==========================================
    @Transactional
    public ReportResponse resolveReport(Long reportId, ResolveReportRequest request, String adminId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REPORT_NOT_FOUND));

        if ("RESOLVED".equalsIgnoreCase(report.getStatus()) || "REJECTED".equalsIgnoreCase(report.getStatus())) {
            throw new BusinessException(ErrorCode.REPORT_ALREADY_RESOLVED);
        }

        String action = request.getAction().toUpperCase();
        if (!"RESOLVED".equals(action) && !"REJECTED".equals(action)) {
            throw new BusinessException(ErrorCode.INVALID_ACTION);
        }

        report.setStatus(action);
        report.setAdminNote(request.getAdminNote());
        report.setReviewedBy(adminId);
        report.setResolvedAt(Instant.now());
        if (request.getResolutionAction() != null && !request.getResolutionAction().isBlank()) {
            report.setResolutionAction(request.getResolutionAction().toUpperCase());
        }

        // Áp dụng chế tài nếu RESOLVED
        if ("RESOLVED".equals(action)) {
            applyModerationPenalty(report);
        }

        Report saved = reportRepository.save(report);
        log.info("Admin {} resolved report #{} with action {}", adminId, reportId, action);
        return toReportResponse(saved, null);
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================
    private String validateAndGetTargetName(String targetType, String targetId, String currentUserId) {
        switch (targetType) {
            case "PLACE":
                Restaurant r = restaurantRepository.findById(targetId)
                        .orElseThrow(() -> new BusinessException(ErrorCode.TARGET_NOT_FOUND));
                return r.getName();
            case "USER":
                if (targetId.equals(currentUserId)) {
                    throw new BusinessException(ErrorCode.CANNOT_REPORT_SELF);
                }
                User u = userRepository.findById(targetId)
                        .orElseThrow(() -> new BusinessException(ErrorCode.TARGET_NOT_FOUND));
                return u.getFullName();
            case "POST":
                Post p = postRepository.findById(targetId)
                        .orElseThrow(() -> new BusinessException(ErrorCode.TARGET_NOT_FOUND));
                return "Bài viết của " + (p.getUser() != null ? p.getUser().getFullName() : "N/A");
            case "REVIEW":
                Review rev = reviewRepository.findById(targetId)
                        .orElseThrow(() -> new BusinessException(ErrorCode.TARGET_NOT_FOUND));
                if (rev.getUser() != null && currentUserId.equals(rev.getUser().getUserId())) {
                    throw new BusinessException(ErrorCode.CANNOT_REPORT_SELF);
                }
                return "Đánh giá của " + (rev.getUser() != null ? rev.getUser().getFullName() : "N/A");
            case "COMMENT":
                Comment c = commentRepository.findById(targetId)
                        .orElseThrow(() -> new BusinessException(ErrorCode.TARGET_NOT_FOUND));
                return "Bình luận của " + (c.getUser() != null ? c.getUser().getFullName() : "N/A");
            default:
                throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }
    }

    private void applyModerationPenalty(Report report) {
        try {
            String targetType = report.getTargetType() != null ? report.getTargetType().toUpperCase() : "";
            String action = report.getResolutionAction() != null ? report.getResolutionAction().toUpperCase() : "";

            if ("PLACE".equals(targetType)
                    && ("CLOSED".equals(report.getReportType())
                    || "PLACE_HIDDEN".equals(action)
                    || "PLACE_DELETED".equals(action))) {
                restaurantRepository.findById(report.getTargetId()).ifPresent(place -> {
                    place.setActive(false);
                    place.setVerificationStatus("HIDDEN");
                    restaurantRepository.save(place);
                    log.info("Moderation: Soft-hidden restaurant {}", place.getPlaceId());
                });
            } else if ("POST".equals(targetType)
                    && ("CONTENT_HIDDEN".equals(action) || "CONTENT_DELETED".equals(action) || "POST_HIDDEN".equals(action))) {
                postRepository.findById(report.getTargetId()).ifPresent(post -> {
                    post.setIsActive(false);
                    postRepository.save(post);
                    log.info("Moderation: Soft-hidden post {}", post.getPostId());
                });
            } else if ("COMMENT".equals(targetType)
                    && ("CONTENT_HIDDEN".equals(action) || "CONTENT_DELETED".equals(action) || "COMMENT_HIDDEN".equals(action))) {
                commentRepository.findById(report.getTargetId()).ifPresent(comment -> {
                    if (!comment.isDeleted()) {
                        comment.setDeleted(true);
                        commentRepository.save(comment);
                        if ("POST".equalsIgnoreCase(comment.getTargetType()) && comment.getTargetId() != null) {
                            postRepository.findById(comment.getTargetId()).ifPresent(post -> {
                                post.setCommentCount(Math.max(0, (post.getCommentCount() != null ? post.getCommentCount() : 0) - 1));
                                postRepository.save(post);
                            });
                        }
                        log.info("Moderation: Soft-deleted comment {}", comment.getCommentId());
                    }
                });
            } else if ("REVIEW".equals(targetType)
                    && ("CONTENT_HIDDEN".equals(action) || "CONTENT_DELETED".equals(action) || "REVIEW_HIDDEN".equals(action))) {
                reviewRepository.findById(report.getTargetId()).ifPresent(review -> {
                    review.setActive(false);
                    reviewRepository.save(review);
                    recalculatePlaceRatingSafe(review.getRestaurant());
                    log.info("Moderation: Soft-hidden review {}", review.getReviewId());
                });
            }
        } catch (Exception e) {
            log.warn("Failed to apply penalty for report #{}: {}", report.getReportId(), e.getMessage());
        }
    }

    private void recalculatePlaceRatingSafe(Restaurant restaurant) {
        if (restaurant == null || restaurant.getPlaceId() == null) return;
        Double avg = reviewRepository.calculateAverageRating(restaurant.getPlaceId());
        Long total = reviewRepository.countActiveReviews(restaurant.getPlaceId());
        restaurant.setRating(avg != null ? BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        restaurant.setTotalReviews(total != null ? total.intValue() : 0);
        restaurantRepository.save(restaurant);
    }

    private ReportResponse toReportResponse(Report r, String targetName) {
        List<String> images = parseJsonArray(r.getEvidenceImages());
        return ReportResponse.builder()
                .reportId(r.getReportId())
                .targetType(r.getTargetType())
                .targetId(r.getTargetId())
                .targetName(targetName)
                .reportedByUserId(r.getReporter() != null ? r.getReporter().getUserId() : null)
                .reporterName(r.getReporter() != null ? r.getReporter().getFullName() : null)
                .reportType(r.getReportType())
                .reportTypeCustom(r.getReportTypeCustom())
                .description(r.getDescription())
                .evidenceImages(images)
                .status(r.getStatus())
                .reviewedBy(r.getReviewedBy())
                .adminNote(r.getAdminNote())
                .resolutionAction(r.getResolutionAction())
                .resolvedAt(r.getResolvedAt())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    private List<String> parseJsonArray(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
