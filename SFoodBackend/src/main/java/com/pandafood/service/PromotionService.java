package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.Role;
import com.pandafood.dto.promotion.PromotionCreateRequest;
import com.pandafood.dto.promotion.PromotionResponse;
import com.pandafood.dto.promotion.PromotionStatusRequest;
import com.pandafood.entity.Promotion;
import com.pandafood.entity.PromotionVote;
import com.pandafood.entity.Restaurant;
import com.pandafood.entity.User;
import com.pandafood.entity.UserPromotion;
import com.pandafood.repository.PromotionRepository;
import com.pandafood.repository.PromotionVoteRepository;
import com.pandafood.repository.RestaurantRepository;
import com.pandafood.repository.UserPromotionRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Nghiệp vụ Bảng tin Ưu đãi / Deal tại quán cho app review ẩm thực sinh viên:
 * - Chủ quán hoặc sinh viên đóng góp thông tin ưu đãi thực tế tại quán.
 * - Sinh viên lưu ưu đãi để nhớ đi ăn, chia sẻ rủ bạn bè.
 * - Cộng đồng xác nhận "Còn áp dụng" (STILL_VALID) hoặc báo "Đã hết ưu đãi" (EXPIRED).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PromotionService {

    private static final String VOTE_STILL_VALID = "STILL_VALID";
    private static final String VOTE_EXPIRED = "EXPIRED";
    private static final String PROMO_CACHE_PREFIX = "promotions:place:";

    private final RestaurantRepository restaurantRepository;
    private final PromotionRepository promotionRepository;
    private final UserPromotionRepository userPromotionRepository;
    private final PromotionVoteRepository promotionVoteRepository;
    private final UserRepository userRepository;
    private final StudentProfileService studentProfileService;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Lấy danh sách ưu đãi của 1 quán (kèm trạng thái đã lưu & bình chọn của người dùng hiện tại).
     */
    @Transactional(readOnly = true)
    public List<PromotionResponse> getRestaurantPromotions(String placeId, boolean activeOnly, String currentUserId) {
        if (!restaurantRepository.existsById(placeId)) {
            throw new AppException(ErrorCode.RESTAURANT_NOT_FOUND);
        }

        List<Promotion> promotions = activeOnly
                ? promotionRepository.findValidPromotionsByPlaceId(placeId, Instant.now())
                : promotionRepository.findByRestaurantPlaceIdOrderByCreatedAtDesc(placeId);

        return mapAndEnrich(promotions, currentUserId);
    }

    /**
     * Batch: lấy deal nổi bật nhất cho danh sách quán (tránh N+1).
     */
    @Transactional(readOnly = true)
    public Map<String, PromotionResponse> getActiveDealsByPlaceIds(List<String> placeIds, String currentUserId) {
        Map<String, PromotionResponse> result = new HashMap<>();
        if (placeIds == null || placeIds.isEmpty()) {
            return result;
        }
        List<String> ids = placeIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return result;
        }
        List<Promotion> valid = promotionRepository.findValidPromotionsByPlaceIds(ids, Instant.now());
        List<Promotion> topPerPlace = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Promotion p : valid) {
            String pid = p.getPlaceId();
            if (pid != null && seen.add(pid)) {
                topPerPlace.add(p);
            }
        }
        for (PromotionResponse resp : mapAndEnrich(topPerPlace, currentUserId)) {
            if (resp.getPlaceId() != null) {
                result.put(resp.getPlaceId(), resp);
            }
        }
        return result;
    }

    /**
     * Deals đang áp dụng theo trường (ưu tiên trường đang chọn, fallback toàn hệ thống) — cho Home.
     */
    @Transactional(readOnly = true)
    public List<PromotionResponse> getActiveDealsByUniversity(String universityId, int limit, String currentUserId) {
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        Instant now = Instant.now();
        List<Promotion> promos = (universityId != null && !universityId.isBlank())
                ? promotionRepository.findValidPromotionsByUniversityId(universityId.trim(), now)
                : List.of();
        if (promos.isEmpty()) {
            promos = promotionRepository.findAllValidPromotions(now);
        }
        List<Promotion> limited = promos.stream().limit(safeLimit).collect(Collectors.toList());
        return mapAndEnrich(limited, currentUserId);
    }

    /**
     * Đăng thông báo ưu đãi mới cho quán (Chủ quán, Admin hoặc Sinh viên đóng góp).
     */
    @Transactional
    public PromotionResponse createPromotion(String userId, String placeId, PromotionCreateRequest request) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.RESTAURANT_NOT_FOUND));

        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        validatePromotionRequest(request);

        String normalizedCode = (request.getPromoCode() != null && !request.getPromoCode().isBlank())
                ? request.getPromoCode().trim().toUpperCase(Locale.ROOT)
                : null;

        String discountType = (request.getDiscountType() != null && !request.getDiscountType().isBlank())
                ? request.getDiscountType().trim().toUpperCase(Locale.ROOT)
                : "INFO";

        BigDecimal discountValue = request.getDiscountValue() != null
                ? request.getDiscountValue().max(BigDecimal.ZERO)
                : BigDecimal.ZERO;

        BigDecimal minOrderValue = request.getMinOrderValue() != null
                ? request.getMinOrderValue().max(BigDecimal.ZERO)
                : BigDecimal.ZERO;

        int quantity = request.getQuantity() != null ? Math.max(0, request.getQuantity()) : 0;

        String dealTag = (request.getDealTag() != null && !request.getDealTag().isBlank())
                ? request.getDealTag().trim()
                : buildDefaultDealTag(discountType, discountValue);

        String conditionText = (request.getConditionText() != null && !request.getConditionText().isBlank())
                ? request.getConditionText().trim()
                : null;

        Instant startDate = request.getStartDate() != null ? request.getStartDate() : Instant.now();
        Instant endDate = request.getEndDate(); // null = ưu đãi dài hạn / chưa có ngày kết thúc

        Promotion promotion = Promotion.builder()
                .promoId(UUID.randomUUID().toString())
                .restaurant(restaurant)
                .title(request.getTitle().trim())
                .description(request.getDescription() != null ? request.getDescription().trim() : null)
                .dealTag(dealTag)
                .conditionText(conditionText)
                .promoCode(normalizedCode)
                .discountType(discountType)
                .discountValue(discountValue)
                .minOrderValue(minOrderValue)
                .quantity(quantity)
                .usedCount(0)
                .confirmCount(0)
                .reportExpiredCount(0)
                .saveCount(0)
                .createdBy(creator)
                .startDate(startDate)
                .endDate(endDate)
                .active(false)
                .approvalStatus("PENDING")
                .build();

        Promotion saved = promotionRepository.save(promotion);
        evictPromoCache(placeId);

        // Nếu sinh viên đóng góp deal mới -> cộng điểm thưởng đóng góp cộng đồng
        boolean isOwnerOrAdmin = creator.getRole() == Role.ADMIN
                || (restaurant.getOwner() != null && userId.equals(restaurant.getOwner().getUserId()));
        if (!isOwnerOrAdmin) {
            try {
                studentProfileService.awardPoints(
                        userId,
                        5,
                        "DEAL_CONTRIBUTION",
                        "Chia sẻ ưu đãi quán " + restaurant.getName() + ": " + saved.getTitle(),
                        saved.getPromoId(),
                        false
                );
            } catch (Exception e) {
                log.warn("Không thể cộng điểm đóng góp deal cho user {}: {}", userId, e.getMessage());
            }
        }

        return mapToResponse(saved, false, null);
    }

    /**
     * Bật/tắt trạng thái hiển thị ưu đãi (Chủ quán, Admin hoặc người tạo).
     */
    @Transactional
    public PromotionResponse updatePromotionStatus(String userId, String promoId, PromotionStatusRequest request) {
        Promotion promotion = promotionRepository.findById(promoId)
                .orElseThrow(() -> new AppException(ErrorCode.PROMOTION_NOT_FOUND));

        checkCanManagePromotion(promotion, userId);

        promotion.setActive(Boolean.TRUE.equals(request.getIsActive()));
        Promotion saved = promotionRepository.save(promotion);
        evictPromoCache(promotion.getPlaceId());

        return mapAndEnrich(List.of(saved), userId).get(0);
    }

    /**
     * Xóa hẳn một ưu đãi (Chủ quán, Admin hoặc người tạo).
     */
    @Transactional
    public void deletePromotion(String userId, String promoId) {
        Promotion promotion = promotionRepository.findById(promoId)
                .orElseThrow(() -> new AppException(ErrorCode.PROMOTION_NOT_FOUND));

        checkCanManagePromotion(promotion, userId);

        String placeId = promotion.getPlaceId();
        promotionRepository.delete(promotion);
        evictPromoCache(placeId);
    }

    /**
     * Lưu / bỏ lưu ưu đãi vào mục Đã lưu của sinh viên (toggle).
     */
    @Transactional
    public Map<String, Object> toggleSavePromotion(String userId, String promoId) {
        Promotion promotion = promotionRepository.findById(promoId)
                .orElseThrow(() -> new AppException(ErrorCode.PROMOTION_NOT_FOUND));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        Optional<UserPromotion> existing = userPromotionRepository.findByPromotionPromoIdAndUserUserId(promoId, userId);
        boolean isSaved;
        if (existing.isPresent()) {
            userPromotionRepository.delete(existing.get());
            isSaved = false;
        } else {
            if (!promotion.isActive()) {
                throw new AppException(ErrorCode.PROMOTION_INACTIVE);
            }
            if (promotion.getEndDate() != null && Instant.now().isAfter(promotion.getEndDate())) {
                throw new AppException(ErrorCode.PROMOTION_EXPIRED);
            }
            userPromotionRepository.save(UserPromotion.builder()
                    .userPromoId(UUID.randomUUID().toString())
                    .promotion(promotion)
                    .user(user)
                    .status("SAVED")
                    .claimedAt(Instant.now())
                    .build());
            isSaved = true;
        }

        int newSaveCount = (int) userPromotionRepository.countByPromotionPromoId(promoId);
        promotion.setSaveCount(newSaveCount);
        promotionRepository.save(promotion);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("promoId", promoId);
        res.put("isSaved", isSaved);
        res.put("saveCount", newSaveCount);
        return res;
    }

    /**
     * Bình chọn xác nhận ưu đãi từ cộng đồng sinh viên:
     * - STILL_VALID: "Còn áp dụng"
     * - EXPIRED: "Đã hết ưu đãi"
     * Nhấn lại cùng lựa chọn sẽ hủy bình chọn; nhấn lựa chọn còn lại sẽ chuyển bình chọn.
     */
    @Transactional
    public Map<String, Object> votePromotion(String userId, String promoId, String rawVoteType) {
        String voteType = rawVoteType != null ? rawVoteType.trim().toUpperCase(Locale.ROOT) : "";
        if (!VOTE_STILL_VALID.equals(voteType) && !VOTE_EXPIRED.equals(voteType)) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Loại xác nhận chỉ hỗ trợ STILL_VALID hoặc EXPIRED.");
        }

        Promotion promotion = promotionRepository.findById(promoId)
                .orElseThrow(() -> new AppException(ErrorCode.PROMOTION_NOT_FOUND));

        Optional<PromotionVote> existingOpt = promotionVoteRepository.findByPromoIdAndUserId(promoId, userId);
        String resultingVote;

        if (existingOpt.isPresent()) {
            PromotionVote existing = existingOpt.get();
            if (voteType.equalsIgnoreCase(existing.getVoteType())) {
                promotionVoteRepository.delete(existing);
                resultingVote = null;
            } else {
                existing.setVoteType(voteType);
                existing.setUpdatedAt(Instant.now());
                promotionVoteRepository.save(existing);
                resultingVote = voteType;
            }
        } else {
            promotionVoteRepository.save(PromotionVote.builder()
                    .promoId(promoId)
                    .userId(userId)
                    .voteType(voteType)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build());
            resultingVote = voteType;

            // Cộng điểm sinh viên cho lần đầu xác nhận thực tế ưu đãi
            try {
                studentProfileService.awardPoints(
                        userId,
                        2,
                        "DEAL_VERIFY",
                        "Xác nhận tình trạng ưu đãi: " + promotion.getTitle(),
                        promoId,
                        false
                );
            } catch (Exception e) {
                log.warn("Không thể cộng điểm xác nhận ưu đãi cho user {}: {}", userId, e.getMessage());
            }
        }

        int confirmCount = (int) promotionVoteRepository.countByPromoIdAndVoteType(promoId, VOTE_STILL_VALID);
        int reportExpiredCount = (int) promotionVoteRepository.countByPromoIdAndVoteType(promoId, VOTE_EXPIRED);
        promotion.setConfirmCount(confirmCount);
        promotion.setReportExpiredCount(reportExpiredCount);

        // Nếu cộng đồng báo đã hết từ 5 lượt trở lên và gấp đôi lượt xác nhận còn áp dụng -> tự động ẩn ưu đãi
        if (reportExpiredCount >= 5 && reportExpiredCount >= confirmCount * 2) {
            promotion.setActive(false);
        }

        promotionRepository.save(promotion);
        evictPromoCache(promotion.getPlaceId());

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("promoId", promoId);
        res.put("myVote", resultingVote);
        res.put("confirmCount", confirmCount);
        res.put("reportExpiredCount", reportExpiredCount);
        res.put("isActive", promotion.isActive());
        return res;
    }

    /**
     * Lấy danh sách ưu đãi đã lưu của sinh viên (cho màn Đã lưu -> tab Ưu đãi).
     */
    @Transactional(readOnly = true)
    public List<PromotionResponse> getMySavedPromotions(String userId) {
        List<UserPromotion> savedList = userPromotionRepository.findByUserUserIdOrderByClaimedAtDesc(userId);
        List<Promotion> promos = savedList.stream()
                .map(UserPromotion::getPromotion)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return mapAndEnrich(promos, userId);
    }

    /**
     * Kiểm tra mã code trùng (giữ tương thích cho trường hợp quán có nhập mã tùy chọn).
     */
    @Transactional(readOnly = true)
    public Map<String, Object> checkPromoCodeAvailable(String placeId, String promoCode) {
        String code = promoCode != null ? promoCode.trim().toUpperCase(Locale.ROOT) : "";
        boolean isDuplicate = !code.isEmpty()
                && promotionRepository.existsByRestaurantPlaceIdAndPromoCodeIgnoreCaseAndActiveTrue(placeId, code);

        Map<String, Object> res = new HashMap<>();
        res.put("placeId", placeId);
        res.put("promoCode", code);
        res.put("isDuplicate", isDuplicate);
        res.put("isAvailable", !isDuplicate);
        return res;
    }

    private void checkCanManagePromotion(Promotion promotion, String userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null && user.getRole() == Role.ADMIN) {
            return;
        }
        Restaurant restaurant = promotion.getRestaurant();
        boolean isPlaceOwner = restaurant != null && restaurant.getOwner() != null
                && userId.equals(restaurant.getOwner().getUserId());
        boolean isCreator = promotion.getCreatedBy() != null
                && userId.equals(promotion.getCreatedBy().getUserId());
        if (!isPlaceOwner && !isCreator) {
            throw new AppException(ErrorCode.FORBIDDEN_NOT_OWNER);
        }
    }

    private void validatePromotionRequest(PromotionCreateRequest request) {
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Tiêu đề ưu đãi không được để trống.");
        }
        if (request.getStartDate() != null && request.getEndDate() != null
                && request.getEndDate().isBefore(request.getStartDate())) {
            throw new AppException(ErrorCode.INVALID_DATE_RANGE, "Ngày kết thúc phải diễn ra sau ngày bắt đầu.");
        }
        if (request.getEndDate() != null && request.getEndDate().isBefore(Instant.now())) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Ngày hết hạn phải ở trong tương lai.");
        }
    }

    private String buildDefaultDealTag(String discountType, BigDecimal discountValue) {
        if ("PERCENT".equalsIgnoreCase(discountType) && discountValue.compareTo(BigDecimal.ZERO) > 0) {
            return "Giảm " + discountValue.stripTrailingZeros().toPlainString() + "%";
        }
        if ("FIXED".equalsIgnoreCase(discountType) && discountValue.compareTo(BigDecimal.ZERO) > 0) {
            if (discountValue.compareTo(new BigDecimal("1000")) >= 0) {
                return "Giảm " + discountValue.divide(new BigDecimal("1000"), 0, java.math.RoundingMode.DOWN).toPlainString() + "K";
            }
            return "Giảm " + discountValue.stripTrailingZeros().toPlainString() + "đ";
        }
        if ("FREEBIE".equalsIgnoreCase(discountType)) {
            return "Tặng kèm";
        }
        if ("COMBO".equalsIgnoreCase(discountType)) {
            return "Combo SV";
        }
        return "Ưu đãi SV";
    }

    private List<PromotionResponse> mapAndEnrich(List<Promotion> promotions, String currentUserId) {
        if (promotions == null || promotions.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> savedIds = Collections.emptySet();
        Map<String, String> voteByPromo = Collections.emptyMap();

        if (currentUserId != null && !currentUserId.isBlank()) {
            List<String> promoIds = promotions.stream()
                    .map(Promotion::getPromoId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            if (!promoIds.isEmpty()) {
                savedIds = new HashSet<>(userPromotionRepository.findSavedPromoIdsByUserIdAndPromoIds(currentUserId, promoIds));
                voteByPromo = promotionVoteRepository.findByUserIdAndPromoIdIn(currentUserId, promoIds).stream()
                        .collect(Collectors.toMap(PromotionVote::getPromoId, PromotionVote::getVoteType, (a, b) -> a));
            }
        }

        final Set<String> finalSavedIds = savedIds;
        final Map<String, String> finalVotes = voteByPromo;
        return promotions.stream()
                .map(p -> mapToResponse(p, finalSavedIds.contains(p.getPromoId()), finalVotes.get(p.getPromoId())))
                .collect(Collectors.toList());
    }

    private PromotionResponse mapToResponse(Promotion p, boolean isSaved, String myVote) {
        String resolvedTag = (p.getDealTag() != null && !p.getDealTag().isBlank())
                ? p.getDealTag()
                : buildDefaultDealTag(p.getDiscountType(), p.getDiscountValue() != null ? p.getDiscountValue() : BigDecimal.ZERO);

        String creatorName = null;
        String creatorRole = null;
        if (p.getCreatedBy() != null) {
            creatorName = p.getCreatedBy().getFullName();
            if (creatorName == null || creatorName.isBlank()) {
                creatorName = p.getCreatedBy().getUsername();
            }
            creatorRole = p.getCreatedBy().getRole() != null ? p.getCreatedBy().getRole().name() : null;
        }

        int qty = p.getQuantity() != null ? p.getQuantity() : 0;
        int used = p.getUsedCount() != null ? p.getUsedCount() : 0;
        int remaining = qty > 0 ? Math.max(0, qty - used) : 0;

        return PromotionResponse.builder()
                .promoId(p.getPromoId())
                .placeId(p.getPlaceId())
                .placeName(p.getRestaurant() != null ? p.getRestaurant().getName() : null)
                .title(p.getTitle())
                .description(p.getDescription())
                .dealTag(resolvedTag)
                .conditionText(p.getConditionText())
                .promoCode(p.getPromoCode())
                .discountType(p.getDiscountType())
                .discountValue(p.getDiscountValue())
                .minOrderValue(p.getMinOrderValue())
                .quantity(qty)
                .usedCount(used)
                .remainingCount(remaining)
                .confirmCount(p.getConfirmCount() != null ? p.getConfirmCount() : 0)
                .reportExpiredCount(p.getReportExpiredCount() != null ? p.getReportExpiredCount() : 0)
                .saveCount(p.getSaveCount() != null ? p.getSaveCount() : 0)
                .isSaved(isSaved)
                .myVote(myVote)
                .createdByName(creatorName)
                .createdByRole(creatorRole)
                .startDate(p.getStartDate())
                .endDate(p.getEndDate())
                .isActive(p.isActive())
                .approvalStatus(p.getApprovalStatus() != null ? p.getApprovalStatus() : "APPROVED")
                .rejectionReason(p.getRejectionReason())
                .createdAt(p.getCreatedAt())
                .build();
    }

    private void evictPromoCache(String placeId) {
        if (placeId == null || placeId.isBlank()) return;
        try {
            redisTemplate.delete(PROMO_CACHE_PREFIX + placeId);
        } catch (Exception e) {
            log.warn("Không thể xóa cache ưu đãi quán {}: {}", placeId, e.getMessage());
        }
    }
}
