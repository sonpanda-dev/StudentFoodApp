package com.pandafood.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.BusinessException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.common.Role;
import com.pandafood.dto.owner.*;
import com.pandafood.dto.restaurant.RestaurantResponse;
import com.pandafood.entity.*;
import com.pandafood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OwnerService {

    public static final String LOCATION_CHANGE_MARKER = "PLACE_LOCATION_CHANGE";
    public static final String LOCATION_CHANGE_NOTE_PREFIX = "LOCATION_CHANGE::";

    private final PlaceClaimRepository placeClaimRepository;
    private final OwnerProfileRepository ownerProfileRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final MenuItemRepository menuItemRepository;
    private final PromotionRepository promotionRepository;
    private final InteractionRepository interactionRepository;
    private final FavoriteRepository favoriteRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ==========================================
    // 1. SUBMIT PLACE CLAIM (UC-42)
    // ==========================================
    @Transactional
    public PlaceClaimResponse submitPlaceClaim(PlaceClaimRequest request, String currentUserId) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        // Nếu đã là chủ quán và đã có quán liên kết
        Optional<OwnerProfile> existingProfile = ownerProfileRepository.findById(currentUserId);
        if (existingProfile.isPresent() && existingProfile.get().getPlaceId() != null && !existingProfile.get().getPlaceId().isBlank()) {
            throw new BusinessException(ErrorCode.CANNOT_CLAIM_AS_OWNER);
        }

        // Kiểm tra xem người dùng đã có hồ sơ claim nào đang PENDING chưa
        if (placeClaimRepository.existsByOwnerUserIdAndStatus(currentUserId, "PENDING")) {
            throw new BusinessException(ErrorCode.CLAIM_ALREADY_EXISTS);
        }

        Restaurant restaurant = restaurantRepository.findById(request.getPlaceId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PLACE_NOT_FOUND));

        // Kiểm tra xem quán đã có chủ hợp pháp chưa
        if (restaurant.getOwner() != null) {
            throw new BusinessException(ErrorCode.PLACE_ALREADY_CLAIMED);
        }

        // Kiểm tra xem quán có đang bị người khác claim PENDING không
        if (placeClaimRepository.existsByRestaurantPlaceIdAndStatusIn(request.getPlaceId(), List.of("PENDING"))) {
            throw new BusinessException(ErrorCode.PLACE_ALREADY_CLAIMED);
        }

        PlaceClaim claim = PlaceClaim.builder()
                .owner(user)
                .restaurant(restaurant)
                .placeName(restaurant.getName())
                .address(restaurant.getAddress())
                .phone(request.getPhone() != null ? request.getPhone().trim() : restaurant.getPhone())
                .proofImage(request.getEffectiveProofImage())
                .note(request.getEffectiveNote())
                .status("PENDING")
                .build();

        PlaceClaim saved = placeClaimRepository.save(claim);
        log.info("User {} submitted place claim #{} for place {}", currentUserId, saved.getClaimId(), restaurant.getPlaceId());
        return toPlaceClaimResponse(saved);
    }

    // ==========================================
    // 2. GET MY LATEST CLAIM (UC-43)
    // ==========================================
    @Transactional(readOnly = true)
    public PlaceClaimResponse getMyLatestClaim(String currentUserId) {
        return placeClaimRepository.findFirstByOwnerUserIdOrderByCreatedAtDesc(currentUserId)
                .map(this::toPlaceClaimResponse)
                .orElse(null);
    }

    // ==========================================
    // 3. GET ALL MY CLAIMS
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<PlaceClaimResponse> getMyClaims(String currentUserId, Pageable pageable) {
        Page<PlaceClaim> page = placeClaimRepository.findByOwnerUserIdOrderByCreatedAtDesc(currentUserId, pageable);
        List<PlaceClaimResponse> content = page.getContent().stream()
                .map(this::toPlaceClaimResponse)
                .collect(Collectors.toList());

        return PageResponse.<PlaceClaimResponse>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isLast(page.isLast())
                .build();
    }

    // ==========================================
    // 4. GET CLAIM DETAIL
    // ==========================================
    @Transactional(readOnly = true)
    public PlaceClaimResponse getClaimDetail(Integer claimId, String currentUserId) {
        PlaceClaim claim = placeClaimRepository.findById(claimId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CLAIM_NOT_FOUND));

        if (!claim.getOwner().getUserId().equals(currentUserId)) {
            User user = userRepository.findById(currentUserId).orElse(null);
            if (user == null || user.getRole() != Role.ADMIN) {
                throw new BusinessException(ErrorCode.FORBIDDEN);
            }
        }

        return toPlaceClaimResponse(claim);
    }

    // ==========================================
    // 5. CANCEL CLAIM (UC-43)
    // ==========================================
    @Transactional
    public void cancelClaim(Integer claimId, String currentUserId) {
        PlaceClaim claim = placeClaimRepository.findById(claimId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CLAIM_NOT_FOUND));

        if (!claim.getOwner().getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        if (!"PENDING".equalsIgnoreCase(claim.getStatus())) {
            throw new BusinessException(ErrorCode.CLAIM_CANNOT_BE_CANCELLED);
        }

        placeClaimRepository.delete(claim);
        log.info("User {} cancelled claim #{}", currentUserId, claimId);
    }

    // ==========================================
    // 6. RESUBMIT CLAIM (UC-43)
    // ==========================================
    @Transactional
    public PlaceClaimResponse resubmitClaim(Integer claimId, PlaceClaimRequest request, String currentUserId) {
        PlaceClaim claim = placeClaimRepository.findById(claimId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CLAIM_NOT_FOUND));

        if (!claim.getOwner().getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        if (!"REJECTED".equalsIgnoreCase(claim.getStatus())) {
            throw new BusinessException(ErrorCode.CLAIM_NOT_REJECTED);
        }

        if (request.getPhone() != null) claim.setPhone(request.getPhone().trim());
        String proof = request.getEffectiveProofImage();
        List<String> proofImages = request.getEffectiveProofImages();
        if (proof.isBlank() && !proofImages.isEmpty()) {
            proof = proofImages.get(0);
        }
        if (!proof.isBlank()) claim.setProofImage(proof);
        if (!proofImages.isEmpty()) claim.setProofImages(toJson(proofImages));
        String note = request.getEffectiveNote();
        if (note != null) claim.setNote(note);

        claim.setStatus("PENDING");
        claim.setRejectReason(null);
        claim.setReviewedBy(null);

        PlaceClaim updated = placeClaimRepository.save(claim);
        log.info("User {} resubmitted claim #{}", currentUserId, claimId);
        return toPlaceClaimResponse(updated);
    }

    // ==========================================
    // 7. GET OWNER PROFILE (UC-44)
    // ==========================================
    @Transactional(readOnly = true)
    public OwnerProfileResponse getOwnerProfile(String currentUserId) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        OwnerProfile profile = ownerProfileRepository.findById(currentUserId).orElse(null);
        String placeName = null;
        String placeId = null;
        BigDecimal rating = BigDecimal.ZERO;
        int reviewCount = 0;

        if (profile != null) {
            placeId = profile.getPlaceId();
            if (placeId != null && !placeId.isBlank()) {
                Restaurant r = restaurantRepository.findById(placeId).orElse(null);
                if (r != null) {
                    placeName = r.getName();
                    rating = r.getRating();
                    reviewCount = r.getTotalReviews();
                }
            }
        }

        return OwnerProfileResponse.builder()
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(profile != null ? profile.getPhone() : null)
                .businessLicense(profile != null ? profile.getBusinessLicense() : null)
                .verified(profile != null && profile.isVerified())
                .placeId(placeId)
                .placeName(placeName)
                .ratingAverage(rating)
                .reviewCount(reviewCount)
                .build();
    }

    // ==========================================
    // 8. UPDATE OWNER PROFILE (UC-44)
    // ==========================================
    @Transactional
    public OwnerProfileResponse updateOwnerProfile(OwnerProfileUpdateRequest request, String currentUserId) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
            userRepository.save(user);
        }

        OwnerProfile profile = ownerProfileRepository.findById(currentUserId).orElse(null);
        if (profile == null) {
            profile = OwnerProfile.builder()
                    .userId(currentUserId)
                    .user(user)
                    .businessLicense(request.getBusinessLicense())
                    .phone(request.getPhone())
                    .verified(false)
                    .build();
        } else {
            if (request.getBusinessLicense() != null) {
                profile.setBusinessLicense(request.getBusinessLicense().trim());
            }
            if (request.getPhone() != null) {
                profile.setPhone(request.getPhone().trim());
            }
        }
        ownerProfileRepository.save(profile);

        return getOwnerProfile(currentUserId);
    }

    // ==========================================
    // 9. GET OWNER PLACE (UC-44)
    // ==========================================
    @Transactional(readOnly = true)
    public RestaurantResponse getOwnerPlace(String currentUserId) {
        Restaurant restaurant = findPlaceForOwner(currentUserId);
        return toRestaurantResponse(restaurant);
    }

    // ==========================================
    // 10. UPDATE OWNER PLACE (UC-44)
    // ==========================================
    @Transactional
    public RestaurantResponse updateOwnerPlace(OwnerPlaceUpdateRequest request, String currentUserId) {
        Restaurant restaurant = findPlaceForOwner(currentUserId);

        if (request.getName() != null && !request.getName().isBlank()) {
            restaurant.setName(request.getName().trim());
        }
        if (request.getPhoneNumber() != null) {
            restaurant.setPhone(request.getPhoneNumber().trim());
        }
        if (request.getWebsite() != null) {
            String web = request.getWebsite().trim();
            restaurant.setWebsite(web.isEmpty() ? null : web);
        }
        // Địa chỉ & tọa độ quán bị khóa chặt sau khi xác minh — muốn đổi phải gửi yêu cầu lên Admin xét duyệt
        if (request.getLandmarkHint() != null) {
            String hint = request.getLandmarkHint().trim();
            restaurant.setLandmarkHint(hint.isEmpty() ? null : hint);
        }
        if (request.getOpeningHours() != null) {
            restaurant.setOpeningHours(request.getOpeningHours().trim());
        }
        if (request.getTimeSlots() != null) {
            String ts = request.getTimeSlots().trim();
            restaurant.setTimeSlots(ts.isEmpty() ? null : ts);
        }
        if (request.getLiveStatus() != null) {
            String ls = request.getLiveStatus().trim().toUpperCase();
            if (ls.isEmpty()) {
                restaurant.setLiveStatus(null);
                restaurant.setLiveStatusUpdatedAt(null);
            } else {
                restaurant.setLiveStatus(ls);
                restaurant.setLiveStatusUpdatedAt(Instant.now());
                restaurant.setLiveStatusReporterName("Chủ quán");
            }
        }
        if (request.getType() != null && !request.getType().isBlank()) {
            restaurant.setType(request.getType().trim().toUpperCase());
        }
        if (request.getSpotType() != null && !request.getSpotType().isBlank()) {
            restaurant.setSpotType(request.getSpotType().trim().toUpperCase());
        }
        if (request.getDescription() != null) {
            restaurant.setDescription(request.getDescription().trim());
        }
        if (request.getStudentDiscountNote() != null) {
            String note = request.getStudentDiscountNote().trim();
            restaurant.setStudentDiscountNote(note.isEmpty() ? null : note);
        }
        if (request.getGroupFriendly() != null) {
            restaurant.setGroupFriendly(request.getGroupFriendly());
        }
        if (request.getStudyFriendly() != null) {
            restaurant.setStudyFriendly(request.getStudyFriendly());
        }
        if (request.getPriceMin() != null) {
            restaurant.setMinPrice(request.getPriceMin());
        }
        if (request.getPriceMax() != null) {
            restaurant.setMaxPrice(request.getPriceMax());
        }
        if (request.getCuisine() != null) {
            restaurant.setCuisine(request.getCuisine().trim());
        }
        if (request.getAvatarUrl() != null) {
            String av = request.getAvatarUrl().trim();
            restaurant.setAvatarUrl(av.isEmpty() ? null : av);
        }
        if (request.getCoverUrl() != null) {
            String cv = request.getCoverUrl().trim();
            restaurant.setCoverUrl(cv.isEmpty() ? null : cv);
        }
        if (request.getPhotos() != null) {
            try {
                restaurant.setPhotos(objectMapper.writeValueAsString(request.getPhotos()));
            } catch (Exception ignored) {}
        }
        if (request.getAmenities() != null) {
            try {
                restaurant.setAmenities(objectMapper.writeValueAsString(request.getAmenities()));
            } catch (Exception ignored) {}
        }
        if (request.getBestForTags() != null) {
            try {
                restaurant.setBestForTags(objectMapper.writeValueAsString(request.getBestForTags()));
            } catch (Exception ignored) {}
        }

        Restaurant updated = restaurantRepository.save(restaurant);
        log.info("Owner {} updated restaurant {}", currentUserId, updated.getPlaceId());
        return toRestaurantResponse(updated);
    }

    // ==========================================
    // 11. REQUEST DELETE PLACE (UC-47)
    // ==========================================
    @Transactional
    public void requestDeletePlace(PlaceDeleteRequest request, String currentUserId) {
        Restaurant restaurant = findPlaceForOwner(currentUserId);

        Optional<PlaceClaim> latestClaimOpt = placeClaimRepository.findFirstByRestaurantPlaceIdOrderByCreatedAtDesc(restaurant.getPlaceId());
        if (latestClaimOpt.isPresent() && "DELETE_PENDING".equalsIgnoreCase(latestClaimOpt.get().getStatus())) {
            throw new BusinessException(ErrorCode.PLACE_DELETE_REQUEST_PENDING);
        }

        User user = userRepository.findById(currentUserId).orElse(null);
        PlaceClaim deleteClaim = PlaceClaim.builder()
                .owner(user)
                .restaurant(restaurant)
                .placeName(restaurant.getName())
                .address(restaurant.getAddress())
                .phone(restaurant.getPhone() != null ? restaurant.getPhone() : "N/A")
                .proofImage("PLACE_DELETE_REQUEST")
                .note(request != null ? request.getReason() : "Yêu cầu xóa quán từ chủ sở hữu.")
                .status("DELETE_PENDING")
                .build();

        placeClaimRepository.save(deleteClaim);
        log.info("Owner {} submitted delete place request for {}", currentUserId, restaurant.getPlaceId());
    }

    // ==========================================
    // 11B. REQUEST LOCATION CHANGE (CHỦ QUÁN GỬI ADMIN DUYỆT ĐỔI ĐỊA CHỈ)
    // ==========================================
    @Transactional(readOnly = true)
    public LocationChangeRequestResponse getLatestLocationChangeRequest(String currentUserId) {
        Restaurant restaurant = findPlaceForOwner(currentUserId);
        return placeClaimRepository
                .findFirstByRestaurantPlaceIdAndProofImageOrderByCreatedAtDesc(
                        restaurant.getPlaceId(), LOCATION_CHANGE_MARKER
                )
                .map(c -> toLocationChangeResponse(c, restaurant))
                .orElse(null);
    }

    @Transactional
    public LocationChangeRequestResponse submitLocationChangeRequest(
            LocationChangeRequest request, String currentUserId
    ) {
        Restaurant restaurant = findPlaceForOwner(currentUserId);

        Optional<PlaceClaim> existingPending = placeClaimRepository
                .findFirstByRestaurantPlaceIdAndProofImageAndStatusOrderByCreatedAtDesc(
                        restaurant.getPlaceId(), LOCATION_CHANGE_MARKER, "PENDING"
                );
        if (existingPending.isPresent()) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Quán đang có yêu cầu đổi địa chỉ chờ Quản trị viên duyệt. Vui lòng đợi hoặc hủy yêu cầu cũ."
            );
        }

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("latitude", request.getLatitude());
        payload.put("longitude", request.getLongitude());
        payload.put("oldAddress", restaurant.getAddress());
        payload.put("reason", request.getReason() != null ? request.getReason().trim() : "");

        String encodedNote;
        try {
            encodedNote = LOCATION_CHANGE_NOTE_PREFIX + objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            encodedNote = LOCATION_CHANGE_NOTE_PREFIX + "{}";
        }

        PlaceClaim locationClaim = PlaceClaim.builder()
                .owner(user)
                .restaurant(restaurant)
                .placeName(restaurant.getName())
                .address(request.getAddress().trim())
                .phone(restaurant.getPhone() != null ? restaurant.getPhone() : "N/A")
                .proofImage(LOCATION_CHANGE_MARKER)
                .proofImages(toJson(request.getProofImages()))
                .note(encodedNote)
                .status("PENDING")
                .build();

        PlaceClaim saved = placeClaimRepository.save(locationClaim);
        log.info("Owner {} submitted location change request #{} for place {} -> {}",
                currentUserId, saved.getClaimId(), restaurant.getPlaceId(), saved.getAddress());
        return toLocationChangeResponse(saved, restaurant);
    }

    @Transactional
    public void cancelLocationChangeRequest(String currentUserId) {
        Restaurant restaurant = findPlaceForOwner(currentUserId);
        Optional<PlaceClaim> pendingOpt = placeClaimRepository
                .findFirstByRestaurantPlaceIdAndProofImageAndStatusOrderByCreatedAtDesc(
                        restaurant.getPlaceId(), LOCATION_CHANGE_MARKER, "PENDING"
                );
        if (pendingOpt.isPresent()) {
            placeClaimRepository.delete(pendingOpt.get());
            log.info("Owner {} cancelled location change request for {}", currentUserId, restaurant.getPlaceId());
        }
    }

    private LocationChangeRequestResponse toLocationChangeResponse(PlaceClaim c, Restaurant restaurant) {
        BigDecimal lat = null;
        BigDecimal lng = null;
        String oldAddress = restaurant != null ? restaurant.getAddress() : null;
        String reason = "";

        if (c.getNote() != null && c.getNote().startsWith(LOCATION_CHANGE_NOTE_PREFIX)) {
            String json = c.getNote().substring(LOCATION_CHANGE_NOTE_PREFIX.length());
            try {
                Map<String, Object> map = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
                if (map.get("latitude") != null) lat = new BigDecimal(map.get("latitude").toString());
                if (map.get("longitude") != null) lng = new BigDecimal(map.get("longitude").toString());
                if (map.get("oldAddress") != null) oldAddress = String.valueOf(map.get("oldAddress"));
                if (map.get("reason") != null) reason = String.valueOf(map.get("reason"));
            } catch (Exception ignored) {}
        }

        return LocationChangeRequestResponse.builder()
                .claimId(c.getClaimId())
                .placeId(c.getRestaurant() != null ? c.getRestaurant().getPlaceId() : null)
                .placeName(c.getPlaceName())
                .oldAddress(oldAddress)
                .newAddress(c.getAddress())
                .latitude(lat)
                .longitude(lng)
                .reason(reason)
                .proofImages(resolveProofImages(c))
                .status(c.getStatus())
                .rejectReason(c.getRejectReason())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    // ==========================================
    // 12. CANCEL DELETE PLACE REQUEST (UC-47)
    // ==========================================
    @Transactional
    public void cancelDeletePlaceRequest(String currentUserId) {
        Restaurant restaurant = findPlaceForOwner(currentUserId);

        Optional<PlaceClaim> latestClaimOpt = placeClaimRepository.findFirstByRestaurantPlaceIdOrderByCreatedAtDesc(restaurant.getPlaceId());
        if (latestClaimOpt.isPresent() && "DELETE_PENDING".equalsIgnoreCase(latestClaimOpt.get().getStatus())) {
            placeClaimRepository.delete(latestClaimOpt.get());
            log.info("Owner {} cancelled delete place request for {}", currentUserId, restaurant.getPlaceId());
        }
    }

    // ==========================================
    // 13. DASHBOARD OVERVIEW (UC-45)
    // ==========================================
    @Transactional(readOnly = true)
    public OwnerDashboardOverviewResponse getDashboardOverview(String currentUserId) {
        Restaurant restaurant = findPlaceForOwner(currentUserId);
        String placeId = restaurant.getPlaceId();

        // 1. Rating distribution
        Map<Integer, Long> distribution = new LinkedHashMap<>();
        for (int i = 5; i >= 1; i--) distribution.put(i, 0L);

        List<Object[]> rows = reviewRepository.countRatingDistribution(placeId);
        for (Object[] row : rows) {
            if (row != null && row.length >= 2 && row[0] != null && row[1] != null) {
                BigDecimal stars = (BigDecimal) row[0];
                Long count = (Long) row[1];
                int starInt = stars.intValue();
                if (distribution.containsKey(starInt)) {
                    distribution.put(starInt, distribution.get(starInt) + count);
                }
            }
        }

        // 2. Menu counts
        long totalMenu = menuItemRepository.countByRestaurantPlaceIdAndActiveTrue(placeId);
        long availableMenu = menuItemRepository.countByRestaurantPlaceIdAndActiveTrueAndAvailableTrue(placeId);
        long outOfStock = menuItemRepository.countByRestaurantPlaceIdAndActiveTrueAndAvailableFalse(placeId);

        // 3. Vouchers & Favorites
        long activeVouchers = promotionRepository.countValidPromotions(placeId, Instant.now());
        long totalFavorites = favoriteRepository.countByTargetIdAndTargetType(placeId, "PLACE")
                + interactionRepository.countByRefIdAndRefTypeAndInteractionType(placeId, "PLACE", "SAVE");

        // 4. Claim status (chỉ đánh dấu DELETE_PENDING nếu thực sự có yêu cầu xóa quán đang chờ)
        String claimStatus = "APPROVED";
        Optional<PlaceClaim> deleteClaimOpt = placeClaimRepository
                .findFirstByRestaurantPlaceIdAndProofImageOrderByCreatedAtDesc(placeId, "PLACE_DELETE_REQUEST");
        if (deleteClaimOpt.isPresent() && "DELETE_PENDING".equalsIgnoreCase(deleteClaimOpt.get().getStatus())) {
            claimStatus = "DELETE_PENDING";
        }

        List<String> photos = parseJsonArray(restaurant.getPhotos());
        String cover = (restaurant.getCoverUrl() != null && !restaurant.getCoverUrl().isBlank())
                ? restaurant.getCoverUrl().trim()
                : (photos != null && !photos.isEmpty())
                ? photos.get(0)
                : null;
        String avatar = (restaurant.getAvatarUrl() != null && !restaurant.getAvatarUrl().isBlank())
                ? restaurant.getAvatarUrl().trim()
                : null;

        return OwnerDashboardOverviewResponse.builder()
                .placeId(placeId)
                .placeName(restaurant.getName())
                .address(restaurant.getAddress())
                .avatarUrl(avatar)
                .coverPhotoUrl(cover)
                .isOpenNow(isCurrentlyOpen(restaurant.getOpeningHours()))
                .ratingAverage(restaurant.getRating())
                .totalReviews(restaurant.getTotalReviews())
                .ratingDistribution(distribution)
                .totalMenuItems((int) totalMenu)
                .availableMenuItems((int) availableMenu)
                .outOfStockMenuItems((int) outOfStock)
                .activeVouchersCount((int) activeVouchers)
                .totalFavoritesCount((int) totalFavorites)
                .claimStatus(claimStatus)
                .build();
    }

    // ==========================================
    // 14. GET OWNER REVIEWS (UC-45, UC-46)
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<OwnerReviewResponse> getOwnerReviews(String currentUserId, Boolean replied, Pageable pageable) {
        Restaurant restaurant = findPlaceForOwner(currentUserId);
        String placeId = restaurant.getPlaceId();

        Page<Review> page;
        if (replied == null) {
            page = reviewRepository.findByRestaurantPlaceIdAndActiveTrue(placeId, pageable);
        } else if (replied) {
            page = reviewRepository.findByRestaurantPlaceIdAndActiveTrueAndOwnerReplyIsNotNull(placeId, pageable);
        } else {
            page = reviewRepository.findByRestaurantPlaceIdAndActiveTrueAndOwnerReplyIsNull(placeId, pageable);
        }

        List<OwnerReviewResponse> content = page.getContent().stream()
                .map(this::toOwnerReviewResponse)
                .collect(Collectors.toList());

        return PageResponse.<OwnerReviewResponse>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isLast(page.isLast())
                .build();
    }

    // ==========================================
    // 15. REPLY TO REVIEW (UC-46)
    // ==========================================
    @Transactional
    public OwnerReviewResponse replyToReview(String reviewId, OwnerReplyRequest request, String currentUserId) {
        Review review = reviewRepository.findByReviewIdAndActiveTrue(reviewId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_NOT_FOUND));

        Restaurant place = review.getRestaurant();
        boolean ownsByRestaurant = place.getOwner() != null && currentUserId.equals(place.getOwner().getUserId());
        boolean ownsByProfile = !ownsByRestaurant && ownerProfileRepository.findById(currentUserId)
                .map(OwnerProfile::getPlaceId)
                .map(pid -> pid.equals(place.getPlaceId()))
                .orElse(false);
        if (!ownsByRestaurant && !ownsByProfile) {
            throw new BusinessException(ErrorCode.NOT_PLACE_OWNER);
        }

        review.setOwnerReply(request.getReply().trim());
        review.setReplyTimestamp(Instant.now());
        Review saved = reviewRepository.save(review);
        log.info("Owner {} replied to review {}", currentUserId, reviewId);
        return toOwnerReviewResponse(saved);
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================
    private Restaurant findPlaceForOwner(String currentUserId) {
        List<Restaurant> places = restaurantRepository.findByOwnerUserId(currentUserId);
        if (places.isEmpty()) {
            // Thử kiểm tra owner_profiles
            Optional<OwnerProfile> profileOpt = ownerProfileRepository.findById(currentUserId);
            if (profileOpt.isPresent() && profileOpt.get().getPlaceId() != null) {
                return restaurantRepository.findById(profileOpt.get().getPlaceId())
                        .orElseThrow(() -> new BusinessException(ErrorCode.NO_PLACE_LINKED));
            }
            throw new BusinessException(ErrorCode.NO_PLACE_LINKED);
        }
        return places.get(0);
    }

    private PlaceClaimResponse toPlaceClaimResponse(PlaceClaim c) {
        return PlaceClaimResponse.builder()
                .claimId(c.getClaimId())
                .ownerId(c.getOwner() != null ? c.getOwner().getUserId() : null)
                .ownerName(c.getOwner() != null ? c.getOwner().getFullName() : null)
                .placeId(c.getRestaurant() != null ? c.getRestaurant().getPlaceId() : null)
                .placeName(c.getPlaceName() != null ? c.getPlaceName() : (c.getRestaurant() != null ? c.getRestaurant().getName() : null))
                .address(c.getAddress() != null ? c.getAddress() : (c.getRestaurant() != null ? c.getRestaurant().getAddress() : null))
                .phone(c.getPhone())
                .proofImage(c.getProofImage())
                .proofImages(resolveProofImages(c))
                .note(c.getNote())
                .status(c.getStatus())
                .reviewedBy(c.getReviewedBy())
                .rejectReason(c.getRejectReason())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    private RestaurantResponse toRestaurantResponse(Restaurant r) {
        BigDecimal resolvedPriceMin = r.getMinPrice();
        BigDecimal resolvedPriceMax = r.getMaxPrice();
        try {
            List<Object[]> priceRangeRows = menuItemRepository.findPriceRangeByPlaceId(r.getPlaceId());
            if (priceRangeRows != null && !priceRangeRows.isEmpty()
                    && priceRangeRows.get(0) != null && priceRangeRows.get(0)[0] != null) {
                Object minObj = priceRangeRows.get(0)[0];
                Object maxObj = priceRangeRows.get(0)[1];
                resolvedPriceMin = minObj instanceof BigDecimal ? (BigDecimal) minObj : new BigDecimal(minObj.toString());
                resolvedPriceMax = maxObj == null
                        ? resolvedPriceMin
                        : (maxObj instanceof BigDecimal ? (BigDecimal) maxObj : new BigDecimal(maxObj.toString()));
            }
        } catch (Exception ignored) {}

        return RestaurantResponse.builder()
                .placeId(r.getPlaceId())
                .name(r.getName())
                .address(r.getAddress())
                .latitude(r.getLatitude())
                .longitude(r.getLongitude())
                .phoneNumber(r.getPhone())
                .website(r.getWebsite())
                .priceMin(resolvedPriceMin)
                .priceMax(resolvedPriceMax)
                .avgPricePerPerson(r.getAvgPricePerPerson())
                .openingHours(r.getOpeningHours())
                .type(r.getType())
                .spotType(r.getSpotType())
                .landmarkHint(r.getLandmarkHint())
                .timeSlots(r.getTimeSlots())
                .liveStatus(r.getEffectiveLiveStatus())
                .cuisine(r.getCuisine())
                .categories(r.getCuisine())
                .description(r.getDescription())
                .avatarUrl(r.getAvatarUrl())
                .coverUrl(r.getCoverUrl())
                .photos(r.getPhotos())
                .amenities(r.getAmenities())
                .studentDiscountNote(r.getStudentDiscountNote())
                .groupFriendly(r.isGroupFriendly())
                .studyFriendly(r.isStudyFriendly())
                .bestForTags(r.getBestForTags())
                .ratingAverage(r.getRating())
                .reviewCount(r.getTotalReviews())
                .checkInCount(r.getCheckInCount() != null ? r.getCheckInCount() : 0)
                .verified(r.isVerified())
                .build();
    }

    private OwnerReviewResponse toOwnerReviewResponse(Review r) {
        return OwnerReviewResponse.builder()
                .reviewId(r.getReviewId())
                .userId(r.getUser() != null ? r.getUser().getUserId() : null)
                .userName(r.getUser() != null ? r.getUser().getFullName() : "Sinh viên PandaFood")
                .userAvatar(r.getUser() != null ? r.getUser().getAvatarUrl() : null)
                .rating(r.getRating())
                .content(r.getContent())
                .mediaUrls(parseJsonArray(r.getMediaUrls()))
                .createdAt(r.getCreatedAt())
                .ownerReply(r.getOwnerReply())
                .ownerReplyAt(r.getReplyTimestamp())
                .isReplied(r.getOwnerReply() != null && !r.getOwnerReply().isBlank())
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

    private String toJson(List<String> list) {
        if (list == null || list.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return null;
        }
    }

    private List<String> resolveProofImages(PlaceClaim c) {
        List<String> images = parseJsonArray(c.getProofImages());
        if (!images.isEmpty()) return images;
        if (c.getProofImage() != null && !c.getProofImage().isBlank()
                && !"PLACE_DELETE_REQUEST".equals(c.getProofImage())
                && !LOCATION_CHANGE_MARKER.equals(c.getProofImage())) {
            return List.of(c.getProofImage());
        }
        return Collections.emptyList();
    }

    private boolean isCurrentlyOpen(String openingHours) {
        if (openingHours == null || openingHours.isBlank()) return true;
        try {
            String[] parts = openingHours.split("-");
            if (parts.length == 2) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
                LocalTime openTime = LocalTime.parse(parts[0].trim(), formatter);
                LocalTime closeTime = LocalTime.parse(parts[1].trim(), formatter);
                LocalTime now = LocalTime.now();
                return !now.isBefore(openTime) && !now.isAfter(closeTime);
            }
        } catch (Exception ignored) {}
        return true;
    }
}
