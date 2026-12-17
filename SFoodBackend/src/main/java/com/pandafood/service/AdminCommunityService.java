package com.pandafood.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.BusinessException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.notification.NotificationCreateRequest;
import com.pandafood.entity.*;
import com.pandafood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminCommunityService {

    private static final List<String> COMMUNITY_REPORT_TARGETS = List.of("POST", "COMMENT", "REVIEW");

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final FoodieSquadRepository foodieSquadRepository;
    private final FoodBuddyRequestRepository foodBuddyRequestRepository;
    private final FoodBuddyInterestRepository foodBuddyInterestRepository;
    private final ReportRepository reportRepository;
    private final ReviewRepository reviewRepository;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    // ==========================================
    // 1. COMMUNITY MODERATION OVERVIEW STATS
    // ==========================================
    @Transactional(readOnly = true)
    public Map<String, Object> getOverview() {
        List<Post> allPosts = postRepository.findAll();
        long totalPosts = allPosts.size();
        long activePosts = allPosts.stream().filter(p -> Boolean.TRUE.equals(p.getIsActive())).count();
        long hiddenPosts = totalPosts - activePosts;
        long videoPosts = allPosts.stream().filter(this::hasVideoMedia).count();

        List<Comment> allComments = commentRepository.findAll();
        long totalComments = allComments.size();
        long hiddenComments = allComments.stream().filter(Comment::isDeleted).count();
        long activeComments = totalComments - hiddenComments;

        List<FoodieSquad> allSquads = foodieSquadRepository.findAll();
        long totalSquads = allSquads.size();
        long activeSquads = allSquads.stream().filter(s -> Boolean.TRUE.equals(s.getIsActive())).count();
        long hiddenSquads = totalSquads - activeSquads;

        List<FoodBuddyRequest> allBuddies = foodBuddyRequestRepository.findAll();
        long totalFoodBuddies = allBuddies.size();
        long activeFoodBuddies = allBuddies.stream()
                .filter(b -> "FINDING".equalsIgnoreCase(b.getStatus()))
                .count();

        long pendingCommunityReports = reportRepository.countByStatusAndTargetTypeIn("PENDING", COMMUNITY_REPORT_TARGETS);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalPosts", totalPosts);
        result.put("activePosts", activePosts);
        result.put("hiddenPosts", hiddenPosts);
        result.put("videoPosts", videoPosts);
        result.put("totalComments", totalComments);
        result.put("activeComments", activeComments);
        result.put("hiddenComments", hiddenComments);
        result.put("totalSquads", totalSquads);
        result.put("activeSquads", activeSquads);
        result.put("hiddenSquads", hiddenSquads);
        result.put("totalFoodBuddies", totalFoodBuddies);
        result.put("activeFoodBuddies", activeFoodBuddies);
        result.put("pendingCommunityReports", pendingCommunityReports);
        return result;
    }

    // ==========================================
    // 2. POSTS MODERATION
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getPosts(
            String search,
            String status,
            String mediaType,
            int page,
            int size
    ) {
        String normalizedSearch = normalize(search);
        String statusFilter = status != null ? status.trim().toUpperCase(Locale.ROOT) : "ALL";
        String mediaFilter = mediaType != null ? mediaType.trim().toUpperCase(Locale.ROOT) : "ALL";

        List<Post> all = postRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        List<Post> filtered = all.stream()
                .filter(p -> {
                    boolean active = Boolean.TRUE.equals(p.getIsActive());
                    if ("ACTIVE".equals(statusFilter) && !active) return false;
                    if ("HIDDEN".equals(statusFilter) && active) return false;

                    List<String> media = parseJsonList(p.getMediaUrls());
                    boolean isVideo = hasVideoMedia(p, media);
                    boolean hasImage = !isVideo && !media.isEmpty();

                    if ("VIDEO".equals(mediaFilter) && !isVideo) return false;
                    if ("IMAGE".equals(mediaFilter) && !hasImage) return false;
                    if ("TEXT".equals(mediaFilter) && (isVideo || hasImage)) return false;

                    if (normalizedSearch.isEmpty()) return true;
                    return containsNormalized(p.getTitle(), normalizedSearch)
                            || containsNormalized(p.getContent(), normalizedSearch)
                            || (p.getUser() != null && (containsNormalized(p.getUser().getFullName(), normalizedSearch)
                                || containsNormalized(p.getUser().getUsername(), normalizedSearch)
                                || containsNormalized(p.getUser().getEmail(), normalizedSearch)))
                            || (p.getUniversity() != null && (containsNormalized(p.getUniversity().getName(), normalizedSearch)
                                || containsNormalized(p.getUniversity().getShortName(), normalizedSearch)))
                            || (p.getRestaurant() != null && containsNormalized(p.getRestaurant().getName(), normalizedSearch));
                })
                .collect(Collectors.toList());

        return paginateList(filtered, page, size, this::toAdminPostMap);
    }

    @Transactional
    public Map<String, Object> updatePostStatus(String postId, boolean active, String reason, String adminId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));

        post.setIsActive(active);
        Post saved = postRepository.save(post);
        log.info("Admin {} set post {} active={} reason={}", adminId, postId, active, reason);

        if (!active && post.getUser() != null && !post.getUser().getUserId().equals(adminId)) {
            sendModerationNotification(
                    post.getUser().getUserId(),
                    adminId,
                    "Bài viết cộng đồng đã bị ẩn",
                    buildModerationReasonText("Bài viết của bạn đã bị quản trị viên ẩn khỏi cộng đồng.", reason),
                    "POST",
                    postId
            );
        }

        return toAdminPostMap(saved);
    }

    @Transactional
    public void deletePostPermanently(String postId, String adminId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));

        List<Comment> comments = commentRepository.findAll().stream()
                .filter(c -> "POST".equalsIgnoreCase(c.getTargetType()) && postId.equals(c.getTargetId()))
                .collect(Collectors.toList());
        if (!comments.isEmpty()) {
            // Clear parent references first to avoid self-FK constraint errors
            for (Comment c : comments) {
                c.setParentComment(null);
            }
            commentRepository.saveAll(comments);
            commentRepository.deleteAll(comments);
        }

        postRepository.delete(post);
        log.info("Admin {} permanently deleted post {}", adminId, postId);
    }

    // ==========================================
    // 3. COMMENTS MODERATION
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getComments(
            String search,
            String status,
            String targetType,
            int page,
            int size
    ) {
        String normalizedSearch = normalize(search);
        String statusFilter = status != null ? status.trim().toUpperCase(Locale.ROOT) : "ALL";
        String targetFilter = targetType != null ? targetType.trim().toUpperCase(Locale.ROOT) : "ALL";

        List<Comment> all = commentRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        List<Comment> filtered = all.stream()
                .filter(c -> {
                    boolean deleted = c.isDeleted();
                    if ("ACTIVE".equals(statusFilter) && deleted) return false;
                    if ("HIDDEN".equals(statusFilter) && !deleted) return false;

                    if (!"ALL".equals(targetFilter) && !targetFilter.equalsIgnoreCase(c.getTargetType())) {
                        return false;
                    }

                    if (normalizedSearch.isEmpty()) return true;
                    return containsNormalized(c.getContent(), normalizedSearch)
                            || (c.getUser() != null && (containsNormalized(c.getUser().getFullName(), normalizedSearch)
                                || containsNormalized(c.getUser().getUsername(), normalizedSearch)
                                || containsNormalized(c.getUser().getEmail(), normalizedSearch)));
                })
                .collect(Collectors.toList());

        return paginateList(filtered, page, size, this::toAdminCommentMap);
    }

    @Transactional
    public Map<String, Object> updateCommentStatus(String commentId, boolean deleted, String reason, String adminId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));

        boolean previousDeleted = comment.isDeleted();
        if (previousDeleted != deleted) {
            comment.setDeleted(deleted);
            commentRepository.save(comment);

            if ("POST".equalsIgnoreCase(comment.getTargetType()) && comment.getTargetId() != null) {
                postRepository.findById(comment.getTargetId()).ifPresent(post -> {
                    int current = post.getCommentCount() != null ? post.getCommentCount() : 0;
                    post.setCommentCount(deleted ? Math.max(0, current - 1) : current + 1);
                    postRepository.save(post);
                });
            }
        }

        log.info("Admin {} set comment {} deleted={} reason={}", adminId, commentId, deleted, reason);

        if (deleted && comment.getUser() != null && !comment.getUser().getUserId().equals(adminId)) {
            sendModerationNotification(
                    comment.getUser().getUserId(),
                    adminId,
                    "Bình luận đã bị ẩn",
                    buildModerationReasonText("Một bình luận của bạn đã bị quản trị viên ẩn do vi phạm tiêu chuẩn cộng đồng.", reason),
                    "POST".equalsIgnoreCase(comment.getTargetType()) ? "POST" : "REVIEW",
                    comment.getTargetId()
            );
        }

        return toAdminCommentMap(comment);
    }

    // ==========================================
    // 4. FOODIE SQUADS MODERATION
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getSquads(
            String search,
            String status,
            int page,
            int size
    ) {
        String normalizedSearch = normalize(search);
        String statusFilter = status != null ? status.trim().toUpperCase(Locale.ROOT) : "ALL";

        List<FoodieSquad> all = foodieSquadRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        List<FoodieSquad> filtered = all.stream()
                .filter(s -> {
                    boolean active = Boolean.TRUE.equals(s.getIsActive());
                    if ("ACTIVE".equals(statusFilter) && !active) return false;
                    if ("HIDDEN".equals(statusFilter) && active) return false;

                    if (normalizedSearch.isEmpty()) return true;
                    return containsNormalized(s.getName(), normalizedSearch)
                            || containsNormalized(s.getDescription(), normalizedSearch)
                            || (s.getCreator() != null && containsNormalized(s.getCreator().getFullName(), normalizedSearch))
                            || (s.getUniversity() != null && containsNormalized(s.getUniversity().getName(), normalizedSearch));
                })
                .collect(Collectors.toList());

        return paginateList(filtered, page, size, this::toAdminSquadMap);
    }

    @Transactional
    public Map<String, Object> updateSquadStatus(String squadId, boolean active, String reason, String adminId) {
        FoodieSquad squad = foodieSquadRepository.findById(squadId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SQUAD_NOT_FOUND));

        squad.setIsActive(active);
        FoodieSquad saved = foodieSquadRepository.save(squad);
        log.info("Admin {} set squad {} active={} reason={}", adminId, squadId, active, reason);

        if (!active && squad.getCreator() != null && !squad.getCreator().getUserId().equals(adminId)) {
            sendModerationNotification(
                    squad.getCreator().getUserId(),
                    adminId,
                    "Hội nhóm ẩm thực đã bị tạm khóa",
                    buildModerationReasonText("Hội nhóm \"" + squad.getName() + "\" đã bị quản trị viên tạm khóa.", reason),
                    "GROUP",
                    squadId
            );
        }

        return toAdminSquadMap(saved);
    }

    // ==========================================
    // 5. FOOD BUDDY REQUESTS MODERATION
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getFoodBuddies(
            String search,
            String status,
            int page,
            int size
    ) {
        String normalizedSearch = normalize(search);
        String statusFilter = status != null ? status.trim().toUpperCase(Locale.ROOT) : "ALL";

        List<FoodBuddyRequest> all = foodBuddyRequestRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        List<FoodBuddyRequest> filtered = all.stream()
                .filter(req -> {
                    String currentStatus = req.getStatus() != null ? req.getStatus().toUpperCase(Locale.ROOT) : "FINDING";
                    if (!"ALL".equals(statusFilter) && !statusFilter.equals(currentStatus)) {
                        return false;
                    }
                    if (normalizedSearch.isEmpty()) return true;
                    return containsNormalized(req.getMessage(), normalizedSearch)
                            || containsNormalized(req.getLocation(), normalizedSearch)
                            || containsNormalized(req.getMealType(), normalizedSearch)
                            || (req.getUser() != null && containsNormalized(req.getUser().getFullName(), normalizedSearch))
                            || (req.getUniversity() != null && containsNormalized(req.getUniversity().getName(), normalizedSearch));
                })
                .collect(Collectors.toList());

        return paginateList(filtered, page, size, this::toAdminFoodBuddyMap);
    }

    @Transactional
    public Map<String, Object> updateFoodBuddyStatus(String requestId, String newStatus, String reason, String adminId) {
        FoodBuddyRequest req = foodBuddyRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FOOD_BUDDY_NOT_FOUND));

        String normalized = newStatus != null ? newStatus.trim().toUpperCase(Locale.ROOT) : "EXPIRED";
        if (!List.of("FINDING", "MATCHED", "EXPIRED").contains(normalized)) {
            normalized = "EXPIRED";
        }
        req.setStatus(normalized);
        FoodBuddyRequest saved = foodBuddyRequestRepository.save(req);
        log.info("Admin {} updated food buddy {} status={} reason={}", adminId, requestId, normalized, reason);
        return toAdminFoodBuddyMap(saved);
    }

    @Transactional
    public void deleteFoodBuddy(String requestId, String adminId) {
        FoodBuddyRequest req = foodBuddyRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FOOD_BUDDY_NOT_FOUND));
        List<FoodBuddyInterest> interests = foodBuddyInterestRepository.findByRequestIdOrderByCreatedAtAsc(requestId);
        if (!interests.isEmpty()) {
            foodBuddyInterestRepository.deleteAll(interests);
        }
        foodBuddyRequestRepository.delete(req);
        log.info("Admin {} deleted food buddy request {}", adminId, requestId);
    }

    // ==========================================
    // 6. COMMUNITY REPORTS (POST / COMMENT / REVIEW)
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getCommunityReports(
            String status,
            String targetType,
            int page,
            int size
    ) {
        String statusFilter = status != null ? status.trim().toUpperCase(Locale.ROOT) : "PENDING";
        String targetFilter = targetType != null ? targetType.trim().toUpperCase(Locale.ROOT) : "ALL";

        List<Report> all = reportRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        List<Report> filtered = all.stream()
                .filter(r -> {
                    String type = r.getTargetType() != null ? r.getTargetType().toUpperCase(Locale.ROOT) : "";
                    if (!COMMUNITY_REPORT_TARGETS.contains(type)) return false;
                    if (!"ALL".equals(targetFilter) && !targetFilter.equals(type)) return false;
                    if (!"ALL".equals(statusFilter) && !statusFilter.equalsIgnoreCase(r.getStatus())) return false;
                    return true;
                })
                .collect(Collectors.toList());

        return paginateList(filtered, page, size, this::toAdminCommunityReportMap);
    }

    // ==========================================
    // MAPPERS
    // ==========================================
    private Map<String, Object> toAdminPostMap(Post p) {
        List<String> media = parseJsonList(p.getMediaUrls());
        String videoUrl = resolveVideoUrl(p, media);
        List<String> imageUrls = media.stream().filter(u -> !isVideoUrl(u)).collect(Collectors.toList());
        long reportCount = reportRepository.countByTargetTypeAndTargetId("POST", p.getPostId());

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("postId", p.getPostId());
        map.put("userId", p.getUser() != null ? p.getUser().getUserId() : null);
        map.put("authorName", p.getUser() != null ? p.getUser().getFullName() : "Ẩn danh");
        map.put("authorUsername", p.getUser() != null ? p.getUser().getUsername() : null);
        map.put("authorAvatar", p.getUser() != null ? p.getUser().getAvatarUrl() : null);
        map.put("authorRole", p.getUser() != null && p.getUser().getRole() != null ? p.getUser().getRole().name() : "STUDENT");
        map.put("title", p.getTitle());
        map.put("content", p.getContent());
        map.put("images", imageUrls);
        map.put("videoUrl", videoUrl);
        map.put("isVideo", videoUrl != null && !videoUrl.isBlank());
        map.put("placeId", p.getRestaurant() != null ? p.getRestaurant().getPlaceId() : null);
        map.put("placeName", p.getRestaurant() != null ? p.getRestaurant().getName() : null);
        map.put("universityId", p.getUniversity() != null ? p.getUniversity().getId() : null);
        map.put("universityName", p.getUniversity() != null
                ? (p.getUniversity().getShortName() != null && !p.getUniversity().getShortName().isBlank()
                    ? p.getUniversity().getShortName()
                    : p.getUniversity().getName())
                : null);
        map.put("likeCount", p.getLikeCount() != null ? p.getLikeCount() : 0);
        map.put("commentCount", p.getCommentCount() != null ? p.getCommentCount() : 0);
        map.put("shareCount", p.getShareCount() != null ? p.getShareCount() : 0);
        map.put("isActive", Boolean.TRUE.equals(p.getIsActive()));
        map.put("status", Boolean.TRUE.equals(p.getIsActive()) ? "ACTIVE" : "HIDDEN");
        map.put("reportCount", reportCount);
        map.put("createdAt", p.getCreatedAt());
        return map;
    }

    private Map<String, Object> toAdminCommentMap(Comment c) {
        long reportCount = reportRepository.countByTargetTypeAndTargetId("COMMENT", c.getCommentId());
        String targetPreview = resolveCommentTargetPreview(c);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("commentId", c.getCommentId());
        map.put("targetId", c.getTargetId());
        map.put("targetType", c.getTargetType());
        map.put("targetPreview", targetPreview);
        map.put("userId", c.getUser() != null ? c.getUser().getUserId() : null);
        map.put("authorName", c.getUser() != null ? c.getUser().getFullName() : "Ẩn danh");
        map.put("authorAvatar", c.getUser() != null ? c.getUser().getAvatarUrl() : null);
        map.put("content", c.getContent());
        map.put("depth", c.getDepth() != null ? c.getDepth() : 0);
        map.put("likeCount", c.getLikeCount() != null ? c.getLikeCount() : 0);
        map.put("deleted", c.isDeleted());
        map.put("status", c.isDeleted() ? "HIDDEN" : "ACTIVE");
        map.put("reportCount", reportCount);
        map.put("createdAt", c.getCreatedAt());
        return map;
    }

    private Map<String, Object> toAdminSquadMap(FoodieSquad s) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("squadId", s.getSquadId());
        map.put("name", s.getName());
        map.put("description", s.getDescription());
        map.put("avatarIcon", s.getEmoji());
        map.put("creatorId", s.getCreator() != null ? s.getCreator().getUserId() : null);
        map.put("creatorName", s.getCreator() != null ? s.getCreator().getFullName() : "Ẩn danh");
        map.put("universityId", s.getUniversity() != null ? s.getUniversity().getId() : null);
        map.put("universityName", s.getUniversity() != null
                ? (s.getUniversity().getShortName() != null && !s.getUniversity().getShortName().isBlank()
                    ? s.getUniversity().getShortName()
                    : s.getUniversity().getName())
                : null);
        map.put("memberCount", s.getMemberCount() != null ? s.getMemberCount() : 0);
        map.put("isActive", Boolean.TRUE.equals(s.getIsActive()));
        map.put("status", Boolean.TRUE.equals(s.getIsActive()) ? "ACTIVE" : "HIDDEN");
        map.put("createdAt", s.getCreatedAt());
        return map;
    }

    private Map<String, Object> toAdminFoodBuddyMap(FoodBuddyRequest req) {
        long interestedCount = foodBuddyInterestRepository.countByRequestId(req.getRequestId());
        if (interestedCount == 0 && req.getInterestedUserIds() != null) {
            interestedCount = parseJsonList(req.getInterestedUserIds()).size();
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("requestId", req.getRequestId());
        map.put("userId", req.getUser() != null ? req.getUser().getUserId() : null);
        map.put("authorName", req.getUser() != null ? req.getUser().getFullName() : "Ẩn danh");
        map.put("authorAvatar", req.getUser() != null ? req.getUser().getAvatarUrl() : null);
        map.put("universityName", req.getUniversity() != null
                ? (req.getUniversity().getShortName() != null && !req.getUniversity().getShortName().isBlank()
                    ? req.getUniversity().getShortName()
                    : req.getUniversity().getName())
                : null);
        map.put("mealType", req.getMealType());
        map.put("message", req.getMessage());
        map.put("location", req.getLocation());
        map.put("status", req.getStatus() != null ? req.getStatus() : "FINDING");
        map.put("interestedCount", interestedCount);
        map.put("createdAt", req.getCreatedAt());
        return map;
    }

    private Map<String, Object> toAdminCommunityReportMap(Report r) {
        String targetName = resolveReportTargetName(r);
        String targetPreview = resolveReportTargetPreview(r);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("reportId", r.getReportId());
        map.put("targetType", r.getTargetType());
        map.put("targetId", r.getTargetId());
        map.put("targetName", targetName);
        map.put("targetPreview", targetPreview);
        map.put("reportedByUserId", r.getReporter() != null ? r.getReporter().getUserId() : null);
        map.put("reporterName", r.getReporter() != null ? r.getReporter().getFullName() : null);
        map.put("reportType", r.getReportType());
        map.put("reportTypeCustom", r.getReportTypeCustom());
        map.put("description", r.getDescription());
        map.put("evidenceImages", parseJsonList(r.getEvidenceImages()));
        map.put("status", r.getStatus());
        map.put("adminNote", r.getAdminNote());
        map.put("resolutionAction", r.getResolutionAction());
        map.put("createdAt", r.getCreatedAt());
        return map;
    }

    // ==========================================
    // HELPERS
    // ==========================================
    private String resolveCommentTargetPreview(Comment c) {
        if ("POST".equalsIgnoreCase(c.getTargetType())) {
            return postRepository.findById(c.getTargetId())
                    .map(p -> {
                        if (p.getTitle() != null && !p.getTitle().isBlank()) return p.getTitle();
                        return truncate(p.getContent(), 70);
                    })
                    .orElse("Bài viết #" + shortId(c.getTargetId()));
        }
        if ("REVIEW".equalsIgnoreCase(c.getTargetType())) {
            return reviewRepository.findById(c.getTargetId())
                    .map(r -> {
                        String placeName = r.getRestaurant() != null ? r.getRestaurant().getName() : null;
                        String content = truncate(r.getContent(), 55);
                        return placeName != null ? placeName + " — " + content : content;
                    })
                    .orElse("Đánh giá #" + shortId(c.getTargetId()));
        }
        return c.getTargetType() + " #" + shortId(c.getTargetId());
    }

    private String resolveReportTargetName(Report r) {
        if ("POST".equalsIgnoreCase(r.getTargetType())) {
            return postRepository.findById(r.getTargetId())
                    .map(p -> "Bài viết của " + (p.getUser() != null ? p.getUser().getFullName() : "Ẩn danh"))
                    .orElse("Bài viết #" + shortId(r.getTargetId()));
        }
        if ("COMMENT".equalsIgnoreCase(r.getTargetType())) {
            return commentRepository.findById(r.getTargetId())
                    .map(c -> "Bình luận của " + (c.getUser() != null ? c.getUser().getFullName() : "Ẩn danh"))
                    .orElse("Bình luận #" + shortId(r.getTargetId()));
        }
        if ("REVIEW".equalsIgnoreCase(r.getTargetType())) {
            return reviewRepository.findById(r.getTargetId())
                    .map(rev -> "Đánh giá của " + (rev.getUser() != null ? rev.getUser().getFullName() : "Ẩn danh"))
                    .orElse("Đánh giá #" + shortId(r.getTargetId()));
        }
        return r.getTargetType() + " #" + shortId(r.getTargetId());
    }

    private String resolveReportTargetPreview(Report r) {
        if ("POST".equalsIgnoreCase(r.getTargetType())) {
            return postRepository.findById(r.getTargetId())
                    .map(p -> truncate(p.getTitle() != null && !p.getTitle().isBlank() ? p.getTitle() + " • " + p.getContent() : p.getContent(), 100))
                    .orElse(null);
        }
        if ("COMMENT".equalsIgnoreCase(r.getTargetType())) {
            return commentRepository.findById(r.getTargetId())
                    .map(c -> truncate(c.getContent(), 100))
                    .orElse(null);
        }
        if ("REVIEW".equalsIgnoreCase(r.getTargetType())) {
            return reviewRepository.findById(r.getTargetId())
                    .map(rev -> truncate(rev.getContent(), 100))
                    .orElse(null);
        }
        return null;
    }

    private void sendModerationNotification(
            String userId,
            String adminId,
            String title,
            String content,
            String refType,
            String refId
    ) {
        try {
            NotificationCreateRequest req = new NotificationCreateRequest();
            req.setUserId(userId);
            req.setSenderId(adminId);
            req.setTitle(title);
            req.setContent(content);
            req.setType("SYSTEM");
            req.setRefType(refType);
            req.setRefId(refId);
            req.setActionType("MODERATION");
            notificationService.createNotification(req);
        } catch (Exception e) {
            log.warn("Could not send moderation notification to user {}: {}", userId, e.getMessage());
        }
    }

    private String buildModerationReasonText(String base, String reason) {
        if (reason == null || reason.isBlank()) return base;
        return base + " Lý do: " + reason.trim();
    }

    private <T> PageResponse<Map<String, Object>> paginateList(
            List<T> items,
            int page,
            int size,
            java.util.function.Function<T, Map<String, Object>> mapper
    ) {
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, 100));
        int total = items.size();
        int from = Math.min(safePage * safeSize, total);
        int to = Math.min(from + safeSize, total);
        List<Map<String, Object>> content = items.subList(from, to).stream()
                .map(mapper)
                .collect(Collectors.toList());
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / safeSize);

        return PageResponse.<Map<String, Object>>builder()
                .content(content)
                .pageNumber(safePage)
                .pageSize(safeSize)
                .totalElements(total)
                .totalPages(totalPages)
                .isLast(to >= total)
                .build();
    }

    private boolean hasVideoMedia(Post p) {
        return hasVideoMedia(p, parseJsonList(p.getMediaUrls()));
    }

    private boolean hasVideoMedia(Post p, List<String> media) {
        String resolved = resolveVideoUrl(p, media);
        return resolved != null && !resolved.isBlank();
    }

    private String resolveVideoUrl(Post p, List<String> media) {
        if (p.getVideoUrl() != null && !p.getVideoUrl().isBlank()) {
            return p.getVideoUrl();
        }
        return media.stream().filter(this::isVideoUrl).findFirst().orElse(null);
    }

    private boolean isVideoUrl(String url) {
        if (url == null || url.isBlank()) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        int q = lower.indexOf('?');
        String clean = q >= 0 ? lower.substring(0, q) : lower;
        return clean.endsWith(".mp4")
                || clean.endsWith(".mov")
                || clean.endsWith(".mkv")
                || clean.endsWith(".webm")
                || clean.endsWith(".3gp")
                || clean.contains("/videos/")
                || clean.contains("/video/upload/");
    }

    private List<String> parseJsonList(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return "";
        String trimmed = s.trim().replaceAll("\\s+", " ");
        if (trimmed.length() <= maxLen) return trimmed;
        return trimmed.substring(0, maxLen) + "…";
    }

    private String shortId(String id) {
        if (id == null) return "";
        return id.length() > 8 ? id.substring(0, 8) : id;
    }

    private boolean containsNormalized(String source, String normalizedQuery) {
        if (source == null || source.isBlank()) return false;
        return normalize(source).contains(normalizedQuery);
    }

    private String normalize(String input) {
        if (input == null) return "";
        String n = Normalizer.normalize(input.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return n.replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT);
    }
}
