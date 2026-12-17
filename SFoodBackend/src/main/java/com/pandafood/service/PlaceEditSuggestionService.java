package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.entity.PlaceEditSuggestion;
import com.pandafood.entity.Restaurant;
import com.pandafood.entity.User;
import com.pandafood.repository.PlaceEditSuggestionRepository;
import com.pandafood.repository.RestaurantRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PlaceEditSuggestionService {

    private final PlaceEditSuggestionRepository repository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final StudentProfileService studentProfileService;

    @Transactional
    public Map<String, Object> createEditSuggestion(String placeId, String userId, Map<String, Object> req) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.PLACE_NOT_FOUND));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        PlaceEditSuggestion entity = PlaceEditSuggestion.builder()
                .restaurant(restaurant)
                .suggestedBy(user)
                .newPlaceName(strOrNull(req.get("newPlaceName")))
                .newAddress(strOrNull(req.get("newAddress")))
                .newLatitude(bdOrNull(req.get("newLatitude")))
                .newLongitude(bdOrNull(req.get("newLongitude")))
                .newPhone(strOrNull(req.get("newPhone")))
                .newWebsite(strOrNull(req.get("newWebsite")))
                .newOpeningHours(strOrNull(req.get("newOpeningHours")))
                .newPriceRange(strOrNull(req.get("newPriceRange")))
                .newCuisine(strOrNull(req.get("newCuisine")))
                .newDescription(strOrNull(req.get("newDescription")))
                .newPlaceType(strOrNull(req.get("newPlaceType")))
                .newImagesJson(strOrNull(req.get("newImagesJson")))
                .newOsmTagsJson(strOrNull(req.get("newOsmTagsJson")))
                .editReason(strOrNull(req.get("editReason")))
                .status("PENDING")
                .build();

        return toMap(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getMyEditSuggestions(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(50, Math.max(1, size)));
        return toPageResponse(repository.findBySuggestedByUserIdOrderByCreatedAtDesc(userId, pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getAdminEditSuggestions(String status, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(50, Math.max(1, size)));
        Page<PlaceEditSuggestion> p = (status != null && !status.isBlank())
                ? repository.findByStatusOrderByCreatedAtDesc(status.trim().toUpperCase(), pageable)
                : repository.findAllByOrderByCreatedAtDesc(pageable);
        return toPageResponse(p);
    }

    @Transactional
    public Map<String, Object> reviewEditSuggestion(Long editSuggestionId, String status, String reviewNote, String adminId) {
        PlaceEditSuggestion suggestion = repository.findById(editSuggestionId)
                .orElseThrow(() -> new AppException(ErrorCode.SUGGESTION_NOT_FOUND));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String upperStatus = status != null ? status.trim().toUpperCase() : "APPROVED";
        if (!Set.of("APPROVED", "REJECTED", "REQUEST_MORE_INFO").contains(upperStatus)) {
            throw new AppException(ErrorCode.INVALID_STATUS);
        }

        suggestion.setStatus(upperStatus);
        suggestion.setReviewedBy(admin);
        suggestion.setReviewNote(reviewNote);

        if ("APPROVED".equals(upperStatus)) {
            Restaurant place = suggestion.getRestaurant();
            if (suggestion.getNewPlaceName() != null) place.setName(suggestion.getNewPlaceName());
            if (suggestion.getNewAddress() != null) place.setAddress(suggestion.getNewAddress());
            if (suggestion.getNewLatitude() != null) place.setLatitude(suggestion.getNewLatitude());
            if (suggestion.getNewLongitude() != null) place.setLongitude(suggestion.getNewLongitude());
            if (suggestion.getNewPhone() != null) place.setPhone(suggestion.getNewPhone());
            if (suggestion.getNewWebsite() != null) place.setWebsite(suggestion.getNewWebsite());
            if (suggestion.getNewOpeningHours() != null) place.setOpeningHours(suggestion.getNewOpeningHours());
            if (suggestion.getNewCuisine() != null) place.setCuisine(suggestion.getNewCuisine());
            if (suggestion.getNewDescription() != null) place.setDescription(suggestion.getNewDescription());
            if (suggestion.getNewPlaceType() != null) place.setType(suggestion.getNewPlaceType());
            if (suggestion.getNewImagesJson() != null) place.setPhotos(suggestion.getNewImagesJson());
            restaurantRepository.save(place);
            suggestion.setAppliedAt(Instant.now());

            if (suggestion.getSuggestedBy() != null) {
                studentProfileService.awardPoints(
                        suggestion.getSuggestedBy().getUserId(),
                        5,
                        "PLACE_EDIT_APPROVED",
                        "Đề xuất chỉnh sửa quán " + place.getName() + " được duyệt",
                        place.getPlaceId()
                );
            }
        }

        return toMap(repository.save(suggestion));
    }

    private PageResponse<Map<String, Object>> toPageResponse(Page<PlaceEditSuggestion> p) {
        return PageResponse.<Map<String, Object>>builder()
                .content(p.getContent().stream().map(this::toMap).toList())
                .pageNumber(p.getNumber())
                .pageSize(p.getSize())
                .totalElements(p.getTotalElements())
                .totalPages(p.getTotalPages())
                .isLast(p.isLast())
                .build();
    }

    private Map<String, Object> toMap(PlaceEditSuggestion e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("editSuggestionId", e.getEditSuggestionId());
        m.put("placeId", e.getRestaurant() != null ? e.getRestaurant().getPlaceId() : null);
        m.put("placeName", e.getRestaurant() != null ? e.getRestaurant().getName() : null);
        m.put("suggestedBy", e.getSuggestedBy() != null ? e.getSuggestedBy().getUserId() : null);
        m.put("suggesterName", e.getSuggestedBy() != null ? e.getSuggestedBy().getFullName() : null);
        m.put("newPlaceName", e.getNewPlaceName());
        m.put("newAddress", e.getNewAddress());
        m.put("newLatitude", e.getNewLatitude());
        m.put("newLongitude", e.getNewLongitude());
        m.put("newPhone", e.getNewPhone());
        m.put("newWebsite", e.getNewWebsite());
        m.put("newOpeningHours", e.getNewOpeningHours());
        m.put("newPriceRange", e.getNewPriceRange());
        m.put("newCuisine", e.getNewCuisine());
        m.put("newDescription", e.getNewDescription());
        m.put("newPlaceType", e.getNewPlaceType());
        m.put("newImagesJson", e.getNewImagesJson());
        m.put("newOsmTagsJson", e.getNewOsmTagsJson());
        m.put("editReason", e.getEditReason());
        m.put("status", e.getStatus());
        m.put("reviewedBy", e.getReviewedBy() != null ? e.getReviewedBy().getUserId() : null);
        m.put("reviewNote", e.getReviewNote());
        m.put("appliedAt", e.getAppliedAt());
        m.put("createdAt", e.getCreatedAt());
        m.put("updatedAt", e.getUpdatedAt());
        return m;
    }

    private String strOrNull(Object o) {
        if (o == null) return null;
        String s = String.valueOf(o).trim();
        return s.isEmpty() ? null : s;
    }

    private BigDecimal bdOrNull(Object o) {
        if (o == null) return null;
        try {
            return new BigDecimal(String.valueOf(o));
        } catch (Exception e) {
            return null;
        }
    }
}
