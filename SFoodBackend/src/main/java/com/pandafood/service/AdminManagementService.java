package com.pandafood.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.*;
import com.pandafood.dto.menu.MenuItemContributionReviewRequest;
import com.pandafood.dto.notification.NotificationCreateRequest;
import com.pandafood.entity.*;
import com.pandafood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminManagementService {

    private final PromotionRepository promotionRepository;
    private final MenuItemContributionRepository menuContributionRepository;
    private final MenuItemContributionService menuItemContributionService;
    private final UniversityRepository universityRepository;
    private final FoodTagRepository foodTagRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuCategoryRepository menuCategoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final PlaceHighlightRepository placeHighlightRepository;
    private final PlaceCategoryRepository placeCategoryRepository;
    private final PlaceTagRepository placeTagRepository;
    private final ReviewRepository reviewRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final AdminProfileRepository adminProfileRepository;
    private final OwnerProfileRepository ownerProfileRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final StudentProfileService studentProfileService;
    private final PointTransactionRepository pointTransactionRepository;
    private final WeeklyLeaderboardRepository weeklyLeaderboardRepository;
    private final LeaderboardService leaderboardService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserDeviceRepository userDeviceRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    // =========================================================================
    // 1. PROMOTIONS APPROVAL & MODERATION (ADMIN CHỈ DUYỆT / TỪ CHỐI / ẨN / XÓA)
    // =========================================================================

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getPromotions(String status, String search, int page, int size) {
        String statusFilter = status != null ? status.trim().toUpperCase(Locale.ROOT) : "PENDING";
        String query = normalize(search);

        List<Promotion> all = promotionRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<Promotion> filtered = all.stream()
                .filter(p -> {
                    String approval = resolveApprovalStatus(p);
                    if (!"ALL".equals(statusFilter) && !statusFilter.equals(approval)) {
                        return false;
                    }
                    if (query.isEmpty()) return true;
                    return containsNormalized(p.getTitle(), query)
                            || containsNormalized(p.getDescription(), query)
                            || containsNormalized(p.getPromoCode(), query)
                            || (p.getRestaurant() != null && containsNormalized(p.getRestaurant().getName(), query))
                            || (p.getCreatedBy() != null && containsNormalized(p.getCreatedBy().getFullName(), query));
                })
                .collect(Collectors.toList());

        return paginateList(filtered, page, size, this::toAdminPromotionMap);
    }

    @Transactional
    public Map<String, Object> approvePromotion(String promoId, String adminId) {
        Promotion p = promotionRepository.findById(promoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PROMOTION_NOT_FOUND));
        p.setApprovalStatus("APPROVED");
        p.setActive(true);
        p.setReviewedBy(adminId);
        p.setRejectionReason(null);
        Promotion saved = promotionRepository.save(p);
        evictPromoCache(p.getPlaceId());

        if (p.getCreatedBy() != null && !p.getCreatedBy().getUserId().equals(adminId)) {
            sendNotificationSafe(
                    p.getCreatedBy().getUserId(),
                    adminId,
                    "Ưu đãi đã được phê duyệt",
                    "Ưu đãi \"" + p.getTitle() + "\" đã được Quản trị viên phê duyệt và hiển thị tới sinh viên.",
                    "PLACE",
                    p.getPlaceId()
            );
        }
        return toAdminPromotionMap(saved);
    }

    @Transactional
    public Map<String, Object> rejectPromotion(String promoId, String reason, String adminId) {
        Promotion p = promotionRepository.findById(promoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PROMOTION_NOT_FOUND));
        String finalReason = (reason != null && !reason.isBlank()) ? reason.trim() : "Thông tin ưu đãi chưa đáp ứng quy định.";
        p.setApprovalStatus("REJECTED");
        p.setActive(false);
        p.setReviewedBy(adminId);
        p.setRejectionReason(finalReason);
        Promotion saved = promotionRepository.save(p);
        evictPromoCache(p.getPlaceId());

        if (p.getCreatedBy() != null && !p.getCreatedBy().getUserId().equals(adminId)) {
            sendNotificationSafe(
                    p.getCreatedBy().getUserId(),
                    adminId,
                    "Ưu đãi bị từ chối",
                    "Ưu đãi \"" + p.getTitle() + "\" không được duyệt. Lý do: " + finalReason,
                    "PLACE",
                    p.getPlaceId()
            );
        }
        return toAdminPromotionMap(saved);
    }

    @Transactional
    public Map<String, Object> updatePromotionActive(String promoId, boolean active, String adminId) {
        Promotion p = promotionRepository.findById(promoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PROMOTION_NOT_FOUND));
        p.setActive(active);
        if (active && !"APPROVED".equalsIgnoreCase(resolveApprovalStatus(p))) {
            p.setApprovalStatus("APPROVED");
            p.setReviewedBy(adminId);
        }
        Promotion saved = promotionRepository.save(p);
        evictPromoCache(p.getPlaceId());
        return toAdminPromotionMap(saved);
    }

    @Transactional
    public void deletePromotion(String promoId) {
        Promotion p = promotionRepository.findById(promoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PROMOTION_NOT_FOUND));
        String placeId = p.getPlaceId();
        promotionRepository.delete(p);
        evictPromoCache(placeId);
    }

    // =========================================================================
    // 2. MENU ITEM CONTRIBUTIONS APPROVAL
    // =========================================================================

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getMenuContributions(String status, int page, int size) {
        String statusFilter = status != null ? status.trim().toUpperCase(Locale.ROOT) : "PENDING";
        List<MenuItemContribution> all = menuContributionRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<MenuItemContribution> filtered = all.stream()
                .filter(c -> "ALL".equals(statusFilter) || statusFilter.equalsIgnoreCase(c.getStatus()))
                .collect(Collectors.toList());
        return paginateList(filtered, page, size, this::toAdminMenuContributionMap);
    }

    @Transactional
    public Map<String, Object> reviewMenuContribution(
            String contributionId,
            String status,
            String rejectionReason,
            String adminId
    ) {
        MenuItemContributionReviewRequest req = new MenuItemContributionReviewRequest();
        req.setStatus(status);
        req.setRejectionReason(rejectionReason);
        menuItemContributionService.reviewContribution(adminId, contributionId, req);
        MenuItemContribution updated = menuContributionRepository.findById(contributionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CONTRIBUTION_NOT_FOUND));
        return toAdminMenuContributionMap(updated);
    }

    // =========================================================================
    // 3. UNIVERSITIES CRUD
    // =========================================================================

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getUniversities(String search, String status) {
        String query = normalize(search);
        String statusFilter = status != null ? status.trim().toUpperCase(Locale.ROOT) : "ALL";
        return universityRepository.findAll().stream()
                .sorted(Comparator.comparing((University u) -> u.getSortOrder() != null ? u.getSortOrder() : Integer.MAX_VALUE)
                        .thenComparing(University::getName, Comparator.nullsLast(String::compareToIgnoreCase)))
                .filter(u -> {
                    if ("ACTIVE".equals(statusFilter) && !u.isActive()) return false;
                    if ("HIDDEN".equals(statusFilter) && u.isActive()) return false;
                    if (query.isEmpty()) return true;
                    return containsNormalized(u.getName(), query)
                            || containsNormalized(u.getShortName(), query)
                            || containsNormalized(u.getProvince(), query)
                            || containsNormalized(u.getAddress(), query);
                })
                .map(this::toAdminUniversityMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> saveUniversity(String id, Map<String, Object> body) {
        String name = str(body.get("name"));
        String shortName = str(body.get("shortName"));
        if (name == null || shortName == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Vui lòng nhập tên trường và tên viết tắt.");
        }
        University uni = (id != null && !id.isBlank())
                ? universityRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.UNIVERSITY_NOT_FOUND))
                : University.builder().id("uni_" + UUID.randomUUID().toString().substring(0, 8)).build();

        uni.setName(name);
        uni.setShortName(shortName);
        uni.setProvince(str(body.get("province")));
        uni.setAddress(str(body.get("address")));
        uni.setWebsite(str(body.get("website")));
        uni.setLogoUrl(str(body.get("logoUrl")));
        if (body.get("latitude") != null && !String.valueOf(body.get("latitude")).isBlank()) {
            uni.setLatitude(toBigDecimal(body.get("latitude")));
        }
        if (body.get("longitude") != null && !String.valueOf(body.get("longitude")).isBlank()) {
            uni.setLongitude(toBigDecimal(body.get("longitude")));
        }
        if (body.get("sortOrder") instanceof Number num) {
            uni.setSortOrder(num.intValue());
        } else if (uni.getSortOrder() == null) {
            uni.setSortOrder(0);
        }
        if (body.containsKey("active")) {
            uni.setActive(Boolean.TRUE.equals(body.get("active")));
        }
        return toAdminUniversityMap(universityRepository.save(uni));
    }

    @Transactional
    public List<Map<String, Object>> reorderUniversities(List<String> orderedIds) {
        if (orderedIds == null || orderedIds.isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Danh sách thứ tự trường đại học không được để trống.");
        }
        List<University> all = universityRepository.findAll().stream()
                .sorted(Comparator.comparing((University u) -> u.getSortOrder() != null ? u.getSortOrder() : Integer.MAX_VALUE)
                        .thenComparing(University::getName, Comparator.nullsLast(String::compareToIgnoreCase)))
                .collect(Collectors.toList());
        Map<String, University> byId = new LinkedHashMap<>();
        for (University u : all) {
            byId.put(u.getId(), u);
        }
        int order = 1;
        Set<String> seen = new HashSet<>();
        for (String id : orderedIds) {
            University u = byId.get(id);
            if (u != null && seen.add(id)) {
                u.setSortOrder(order++);
            }
        }
        for (University u : all) {
            if (!seen.contains(u.getId())) {
                u.setSortOrder(order++);
            }
        }
        universityRepository.saveAll(all);
        return getUniversities(null, "ALL");
    }

    @Transactional
    public Map<String, Object> updateUniversityStatus(String id, boolean active) {
        University uni = universityRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNIVERSITY_NOT_FOUND));
        uni.setActive(active);
        return toAdminUniversityMap(universityRepository.save(uni));
    }

    @Transactional
    public void deleteUniversity(String id) {
        University uni = universityRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNIVERSITY_NOT_FOUND));
        universityRepository.delete(uni);
    }

    // =========================================================================
    // 4. FOOD TAGS CRUD
    // =========================================================================

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTags(String search, String groupType, String status) {
        String query = normalize(search);
        String groupFilter = groupType != null ? groupType.trim().toUpperCase(Locale.ROOT) : "ALL";
        String statusFilter = status != null ? status.trim().toUpperCase(Locale.ROOT) : "ALL";

        return foodTagRepository.findAll(Sort.by(Sort.Direction.ASC, "sortOrder").and(Sort.by("name"))).stream()
                .filter(t -> {
                    if ("ACTIVE".equals(statusFilter) && !t.isActive()) return false;
                    if ("HIDDEN".equals(statusFilter) && t.isActive()) return false;
                    if (!"ALL".equals(groupFilter) && !groupFilter.equalsIgnoreCase(t.getGroupType())) return false;
                    if (query.isEmpty()) return true;
                    return containsNormalized(t.getName(), query)
                            || containsNormalized(t.getCode(), query)
                            || containsNormalized(t.getType(), query);
                })
                .map(this::toAdminTagMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> saveTag(String tagId, Map<String, Object> body) {
        String name = str(body.get("name"));
        if (name == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Vui lòng nhập tên nhãn.");
        }
        String groupType = str(body.get("groupType"));
        if (groupType == null || !Set.of("SPACE", "FACILITY", "VIBE").contains(groupType.toUpperCase(Locale.ROOT))) {
            groupType = "FACILITY";
        } else {
            groupType = groupType.toUpperCase(Locale.ROOT);
        }

        FoodTag tag = (tagId != null && !tagId.isBlank())
                ? foodTagRepository.findById(tagId).orElseThrow(() -> new BusinessException(ErrorCode.TARGET_NOT_FOUND))
                : FoodTag.builder().tagId(UUID.randomUUID().toString()).createdAt(Instant.now()).build();

        tag.setName(name);
        tag.setCode(str(body.get("code")) != null ? str(body.get("code")).toUpperCase(Locale.ROOT) : null);
        tag.setGroupType(groupType);
        tag.setType(str(body.get("type")) != null ? str(body.get("type")).toUpperCase(Locale.ROOT) : groupType);
        tag.setIcon(str(body.get("icon")));
        if (body.get("sortOrder") instanceof Number num) {
            tag.setSortOrder(num.intValue());
        }
        if (body.containsKey("active")) {
            tag.setActive(Boolean.TRUE.equals(body.get("active")));
        }
        return toAdminTagMap(foodTagRepository.save(tag));
    }

    @Transactional
    public Map<String, Object> updateTagStatus(String tagId, boolean active) {
        FoodTag tag = foodTagRepository.findById(tagId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TARGET_NOT_FOUND));
        tag.setActive(active);
        return toAdminTagMap(foodTagRepository.save(tag));
    }

    @Transactional
    public void deleteTag(String tagId) {
        FoodTag tag = foodTagRepository.findById(tagId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TARGET_NOT_FOUND));
        foodTagRepository.delete(tag);
    }

    @Transactional
    public List<Map<String, Object>> reorderTags(List<String> orderedIds) {
        if (orderedIds == null || orderedIds.isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Danh sách thứ tự nhãn không được để trống.");
        }
        List<FoodTag> all = foodTagRepository.findAll(Sort.by(Sort.Direction.ASC, "sortOrder").and(Sort.by("name")));
        Map<String, FoodTag> byId = new LinkedHashMap<>();
        for (FoodTag t : all) {
            byId.put(t.getTagId(), t);
        }
        int order = 1;
        Set<String> seen = new HashSet<>();
        for (String id : orderedIds) {
            FoodTag t = byId.get(id);
            if (t != null && seen.add(id)) {
                t.setSortOrder(order++);
            }
        }
        for (FoodTag t : all) {
            if (!seen.contains(t.getTagId())) {
                t.setSortOrder(order++);
            }
        }
        foodTagRepository.saveAll(all);
        return getTags(null, "ALL", "ALL");
    }

    // =========================================================================
    // 5. PLACES, MENU & HIGHLIGHTS MANAGEMENT
    // =========================================================================

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getPlaces(String search, String status, int page, int size) {
        String query = normalize(search);
        String statusFilter = status != null ? status.trim().toUpperCase(Locale.ROOT) : "ALL";

        List<Restaurant> all = restaurantRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<Restaurant> filtered = all.stream()
                .filter(r -> {
                    if ("ACTIVE".equals(statusFilter) && !r.isActive()) return false;
                    if ("HIDDEN".equals(statusFilter) && r.isActive()) return false;
                    if ("PARTNER".equals(statusFilter) && !r.isPartner()) return false;
                    if ("PENDING".equals(statusFilter) && !"PENDING".equalsIgnoreCase(r.getVerificationStatus())) return false;
                    if (query.isEmpty()) return true;
                    return containsNormalized(r.getName(), query)
                            || containsNormalized(r.getAddress(), query)
                            || containsNormalized(r.getPhone(), query)
                            || (r.getOwner() != null && containsNormalized(r.getOwner().getFullName(), query))
                            || (r.getUniversity() != null && containsNormalized(r.getUniversity().getName(), query));
                })
                .collect(Collectors.toList());

        return paginateList(filtered, page, size, this::toAdminPlaceMap);
    }

    @Transactional
    public Map<String, Object> updatePlace(String placeId, Map<String, Object> body) {
        Restaurant r = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PLACE_NOT_FOUND));
        if (str(body.get("name")) != null) r.setName(str(body.get("name")));
        if (str(body.get("address")) != null) r.setAddress(str(body.get("address")));
        if (body.containsKey("phone")) r.setPhone(str(body.get("phone")));
        if (body.containsKey("openingHours")) r.setOpeningHours(str(body.get("openingHours")));
        if (body.containsKey("description")) r.setDescription(str(body.get("description")));
        if (body.containsKey("active")) r.setActive(Boolean.TRUE.equals(body.get("active")));
        if (body.containsKey("partner")) r.setPartner(Boolean.TRUE.equals(body.get("partner")));
        if (str(body.get("verificationStatus")) != null) {
            r.setVerificationStatus(str(body.get("verificationStatus")).toUpperCase(Locale.ROOT));
        }
        return toAdminPlaceMap(restaurantRepository.save(r));
    }

    @Transactional
    public Map<String, Object> updatePlaceStatus(String placeId, boolean active) {
        Restaurant r = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PLACE_NOT_FOUND));
        r.setActive(active);
        if (active && "HIDDEN".equalsIgnoreCase(r.getVerificationStatus())) {
            r.setVerificationStatus("APPROVED");
        } else if (!active) {
            r.setVerificationStatus("HIDDEN");
        }
        return toAdminPlaceMap(restaurantRepository.save(r));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getPlaceMenuAndHighlights(String placeId) {
        Restaurant r = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PLACE_NOT_FOUND));

        List<Map<String, Object>> menuItems = menuItemRepository.findAll().stream()
                .filter(m -> m.getRestaurant() != null && placeId.equals(m.getRestaurant().getPlaceId()))
                .sorted(Comparator.comparing(MenuItem::getSortOrder, Comparator.nullsLast(Integer::compareTo)))
                .map(m -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("itemId", m.getItemId());
                    map.put("name", m.getName());
                    map.put("price", m.getPrice());
                    map.put("categoryName", m.getCategory() != null ? m.getCategory().getName() : "Khác");
                    map.put("imageUrl", m.getImageUrl());
                    map.put("available", m.isAvailable());
                    map.put("active", m.isActive());
                    return map;
                })
                .collect(Collectors.toList());

        List<Map<String, Object>> highlights = placeHighlightRepository.findAll().stream()
                .filter(h -> h.getRestaurant() != null && placeId.equals(h.getRestaurant().getPlaceId()))
                .map(h -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("highlightId", h.getHighlightId());
                    map.put("title", h.getTitle());
                    map.put("content", h.getContent());
                    map.put("active", h.isActive());
                    return map;
                })
                .collect(Collectors.toList());

        List<String> categoryNames = placeCategoryRepository.findAll().stream()
                .filter(pc -> placeId.equals(pc.getPlaceId()) && pc.getCategory() != null)
                .map(pc -> pc.getCategory().getName())
                .collect(Collectors.toList());

        List<String> tagNames = placeTagRepository.findActiveByPlaceIdOrderByVoteCountDesc(placeId).stream()
                .filter(pt -> pt.getTag() != null)
                .map(pt -> pt.getTag().getName())
                .collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("place", toAdminPlaceMap(r));
        result.put("menuItems", menuItems);
        result.put("highlights", highlights);
        result.put("categories", categoryNames);
        result.put("tags", tagNames);
        return result;
    }

    @Transactional
    public Map<String, Object> toggleMenuItemAvailability(String itemId, boolean available) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_ITEM_NOT_FOUND));
        item.setAvailable(available);
        MenuItem saved = menuItemRepository.save(item);
        return Map.of("itemId", saved.getItemId(), "available", saved.isAvailable());
    }

    @Transactional
    public void deleteMenuItem(String itemId) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MENU_ITEM_NOT_FOUND));
        menuItemRepository.delete(item);
    }

    @Transactional
    public void deletePlaceHighlight(String highlightId) {
        PlaceHighlight h = placeHighlightRepository.findById(highlightId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TARGET_NOT_FOUND));
        placeHighlightRepository.delete(h);
    }

    // =========================================================================
    // 6. REVIEWS MODERATION
    // =========================================================================

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getReviews(String search, String status, int rating, int page, int size) {
        String query = normalize(search);
        String statusFilter = status != null ? status.trim().toUpperCase(Locale.ROOT) : "ALL";

        List<Review> all = reviewRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<Review> filtered = all.stream()
                .filter(rev -> {
                    if ("ACTIVE".equals(statusFilter) && !rev.isActive()) return false;
                    if ("HIDDEN".equals(statusFilter) && rev.isActive()) return false;
                    if (rating >= 1 && rating <= 5) {
                        int rInt = rev.getRating() != null ? rev.getRating().intValue() : 0;
                        if (rInt != rating) return false;
                    }
                    if (query.isEmpty()) return true;
                    return containsNormalized(rev.getContent(), query)
                            || (rev.getUser() != null && containsNormalized(rev.getUser().getFullName(), query))
                            || (rev.getRestaurant() != null && containsNormalized(rev.getRestaurant().getName(), query));
                })
                .collect(Collectors.toList());

        return paginateList(filtered, page, size, this::toAdminReviewMap);
    }

    @Transactional
    public Map<String, Object> updateReviewStatus(String reviewId, boolean active, String reason, String adminId) {
        Review rev = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_NOT_FOUND));
        rev.setActive(active);
        Review saved = reviewRepository.save(rev);
        recalculatePlaceRating(rev.getRestaurant());

        if (!active && rev.getUser() != null && !rev.getUser().getUserId().equals(adminId)) {
            sendNotificationSafe(
                    rev.getUser().getUserId(),
                    adminId,
                    "Đánh giá của bạn đã bị ẩn",
                    "Đánh giá tại quán " + (rev.getRestaurant() != null ? rev.getRestaurant().getName() : "") +
                            " đã bị quản trị viên ẩn." + (reason != null && !reason.isBlank() ? " Lý do: " + reason.trim() : ""),
                    "REVIEW",
                    reviewId
            );
        }
        return toAdminReviewMap(saved);
    }

    @Transactional
    public void deleteReview(String reviewId) {
        Review rev = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_NOT_FOUND));
        Restaurant place = rev.getRestaurant();
        reviewRepository.delete(rev);
        recalculatePlaceRating(place);
    }

    // =========================================================================
    // 7. SYSTEM HUB: NOTIFICATIONS, PROFILES, POINTS/LEADERBOARD, SESSIONS/DEVICES
    // =========================================================================

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getNotifications(int page, int size) {
        List<Notification> all = notificationRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        return paginateList(all, page, size, n -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("notificationId", n.getNotificationId());
            m.put("userId", n.getUser() != null ? n.getUser().getUserId() : null);
            m.put("recipientName", n.getUser() != null ? n.getUser().getFullName() : "N/A");
            m.put("title", n.getTitle());
            m.put("content", n.getContent());
            m.put("type", n.getType());
            m.put("read", n.isRead());
            m.put("createdAt", n.getCreatedAt());
            return m;
        });
    }

    @Transactional
    public Map<String, Object> broadcastNotification(Map<String, Object> body, String adminId) {
        String title = str(body.get("title"));
        String content = str(body.get("content"));
        String targetRole = str(body.get("targetRole"));
        String singleUserId = str(body.get("userId"));
        if (title == null || content == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Vui lòng nhập tiêu đề và nội dung thông báo.");
        }

        List<User> recipients;
        if (singleUserId != null) {
            recipients = userRepository.findById(singleUserId).map(List::of).orElse(Collections.emptyList());
        } else {
            String roleFilter = targetRole != null ? targetRole.toUpperCase(Locale.ROOT) : "ALL";
            recipients = userRepository.findAll().stream()
                    .filter(u -> u.getStatus() != UserStatus.BANNED)
                    .filter(u -> "ALL".equals(roleFilter) || (u.getRole() != null && roleFilter.equals(u.getRole().name())))
                    .collect(Collectors.toList());
        }

        int sent = 0;
        for (User u : recipients) {
            sendNotificationSafe(u.getUserId(), adminId, title, content, "SYSTEM", null);
            sent++;
        }
        return Map.of("sentCount", sent);
    }

    @Transactional
    public void deleteNotification(String notificationId) {
        if (!notificationRepository.existsById(notificationId)) {
            throw new BusinessException(ErrorCode.NOTIFICATION_NOT_FOUND);
        }
        notificationRepository.deleteById(notificationId);
    }

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getProfiles(String role, String search, int page, int size) {
        String roleFilter = role != null ? role.trim().toUpperCase(Locale.ROOT) : "STUDENT";
        String query = normalize(search);

        if ("ADMIN".equals(roleFilter)) {
            List<User> admins = userRepository.findAll().stream()
                    .filter(u -> u.getRole() == Role.ADMIN)
                    .filter(u -> query.isEmpty() || containsNormalized(u.getFullName(), query) || containsNormalized(u.getEmail(), query))
                    .collect(Collectors.toList());
            return paginateList(admins, page, size, u -> {
                AdminProfile ap = adminProfileRepository.findById(u.getUserId()).orElse(null);
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("userId", u.getUserId());
                m.put("fullName", u.getFullName());
                m.put("email", u.getEmail());
                m.put("avatarUrl", u.getAvatarUrl());
                m.put("role", "ADMIN");
                m.put("staffId", ap != null ? ap.getStaffId() : "NV_" + u.getUserId().substring(0, Math.min(6, u.getUserId().length())));
                m.put("adminLevel", ap != null ? ap.getAdminLevel() : 1);
                m.put("permissions", ap != null ? ap.getPermissions() : "ALL");
                return m;
            });
        }

        if ("OWNER".equals(roleFilter)) {
            List<User> owners = userRepository.findAll().stream()
                    .filter(u -> u.getRole() == Role.OWNER)
                    .filter(u -> query.isEmpty() || containsNormalized(u.getFullName(), query) || containsNormalized(u.getEmail(), query))
                    .collect(Collectors.toList());
            return paginateList(owners, page, size, u -> {
                OwnerProfile op = ownerProfileRepository.findById(u.getUserId()).orElse(null);
                String placeName = (op != null && op.getPlaceId() != null)
                        ? restaurantRepository.findById(op.getPlaceId()).map(Restaurant::getName).orElse(null)
                        : null;
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("userId", u.getUserId());
                m.put("fullName", u.getFullName());
                m.put("email", u.getEmail());
                m.put("avatarUrl", u.getAvatarUrl());
                m.put("role", "OWNER");
                m.put("verified", op != null && op.isVerified());
                m.put("placeId", op != null ? op.getPlaceId() : null);
                m.put("placeName", placeName);
                m.put("businessLicense", op != null ? op.getBusinessLicense() : null);
                return m;
            });
        }

        List<StudentProfile> students = studentProfileRepository.findAll(Sort.by(Sort.Direction.DESC, "rewardPoints")).stream()
                .filter(sp -> query.isEmpty()
                        || (sp.getUser() != null && (containsNormalized(sp.getUser().getFullName(), query)
                        || containsNormalized(sp.getUser().getEmail(), query)))
                        || containsNormalized(sp.getReviewerBadge(), query))
                .collect(Collectors.toList());
        return paginateList(students, page, size, sp -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("userId", sp.getUserId());
            m.put("fullName", sp.getUser() != null ? sp.getUser().getFullName() : "Sinh viên");
            m.put("email", sp.getUser() != null ? sp.getUser().getEmail() : null);
            m.put("avatarUrl", sp.getUser() != null ? sp.getUser().getAvatarUrl() : null);
            m.put("role", "STUDENT");
            m.put("rewardPoints", sp.getRewardPoints());
            m.put("totalReviews", sp.getTotalReviews());
            m.put("reviewerBadge", sp.getReviewerBadge());
            return m;
        });
    }

    @Transactional
    public Map<String, Object> setOwnerVerified(String userId, boolean verified) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        OwnerProfile op = ownerProfileRepository.findById(userId)
                .orElseGet(() -> OwnerProfile.builder().userId(userId).user(user).build());
        op.setVerified(verified);
        ownerProfileRepository.save(op);
        return Map.of("userId", userId, "verified", op.isVerified());
    }

    @Transactional
    public Map<String, Object> adjustStudentPoints(String userId, int delta, String reason, String adminId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        StudentProfile profile = studentProfileRepository.findById(userId)
                .orElseGet(() -> studentProfileRepository.save(StudentProfile.builder().userId(userId).user(user).build()));

        int current = profile.getRewardPoints() != null ? profile.getRewardPoints() : 0;
        int next = Math.max(0, current + delta);
        profile.setRewardPoints(next);
        studentProfileRepository.save(profile);

        String desc = (reason != null && !reason.isBlank()) ? reason.trim() : "Điều chỉnh điểm bởi Quản trị viên";
        pointTransactionRepository.save(PointTransaction.builder()
                .transactionId(UUID.randomUUID().toString())
                .user(user)
                .pointsDelta(delta)
                .balanceAfter(next)
                .actionType(delta >= 0 ? "ADMIN_BONUS" : "ADMIN_DEDUCT")
                .description(desc)
                .refId(adminId)
                .createdAt(Instant.now())
                .build());

        return Map.of("userId", userId, "rewardPoints", next, "reviewerBadge", profile.getReviewerBadge());
    }

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getPointTransactions(String search, int page, int size) {
        String query = normalize(search);
        List<PointTransaction> all = pointTransactionRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<PointTransaction> filtered = all.stream()
                .filter(pt -> query.isEmpty()
                        || containsNormalized(pt.getDescription(), query)
                        || containsNormalized(pt.getActionType(), query)
                        || (pt.getUser() != null && containsNormalized(pt.getUser().getFullName(), query)))
                .collect(Collectors.toList());
        return paginateList(filtered, page, size, pt -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("transactionId", pt.getTransactionId());
            m.put("userId", pt.getUser() != null ? pt.getUser().getUserId() : null);
            m.put("userName", pt.getUser() != null ? pt.getUser().getFullName() : "N/A");
            m.put("pointsDelta", pt.getPointsDelta());
            m.put("balanceAfter", pt.getBalanceAfter());
            m.put("actionType", pt.getActionType());
            m.put("description", pt.getDescription());
            m.put("createdAt", pt.getCreatedAt());
            return m;
        });
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getLeaderboardSnapshots(String boardType) {
        String type = (boardType != null && !boardType.isBlank()) ? boardType.trim().toUpperCase(Locale.ROOT) : "PLACE";
        return leaderboardService.getWeeklySnapshot(null, type);
    }

    @Transactional
    public Map<String, Object> refreshLeaderboardSnapshot() {
        return leaderboardService.refreshWeeklySnapshot(null, 10);
    }

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getSessions(boolean activeOnly, String search, int page, int size) {
        String query = normalize(search);
        Instant now = Instant.now();
        List<RefreshToken> all = refreshTokenRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<RefreshToken> filtered = all.stream()
                .filter(rt -> {
                    boolean active = rt.getRevokedAt() == null && rt.getExpiresAt() != null && rt.getExpiresAt().isAfter(now);
                    if (activeOnly && !active) return false;
                    if (query.isEmpty()) return true;
                    return containsNormalized(rt.getDeviceInfo(), query)
                            || (rt.getUser() != null && (containsNormalized(rt.getUser().getFullName(), query)
                            || containsNormalized(rt.getUser().getEmail(), query)));
                })
                .collect(Collectors.toList());

        return paginateList(filtered, page, size, rt -> {
            boolean active = rt.getRevokedAt() == null && rt.getExpiresAt() != null && rt.getExpiresAt().isAfter(now);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("tokenId", rt.getTokenId());
            m.put("userId", rt.getUser() != null ? rt.getUser().getUserId() : null);
            m.put("userName", rt.getUser() != null ? rt.getUser().getFullName() : "N/A");
            m.put("userEmail", rt.getUser() != null ? rt.getUser().getEmail() : null);
            m.put("deviceInfo", rt.getDeviceInfo() != null ? rt.getDeviceInfo() : "Thiết bị Android");
            m.put("active", active);
            m.put("expiresAt", rt.getExpiresAt());
            m.put("revokedAt", rt.getRevokedAt());
            m.put("createdAt", rt.getCreatedAt());
            return m;
        });
    }

    @Transactional
    public void revokeSession(String tokenId) {
        RefreshToken rt = refreshTokenRepository.findById(tokenId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID));
        rt.setRevokedAt(Instant.now());
        refreshTokenRepository.save(rt);
    }

    @Transactional
    public int revokeAllUserSessions(String userId) {
        return refreshTokenRepository.revokeAllByUserId(userId, Instant.now());
    }

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getDevices(boolean activeOnly, int page, int size) {
        List<UserDevice> all = userDeviceRepository.findAll(Sort.by(Sort.Direction.DESC, "lastActiveAt"));
        List<UserDevice> filtered = all.stream()
                .filter(d -> !activeOnly || d.isActive())
                .collect(Collectors.toList());
        return paginateList(filtered, page, size, d -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("deviceId", d.getDeviceId());
            m.put("userId", d.getUser() != null ? d.getUser().getUserId() : null);
            m.put("userName", d.getUser() != null ? d.getUser().getFullName() : "N/A");
            m.put("platform", d.getPlatform());
            m.put("deviceName", d.getDeviceName() != null ? d.getDeviceName() : "Thiết bị không tên");
            m.put("active", d.isActive());
            m.put("lastActiveAt", d.getLastActiveAt());
            return m;
        });
    }

    @Transactional
    public Map<String, Object> updateDeviceStatus(String deviceId, boolean active) {
        UserDevice d = userDeviceRepository.findById(deviceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TARGET_NOT_FOUND));
        d.setActive(active);
        userDeviceRepository.save(d);
        return Map.of("deviceId", d.getDeviceId(), "active", d.isActive());
    }

    // =========================================================================
    // MAPPERS & HELPERS
    // =========================================================================

    private String resolveApprovalStatus(Promotion p) {
        return p.getApprovalStatus() != null && !p.getApprovalStatus().isBlank()
                ? p.getApprovalStatus().toUpperCase(Locale.ROOT)
                : "APPROVED";
    }

    private Map<String, Object> toAdminPromotionMap(Promotion p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("promoId", p.getPromoId());
        m.put("placeId", p.getPlaceId());
        m.put("placeName", p.getRestaurant() != null ? p.getRestaurant().getName() : "Quán ăn");
        m.put("title", p.getTitle());
        m.put("description", p.getDescription());
        m.put("dealTag", p.getDealTag());
        m.put("conditionText", p.getConditionText());
        m.put("promoCode", p.getPromoCode());
        m.put("discountType", p.getDiscountType());
        m.put("discountValue", p.getDiscountValue());
        m.put("createdById", p.getCreatedBy() != null ? p.getCreatedBy().getUserId() : null);
        m.put("createdByName", p.getCreatedBy() != null ? p.getCreatedBy().getFullName() : "Chủ quán");
        m.put("createdByRole", p.getCreatedBy() != null && p.getCreatedBy().getRole() != null ? p.getCreatedBy().getRole().name() : "OWNER");
        m.put("approvalStatus", resolveApprovalStatus(p));
        m.put("rejectionReason", p.getRejectionReason());
        m.put("isActive", p.isActive());
        m.put("startDate", p.getStartDate());
        m.put("endDate", p.getEndDate());
        m.put("saveCount", p.getSaveCount());
        m.put("confirmCount", p.getConfirmCount());
        m.put("reportExpiredCount", p.getReportExpiredCount());
        m.put("createdAt", p.getCreatedAt());
        return m;
    }

    private Map<String, Object> toAdminMenuContributionMap(MenuItemContribution c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("contributionId", c.getContributionId());
        m.put("placeId", c.getRestaurant() != null ? c.getRestaurant().getPlaceId() : null);
        m.put("placeName", c.getRestaurant() != null ? c.getRestaurant().getName() : "Quán ăn");
        m.put("userId", c.getUser() != null ? c.getUser().getUserId() : null);
        m.put("contributorName", c.getUser() != null ? c.getUser().getFullName() : "Sinh viên");
        m.put("categoryName", c.getCategoryName());
        m.put("dishName", c.getDishName());
        m.put("price", c.getPrice());
        m.put("description", c.getDescription());
        m.put("photoUrl", c.getPhotoUrl());
        m.put("status", c.getStatus());
        m.put("rejectionReason", c.getRejectionReason());
        m.put("createdAt", c.getCreatedAt());
        return m;
    }

    private Map<String, Object> toAdminUniversityMap(University u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("name", u.getName());
        m.put("shortName", u.getShortName());
        m.put("province", u.getProvince());
        m.put("address", u.getAddress());
        m.put("website", u.getWebsite());
        m.put("logoUrl", u.getLogoUrl());
        m.put("latitude", u.getLatitude());
        m.put("longitude", u.getLongitude());
        m.put("sortOrder", u.getSortOrder() != null ? u.getSortOrder() : 0);
        m.put("isActive", u.isActive());
        return m;
    }

    private Map<String, Object> toAdminTagMap(FoodTag t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("tagId", t.getTagId());
        m.put("code", t.getCode());
        m.put("name", t.getName());
        m.put("groupType", t.getGroupType());
        m.put("type", t.getType());
        m.put("icon", t.getIcon());
        m.put("sortOrder", t.getSortOrder());
        m.put("isActive", t.isActive());
        return m;
    }

    private Map<String, Object> toAdminPlaceMap(Restaurant r) {
        List<String> photos = parseJsonList(r.getPhotos());
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("placeId", r.getPlaceId());
        m.put("name", r.getName());
        m.put("address", r.getAddress());
        m.put("phone", r.getPhone());
        m.put("openingHours", r.getOpeningHours());
        m.put("description", r.getDescription());
        m.put("rating", r.getRating());
        m.put("totalReviews", r.getTotalReviews());
        m.put("isActive", r.isActive());
        m.put("isPartner", r.isPartner());
        m.put("verificationStatus", r.getVerificationStatus());
        m.put("ownerId", r.getOwner() != null ? r.getOwner().getUserId() : null);
        m.put("ownerName", r.getOwner() != null ? r.getOwner().getFullName() : null);
        m.put("universityName", r.getUniversity() != null ? r.getUniversity().getShortName() : null);
        m.put("thumbnailUrl", photos.isEmpty() ? null : photos.get(0));
        m.put("createdAt", r.getCreatedAt());
        return m;
    }

    private Map<String, Object> toAdminReviewMap(Review rev) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("reviewId", rev.getReviewId());
        m.put("placeId", rev.getRestaurant() != null ? rev.getRestaurant().getPlaceId() : null);
        m.put("placeName", rev.getRestaurant() != null ? rev.getRestaurant().getName() : "Quán ăn");
        m.put("userId", rev.getUser() != null ? rev.getUser().getUserId() : null);
        m.put("authorName", rev.getUser() != null ? rev.getUser().getFullName() : "Ẩn danh");
        m.put("authorAvatar", rev.getUser() != null ? rev.getUser().getAvatarUrl() : null);
        m.put("rating", rev.getRating());
        m.put("content", rev.getContent());
        m.put("images", parseJsonList(rev.getMediaUrls()));
        m.put("ownerReply", rev.getOwnerReply());
        m.put("likeCount", rev.getLikeCount());
        m.put("isActive", rev.isActive());
        m.put("createdAt", rev.getCreatedAt());
        return m;
    }

    private void recalculatePlaceRating(Restaurant place) {
        if (place == null) return;
        try {
            Double avg = reviewRepository.calculateAverageRating(place.getPlaceId());
            Long count = reviewRepository.countActiveReviews(place.getPlaceId());
            place.setRating(avg != null ? BigDecimal.valueOf(avg).setScale(2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO);
            place.setTotalReviews(count != null ? count.intValue() : 0);
            restaurantRepository.save(place);
        } catch (Exception e) {
            log.warn("Could not recalculate rating for place {}: {}", place.getPlaceId(), e.getMessage());
        }
    }

    private void sendNotificationSafe(String userId, String senderId, String title, String content, String refType, String refId) {
        try {
            NotificationCreateRequest req = new NotificationCreateRequest();
            req.setUserId(userId);
            req.setSenderId(senderId);
            req.setTitle(title);
            req.setContent(content);
            req.setType("SYSTEM");
            req.setRefType(refType);
            req.setRefId(refId);
            notificationService.createNotification(req);
        } catch (Exception e) {
            log.warn("Failed to send notification to {}: {}", userId, e.getMessage());
        }
    }

    private void evictPromoCache(String placeId) {
        if (placeId == null || placeId.isBlank()) return;
        try {
            redisTemplate.delete("promotions:place:" + placeId);
        } catch (Exception ignored) {}
    }

    private <T> PageResponse<Map<String, Object>> paginateList(
            List<T> items, int page, int size, java.util.function.Function<T, Map<String, Object>> mapper
    ) {
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, 100));
        int total = items.size();
        int from = Math.min(safePage * safeSize, total);
        int to = Math.min(from + safeSize, total);
        List<Map<String, Object>> content = items.subList(from, to).stream().map(mapper).collect(Collectors.toList());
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

    private List<String> parseJsonList(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private BigDecimal toBigDecimal(Object val) {
        try {
            return new BigDecimal(String.valueOf(val).trim());
        } catch (Exception e) {
            return null;
        }
    }

    private String str(Object v) {
        if (v == null) return null;
        String s = String.valueOf(v).trim();
        return s.isEmpty() || "null".equalsIgnoreCase(s) ? null : s;
    }

    private boolean containsNormalized(String source, String normalizedQuery) {
        return source != null && !source.isBlank() && normalize(source).contains(normalizedQuery);
    }

    private String normalize(String input) {
        if (input == null) return "";
        String n = Normalizer.normalize(input.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return n.replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT);
    }
}
