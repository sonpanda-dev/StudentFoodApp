package com.pandafood.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.review.*;
import com.pandafood.entity.*;
import com.pandafood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InteractionRepository interactionRepository;
    private final CheckInRepository checkInRepository;
    private final CommentRepository commentRepository;
    private final NotificationRepository notificationRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final ContentModerationService contentModerationService;
    private final StudentProfileService studentProfileService;

    /**
     * API 1: Lấy danh sách đánh giá của quán ăn
     */
    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getPlaceReviews(
            String placeId, BigDecimal ratingFilter, String sortBy, int page, int size, String currentUserId
    ) {
        return getPlaceReviews(placeId, ratingFilter, sortBy, null, null, null, page, size, currentUserId);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getPlaceReviews(
            String placeId,
            BigDecimal ratingFilter,
            String sortBy,
            Boolean verifiedOnly,
            String universityId,
            Boolean withMedia,
            int page,
            int size,
            String currentUserId
    ) {
        if (!restaurantRepository.existsById(placeId)) {
            throw new AppException(ErrorCode.RESTAURANT_NOT_FOUND);
        }

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        if ("most_helpful".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(
                    Sort.Order.desc("helpfulCount"),
                    Sort.Order.desc("likeCount"),
                    Sort.Order.desc("createdAt")
            );
        } else if ("most_liked".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "likeCount");
        } else if ("highest_rating".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "rating");
        }

        int safePage = Math.max(0, page);
        int safeSize = Math.min(50, Math.max(1, size));
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        boolean verifiedFlag = Boolean.TRUE.equals(verifiedOnly);
        boolean mediaFlag = Boolean.TRUE.equals(withMedia);
        String cleanUniId = (universityId != null && !universityId.isBlank()) ? universityId.trim() : null;

        Page<Review> reviewPage = reviewRepository.findFilteredPlaceReviews(
                placeId, ratingFilter, verifiedFlag, cleanUniId, mediaFlag, pageable
        );

        List<ReviewResponse> content = reviewPage.getContent().stream()
                .map(r -> mapToResponse(r, currentUserId))
                .collect(Collectors.toList());

        return PageResponse.<ReviewResponse>builder()
                .content(content)
                .pageNo(reviewPage.getNumber())
                .pageSize(reviewPage.getSize())
                .totalElements(reviewPage.getTotalElements())
                .totalPages(reviewPage.getTotalPages())
                .last(reviewPage.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getRecentReviews(int limit, String currentUserId) {
        Pageable pageable = PageRequest.of(0, Math.max(1, limit), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Review> reviewPage = reviewRepository.findByActiveTrueOrderByCreatedAtDesc(pageable);
        return reviewPage.getContent().stream()
                .map(r -> mapToResponse(r, currentUserId))
                .collect(Collectors.toList());
    }

    /**
     * API 2: Xem chi tiết một bài đánh giá
     */
    @Transactional(readOnly = true)
    public ReviewResponse getReviewDetail(String reviewId, String currentUserId) {
        Review review = reviewRepository.findByReviewIdAndActiveTrue(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        return mapToResponse(review, currentUserId);
    }

    /**
     * API 3: Sinh viên viết đánh giá quán ăn mới (UC-20)
     */
    @Transactional
    public ReviewCreateResponse createReview(String userId, String placeId, ReviewCreateRequest request) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.RESTAURANT_NOT_FOUND));

        if (!restaurant.isActive()) {
            throw new AppException(ErrorCode.RESTAURANT_NOT_FOUND);
        }

        // Kiểm tra mỗi sinh viên chỉ đánh giá 1 lần duy nhất cho mỗi quán
        if (reviewRepository.existsByRestaurantPlaceIdAndUserUserIdAndActiveTrue(placeId, userId)) {
            throw new AppException(ErrorCode.REVIEW_ALREADY_EXISTS);
        }

        validateRating(request.getRating());
        validateOptionalRating(request.getTasteRating());
        validateOptionalRating(request.getPriceRating());
        validateOptionalRating(request.getSpaceRating());
        validateOptionalRating(request.getServiceRating());
        contentModerationService.validateContent(request.getTitle(), request.getContent());

        User author = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String mediaJson = serializeList(request.getMediaUrls());
        String orderedItemsJson = serializeList(request.getOrderedItems());
        boolean isVerifiedCheckin = checkInRepository.countByUserIdAndPlaceId(userId, placeId) > 0;

        Review review = Review.builder()
                .reviewId(UUID.randomUUID().toString())
                .restaurant(restaurant)
                .user(author)
                .rating(request.getRating())
                .tasteRating(request.getTasteRating())
                .priceRating(request.getPriceRating())
                .spaceRating(request.getSpaceRating())
                .serviceRating(request.getServiceRating())
                .spentAmount(request.getSpentAmount())
                .orderedItems(orderedItemsJson)
                .title(request.getTitle())
                .content(request.getContent().trim())
                .tags(request.getTags())
                .mediaUrls(mediaJson)
                .likeCount(0)
                .commentCount(0)
                .saveCount(0)
                .shareCount(0)
                .helpfulCount(0)
                .verifiedCheckin(isVerifiedCheckin)
                .active(true)
                .build();

        Review saved = reviewRepository.save(review);

        // Tái tính toán điểm rating trung bình & chi phí trung bình của quán
        recalculatePlaceRating(restaurant);

        // Cộng điểm thưởng (+10 cơ bản, +5 bonus nếu đã check-in hoặc có chấm điểm chi tiết/ảnh)
        boolean hasDetailBonus = isVerifiedCheckin
                || (request.getMediaUrls() != null && !request.getMediaUrls().isEmpty())
                || request.getTasteRating() != null
                || request.getSpentAmount() != null;
        int rewardPointsAdded = hasDetailBonus ? 15 : 10;
        studentProfileService.awardPoints(
                userId,
                rewardPointsAdded,
                "REVIEW_CREATED",
                "Đánh giá quán " + restaurant.getName(),
                saved.getReviewId(),
                true
        );

        // Xóa cache Redis của quán
        evictPlaceCache(placeId);

        return ReviewCreateResponse.builder()
                .reviewId(saved.getReviewId())
                .placeId(placeId)
                .rating(saved.getRating())
                .tasteRating(saved.getTasteRating())
                .priceRating(saved.getPriceRating())
                .spaceRating(saved.getSpaceRating())
                .serviceRating(saved.getServiceRating())
                .spentAmount(saved.getSpentAmount())
                .orderedItems(parseJsonList(saved.getOrderedItems()))
                .title(saved.getTitle())
                .content(saved.getContent())
                .tags(saved.getTags())
                .mediaUrls(parseJsonList(saved.getMediaUrls()))
                .likeCount(saved.getLikeCount())
                .commentCount(0)
                .helpfulCount(0)
                .isVerifiedCheckin(saved.isVerifiedCheckin())
                .rewardPointsAdded(rewardPointsAdded)
                .newPlaceRating(restaurant.getRating())
                .newTotalReviews(restaurant.getTotalReviews())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    /**
     * API 4: Sinh viên chỉnh sửa bài đánh giá của chính mình (UC-21)
     */
    @Transactional
    public ReviewResponse updateReview(String userId, String reviewId, ReviewUpdateRequest request) {
        Review review = reviewRepository.findByReviewIdAndActiveTrue(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        if (!userId.equals(review.getUser().getUserId())) {
            throw new AppException(ErrorCode.FORBIDDEN_NOT_AUTHOR);
        }

        validateRating(request.getRating());
        validateOptionalRating(request.getTasteRating());
        validateOptionalRating(request.getPriceRating());
        validateOptionalRating(request.getSpaceRating());
        validateOptionalRating(request.getServiceRating());
        contentModerationService.validateContent(request.getTitle(), request.getContent());

        review.setRating(request.getRating());
        if (request.getTasteRating() != null) review.setTasteRating(request.getTasteRating());
        if (request.getPriceRating() != null) review.setPriceRating(request.getPriceRating());
        if (request.getSpaceRating() != null) review.setSpaceRating(request.getSpaceRating());
        if (request.getServiceRating() != null) review.setServiceRating(request.getServiceRating());
        if (request.getSpentAmount() != null) review.setSpentAmount(request.getSpentAmount());
        if (request.getOrderedItems() != null) review.setOrderedItems(serializeList(request.getOrderedItems()));
        review.setTitle(request.getTitle());
        review.setContent(request.getContent().trim());
        review.setTags(request.getTags());
        if (request.getMediaUrls() != null) {
            review.setMediaUrls(serializeList(request.getMediaUrls()));
        }

        Review saved = reviewRepository.save(review);

        // Tái tính toán điểm rating quán
        recalculatePlaceRating(review.getRestaurant());
        evictPlaceCache(review.getRestaurant().getPlaceId());

        return mapToResponse(saved, userId);
    }

    /**
     * API 5: Xóa bài đánh giá (Soft Delete)
     */
    @Transactional
    public void deleteReview(String userId, String reviewId, boolean isAdmin) {
        Review review = reviewRepository.findByReviewIdAndActiveTrue(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        if (!isAdmin && !userId.equals(review.getUser().getUserId())) {
            throw new AppException(ErrorCode.FORBIDDEN_NOT_AUTHOR);
        }

        review.setActive(false);
        reviewRepository.save(review);

        // Tái tính toán điểm rating quán
        recalculatePlaceRating(review.getRestaurant());
        evictPlaceCache(review.getRestaurant().getPlaceId());
    }

    /**
     * API 6: Thích hoặc bỏ thích bài đánh giá (Toggle Like) (UC-22)
     */
    @Transactional
    public Map<String, Object> toggleLikeReview(String userId, String reviewId) {
        Review review = reviewRepository.findByReviewIdAndActiveTrue(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        boolean isLiked;
        Optional<Interaction> existing = interactionRepository.findByUserUserIdAndRefIdAndRefTypeAndInteractionType(
                userId, reviewId, "REVIEW", "LIKE"
        );

        if (existing.isPresent()) {
            interactionRepository.delete(existing.get());
            review.setLikeCount(Math.max(0, review.getLikeCount() - 1));
            isLiked = false;
        } else {
            Interaction interaction = Interaction.builder()
                    .interactionId(UUID.randomUUID().toString())
                    .user(user)
                    .refId(reviewId)
                    .refType("REVIEW")
                    .interactionType("LIKE")
                    .build();
            interactionRepository.save(interaction);
            review.setLikeCount(review.getLikeCount() + 1);
            isLiked = true;

            // Thông báo cho tác giả đánh giá nếu người thích khác tác giả
            if (review.getUser() != null && !userId.equals(review.getUser().getUserId())) {
                String likerName = (user.getFullName() != null && !user.getFullName().isBlank()) ? user.getFullName() : "Một người dùng";
                Notification notification = Notification.builder()
                        .notificationId(UUID.randomUUID().toString())
                        .user(review.getUser())
                        .title("Lượt thích mới")
                        .content(likerName + " đã thích bài đánh giá của bạn.")
                        .type("PLACE")
                        .refId(reviewId)
                        .refType("REVIEW")
                        .actionType("LIKE")
                        .read(false)
                        .sendDate(Instant.now())
                        .build();
                notificationRepository.save(notification);
            }
        }

        reviewRepository.save(review);

        Map<String, Object> result = new HashMap<>();
        result.put("reviewId", reviewId);
        result.put("isLiked", isLiked);
        result.put("likeCount", review.getLikeCount());
        return result;
    }

    /**
     * API: Lưu hoặc bỏ lưu bài đánh giá (Toggle Save)
     */
    @Transactional
    public Map<String, Object> toggleSaveReview(String userId, String reviewId) {
        Review review = reviewRepository.findByReviewIdAndActiveTrue(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        boolean isSaved;
        Optional<Interaction> existing = interactionRepository.findByUserUserIdAndRefIdAndRefTypeAndInteractionType(
                userId, reviewId, "REVIEW", "SAVE"
        );

        if (existing.isPresent()) {
            interactionRepository.delete(existing.get());
            review.setSaveCount(Math.max(0, review.getSaveCount() - 1));
            isSaved = false;
        } else {
            Interaction interaction = Interaction.builder()
                    .interactionId(UUID.randomUUID().toString())
                    .user(user)
                    .refId(reviewId)
                    .refType("REVIEW")
                    .interactionType("SAVE")
                    .build();
            interactionRepository.save(interaction);
            review.setSaveCount(review.getSaveCount() + 1);
            isSaved = true;

            // Thông báo cho tác giả đánh giá nếu người lưu khác tác giả
            if (review.getUser() != null && !userId.equals(review.getUser().getUserId())) {
                String saverName = (user.getFullName() != null && !user.getFullName().isBlank()) ? user.getFullName() : "Một người dùng";
                Notification notification = Notification.builder()
                        .notificationId(UUID.randomUUID().toString())
                        .user(review.getUser())
                        .title("Lượt lưu mới")
                        .content(saverName + " đã lưu bài đánh giá của bạn.")
                        .type("PLACE")
                        .refId(reviewId)
                        .refType("REVIEW")
                        .actionType("SAVE")
                        .read(false)
                        .sendDate(Instant.now())
                        .build();
                notificationRepository.save(notification);
            }
        }

        reviewRepository.save(review);

        Map<String, Object> result = new HashMap<>();
        result.put("reviewId", reviewId);
        result.put("isSaved", isSaved);
        result.put("saveCount", review.getSaveCount());
        return result;
    }

    /**
     * API: Bình chọn bài đánh giá hữu ích (Toggle Helpful)
     */
    @Transactional
    public Map<String, Object> toggleHelpfulReview(String userId, String reviewId) {
        Review review = reviewRepository.findByReviewIdAndActiveTrue(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        boolean isHelpful;
        Optional<Interaction> existing = interactionRepository.findByUserUserIdAndRefIdAndRefTypeAndInteractionType(
                userId, reviewId, "REVIEW", "HELPFUL"
        );

        int count = review.getHelpfulCount() != null ? review.getHelpfulCount() : 0;
        if (existing.isPresent()) {
            interactionRepository.delete(existing.get());
            review.setHelpfulCount(Math.max(0, count - 1));
            isHelpful = false;
        } else {
            Interaction interaction = Interaction.builder()
                    .interactionId(UUID.randomUUID().toString())
                    .user(user)
                    .refId(reviewId)
                    .refType("REVIEW")
                    .interactionType("HELPFUL")
                    .build();
            interactionRepository.save(interaction);
            review.setHelpfulCount(count + 1);
            isHelpful = true;

            // Thưởng +2 điểm cho tác giả bài đánh giá hữu ích
            if (review.getUser() != null && !userId.equals(review.getUser().getUserId())) {
                studentProfileService.awardPoints(
                        review.getUser().getUserId(),
                        2,
                        "REVIEW_HELPFUL",
                        "Đánh giá của bạn được bình chọn hữu ích",
                        reviewId,
                        false
                );
            }
        }

        reviewRepository.save(review);

        Map<String, Object> result = new HashMap<>();
        result.put("reviewId", reviewId);
        result.put("isHelpful", isHelpful);
        result.put("helpfulCount", review.getHelpfulCount());
        return result;
    }

    /**
     * API: Chia sẻ bài đánh giá (Share Review)
     */
    @Transactional
    public Map<String, Object> shareReview(String userId, String reviewId) {
        Review review = reviewRepository.findByReviewIdAndActiveTrue(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        review.setShareCount(review.getShareCount() + 1);
        reviewRepository.save(review);

        Map<String, Object> result = new HashMap<>();
        result.put("reviewId", reviewId);
        result.put("shareCount", review.getShareCount());
        return result;
    }

    /**
     * API 7: Chủ quán gửi phản hồi chính thức cho bài đánh giá
     */
    @Transactional
    public ReviewResponse replyReview(String userId, String reviewId, ReviewReplyRequest request) {
        Review review = reviewRepository.findByReviewIdAndActiveTrue(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        Restaurant restaurant = review.getRestaurant();
        if (restaurant.getOwner() == null || !userId.equals(restaurant.getOwner().getUserId())) {
            throw new AppException(ErrorCode.FORBIDDEN_NOT_OWNER);
        }

        review.setOwnerReply(request.getReply().trim());
        review.setReplyTimestamp(Instant.now());
        Review saved = reviewRepository.save(review);

        return mapToResponse(saved, userId);
    }

    /**
     * API 8: Lấy danh sách bình luận trên bài đánh giá (UC-23)
     */
    @Transactional(readOnly = true)
    public List<CommentResponse> getReviewComments(String reviewId) {
        if (!reviewRepository.existsById(reviewId)) {
            throw new AppException(ErrorCode.REVIEW_NOT_FOUND);
        }

        List<Comment> rootComments = commentRepository
                .findByTargetIdAndTargetTypeAndParentCommentIsNullAndDeletedFalseOrderByCreatedAtAsc(reviewId, "REVIEW");

        return rootComments.stream()
                .map(this::mapCommentToTree)
                .collect(Collectors.toList());
    }

    /**
     * API 9: Đăng bình luận mới trên bài đánh giá
     */
    @Transactional
    public CommentResponse createComment(String userId, String reviewId, CommentCreateRequest request) {
        Review review = reviewRepository.findByReviewIdAndActiveTrue(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        Comment parent = null;
        int depth = 0;
        User replyToUser = null;

        contentModerationService.validateContent(null, request.getContent());

        if (request.getParentCommentId() != null && !request.getParentCommentId().isBlank()) {
            parent = commentRepository.findById(request.getParentCommentId())
                    .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));

            depth = Math.min(2, parent.getDepth() + 1); // Tối đa 3 cấp (0, 1, 2)
        }

        if (request.getReplyToUserId() != null && !request.getReplyToUserId().isBlank()) {
            replyToUser = userRepository.findById(request.getReplyToUserId()).orElse(null);
        }

        Comment comment = Comment.builder()
                .commentId(UUID.randomUUID().toString())
                .targetId(reviewId)
                .targetType("REVIEW")
                .user(user)
                .parentComment(parent)
                .replyToUser(replyToUser)
                .content(request.getContent().trim())
                .depth(depth)
                .likeCount(0)
                .deleted(false)
                .build();

        Comment saved = commentRepository.save(comment);
        syncReviewCommentCount(review);

        return mapCommentToFlat(saved);
    }

    /**
     * API 10: Xóa bình luận trên bài đánh giá
     */
    @Transactional
    public void deleteComment(String userId, String commentId, boolean isAdmin) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));

        if (!isAdmin && !userId.equals(comment.getUser().getUserId())) {
            throw new AppException(ErrorCode.FORBIDDEN_NOT_AUTHOR);
        }

        comment.setDeleted(true);
        comment.setContent("Bình luận này đã bị xóa.");
        commentRepository.save(comment);
        if ("REVIEW".equalsIgnoreCase(comment.getTargetType())) {
            reviewRepository.findById(comment.getTargetId()).ifPresent(this::syncReviewCommentCount);
        }
    }

    private void syncReviewCommentCount(Review review) {
        long activeComments = commentRepository.countByTargetIdAndTargetTypeAndDeletedFalse(review.getReviewId(), "REVIEW");
        review.setCommentCount((int) activeComments);
        reviewRepository.save(review);
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================
    private void validateRating(BigDecimal rating) {
        if (rating == null || rating.compareTo(new BigDecimal("1.0")) < 0 || rating.compareTo(new BigDecimal("5.0")) > 0) {
            throw new AppException(ErrorCode.INVALID_RATING);
        }
    }

    private void validateOptionalRating(BigDecimal rating) {
        if (rating != null && (rating.compareTo(new BigDecimal("1.0")) < 0 || rating.compareTo(new BigDecimal("5.0")) > 0)) {
            throw new AppException(ErrorCode.INVALID_RATING);
        }
    }

    @Transactional(readOnly = true)
    public PlaceReviewSummaryResponse getPlaceReviewSummary(String placeId) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.RESTAURANT_NOT_FOUND));

        Long totalReviews = reviewRepository.countActiveReviews(placeId);
        Double avgRating = reviewRepository.calculateAverageRating(placeId);

        List<Object[]> rawDist = reviewRepository.countRatingDistribution(placeId);
        Map<Integer, Long> distMap = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) {
            distMap.put(star, 0L);
        }
        if (rawDist != null) {
            for (Object[] row : rawDist) {
                if (row != null && row.length >= 2 && row[0] != null && row[1] != null) {
                    int star = Math.max(1, Math.min(5, ((BigDecimal) row[0]).setScale(0, RoundingMode.HALF_UP).intValue()));
                    distMap.put(star, distMap.getOrDefault(star, 0L) + ((Number) row[1]).longValue());
                }
            }
        }

        Object[] sub = reviewRepository.calculateSubRatingSummary(placeId);
        Object[] row = (sub != null && sub.length > 0 && sub[0] instanceof Object[]) ? (Object[]) sub[0] : sub;

        BigDecimal avgTaste = extractDecimal(row, 0, 1);
        BigDecimal avgPrice = extractDecimal(row, 1, 1);
        BigDecimal avgSpace = extractDecimal(row, 2, 1);
        BigDecimal avgService = extractDecimal(row, 3, 1);
        BigDecimal avgSpent = extractDecimal(row, 4, 0);
        Long verifiedCount = (row != null && row.length > 5 && row[5] instanceof Number)
                ? ((Number) row[5]).longValue() : 0L;

        return PlaceReviewSummaryResponse.builder()
                .placeId(placeId)
                .avgRating(avgRating != null
                        ? BigDecimal.valueOf(avgRating).setScale(1, RoundingMode.HALF_UP)
                        : restaurant.getRating())
                .totalReviews(totalReviews != null ? totalReviews : 0L)
                .avgTasteRating(avgTaste)
                .avgPriceRating(avgPrice)
                .avgSpaceRating(avgSpace)
                .avgServiceRating(avgService)
                .avgSpentAmount(avgSpent)
                .verifiedCheckinCount(verifiedCount)
                .ratingDistribution(distMap)
                .build();
    }

    private BigDecimal extractDecimal(Object[] row, int idx, int scale) {
        if (row == null || row.length <= idx || row[idx] == null) return null;
        double val = ((Number) row[idx]).doubleValue();
        return BigDecimal.valueOf(val).setScale(scale, RoundingMode.HALF_UP);
    }

    public void recalculatePlaceRating(String placeId) {
        Restaurant restaurant = restaurantRepository.findById(placeId).orElse(null);
        if (restaurant != null) {
            recalculatePlaceRating(restaurant);
            evictPlaceCache(placeId);
        }
    }

    private void recalculatePlaceRating(Restaurant restaurant) {
        Double avg = reviewRepository.calculateAverageRating(restaurant.getPlaceId());
        Long total = reviewRepository.countActiveReviews(restaurant.getPlaceId());
        Double avgSpent = reviewRepository.calculateAverageSpentAmount(restaurant.getPlaceId());

        if (avg != null) {
            restaurant.setRating(BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP));
        } else {
            restaurant.setRating(BigDecimal.ZERO);
        }

        if (avgSpent != null && avgSpent > 0) {
            restaurant.setAvgPricePerPerson(BigDecimal.valueOf(avgSpent).setScale(0, RoundingMode.HALF_UP));
        } else if (restaurant.getAvgPricePerPerson() == null || restaurant.getAvgPricePerPerson().compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal min = restaurant.getMinPrice() != null ? restaurant.getMinPrice() : BigDecimal.ZERO;
            BigDecimal max = restaurant.getMaxPrice() != null ? restaurant.getMaxPrice() : BigDecimal.ZERO;
            if (max.compareTo(BigDecimal.ZERO) > 0) {
                restaurant.setAvgPricePerPerson(min.add(max).divide(new BigDecimal("2"), 0, RoundingMode.HALF_UP));
            }
        }

        restaurant.setTotalReviews(total != null ? total.intValue() : 0);
        restaurantRepository.save(restaurant);
    }

    private void evictPlaceCache(String placeId) {
        try {
            redisTemplate.delete("places:detail:" + placeId);
            Set<String> keys = redisTemplate.keys("reviews:place:" + placeId + ":*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.warn("Lỗi xóa cache quán/review: {}", e.getMessage());
        }
    }

    private ReviewResponse mapToResponse(Review r, String currentUserId) {
        boolean isLiked = false;
        boolean isSaved = false;
        boolean isHelpful = false;
        if (currentUserId != null) {
            isLiked = interactionRepository.existsByUserUserIdAndRefIdAndRefTypeAndInteractionType(
                    currentUserId, r.getReviewId(), "REVIEW", "LIKE"
            );
            isSaved = interactionRepository.existsByUserUserIdAndRefIdAndRefTypeAndInteractionType(
                    currentUserId, r.getReviewId(), "REVIEW", "SAVE"
            );
            isHelpful = interactionRepository.existsByUserUserIdAndRefIdAndRefTypeAndInteractionType(
                    currentUserId, r.getReviewId(), "REVIEW", "HELPFUL"
            );
        }

        long commentCount = commentRepository.countByTargetIdAndTargetTypeAndDeletedFalse(r.getReviewId(), "REVIEW");

        List<String> media = parseJsonList(r.getMediaUrls());
        List<String> orderedItems = parseJsonList(r.getOrderedItems());

        ReviewResponse.AuthorSummary author = null;
        if (r.getUser() != null) {
            StudentProfile sp = r.getUser().getStudentProfile();
            int pts = sp != null && sp.getRewardPoints() != null ? sp.getRewardPoints() : 0;
            int revs = sp != null && sp.getTotalReviews() != null ? sp.getTotalReviews() : 0;
            String badge = (sp != null && sp.getReviewerBadge() != null)
                    ? sp.getReviewerBadge()
                    : StudentProfile.resolveBadge(pts, revs);
            author = ReviewResponse.AuthorSummary.builder()
                    .userId(r.getUser().getUserId())
                    .fullName(r.getUser().getFullName())
                    .avatarUrl(r.getUser().getAvatarUrl())
                    .universityName(r.getUser().getUniversity() != null ? r.getUser().getUniversity().getName() : null)
                    .reviewerBadge(badge)
                    .totalReviews(revs)
                    .build();
        }

        return ReviewResponse.builder()
                .reviewId(r.getReviewId())
                .placeId(r.getRestaurant() != null ? r.getRestaurant().getPlaceId() : null)
                .placeName(r.getRestaurant() != null ? r.getRestaurant().getName() : null)
                .placeAddress(r.getRestaurant() != null ? r.getRestaurant().getAddress() : null)
                .author(author)
                .rating(r.getRating())
                .tasteRating(r.getTasteRating())
                .priceRating(r.getPriceRating())
                .spaceRating(r.getSpaceRating())
                .serviceRating(r.getServiceRating())
                .spentAmount(r.getSpentAmount())
                .orderedItems(orderedItems)
                .title(r.getTitle())
                .content(r.getContent())
                .tags(r.getTags())
                .mediaUrls(media)
                .likeCount(r.getLikeCount())
                .saveCount(r.getSaveCount())
                .shareCount(r.getShareCount())
                .helpfulCount(r.getHelpfulCount() != null ? r.getHelpfulCount() : 0)
                .commentCount((int) commentCount)
                .isLiked(isLiked)
                .isSaved(isSaved)
                .isHelpful(isHelpful)
                .isVerifiedCheckin(r.isVerifiedCheckin())
                .ownerReply(r.getOwnerReply())
                .ownerReplyAt(r.getReplyTimestamp())
                .newPlaceRating(r.getRestaurant() != null ? r.getRestaurant().getRating() : null)
                .newTotalReviews(r.getRestaurant() != null ? r.getRestaurant().getTotalReviews() : null)
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    private CommentResponse mapCommentToTree(Comment c) {
        List<Comment> replies = commentRepository.findByParentCommentCommentIdAndDeletedFalseOrderByCreatedAtAsc(c.getCommentId());
        List<CommentResponse> replyResponses = replies.stream()
                .map(this::mapCommentToTree)
                .collect(Collectors.toList());

        CommentResponse resp = mapCommentToFlat(c);
        resp.setReplies(replyResponses);
        return resp;
    }

    private CommentResponse mapCommentToFlat(Comment c) {
        CommentResponse.AuthorSummary author = null;
        if (c.getUser() != null) {
            author = CommentResponse.AuthorSummary.builder()
                    .userId(c.getUser().getUserId())
                    .fullName(c.getUser().getFullName())
                    .avatarUrl(c.getUser().getAvatarUrl())
                    .build();
        }

        String replyToUserName = null;
        String replyToUserId = null;
        if (c.getReplyToUser() != null) {
            replyToUserId = c.getReplyToUser().getUserId();
            replyToUserName = c.getReplyToUser().getFullName();
        }

        return CommentResponse.builder()
                .commentId(c.getCommentId())
                .targetId(c.getTargetId())
                .author(author)
                .content(c.getContent())
                .depth(c.getDepth())
                .replyToUserId(replyToUserId)
                .replyToUserName(replyToUserName)
                .likeCount(c.getLikeCount())
                .createdAt(c.getCreatedAt())
                .replies(Collections.emptyList())
                .build();
    }

    private String serializeList(List<String> list) {
        if (list == null || list.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return null;
        }
    }

    private List<String> parseJsonList(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
