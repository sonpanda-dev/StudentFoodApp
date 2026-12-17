package com.pandafood.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.suggestion.PlaceSuggestionRequest;
import com.pandafood.dto.suggestion.PlaceSuggestionResponse;
import com.pandafood.entity.PlaceContribution;
import com.pandafood.entity.Restaurant;
import com.pandafood.entity.User;
import com.pandafood.repository.PlaceContributionRepository;
import com.pandafood.repository.RestaurantRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceSuggestionService {

    private final RestaurantRepository restaurantRepository;
    private final PlaceContributionRepository placeContributionRepository;
    private final UserRepository userRepository;
    private final StudentProfileService studentProfileService;
    private final ObjectMapper objectMapper;

    @Transactional
    public PlaceSuggestionResponse createSuggestion(PlaceSuggestionRequest request, String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String placeId = UUID.randomUUID().toString();
        Restaurant restaurant = Restaurant.builder()
                .placeId(placeId)
                .name(request.getPlaceName().trim())
                .address(request.getAddress().trim())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .phone(request.getPhone())
                .website(request.getWebsite())
                .openingHours(request.getOpeningHours())
                .type(request.getPlaceType())
                .cuisine(request.getCuisine())
                .description(request.getDescription())
                .amenities(toJson(request.getFeatures()))
                .photos(toJson(request.getImages()))
                .suggestedBy(user)
                .verificationStatus("PENDING")
                .active(false)
                .source("SUGGESTION")
                .build();

        Restaurant saved = restaurantRepository.save(restaurant);

        // Lưu ảnh đề xuất vào bảng place_contributions gắn với place_id
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            for (String imgUrl : request.getImages()) {
                if (imgUrl != null && !imgUrl.isBlank()) {
                    PlaceContribution contribution = PlaceContribution.builder()
                            .contributionId(UUID.randomUUID().toString())
                            .restaurant(saved)
                            .user(user)
                            .imageUrl(imgUrl)
                            .caption("Ảnh đề xuất quán: " + request.getPlaceName())
                            .status("PENDING")
                            .build();
                    placeContributionRepository.save(contribution);
                }
            }
        }

        log.info("Created place suggestion as Restaurant {} (PENDING) by user {}", placeId, userId);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<PlaceSuggestionResponse> getMySuggestions(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Restaurant> paged = restaurantRepository.findBySuggestedBy_UserIdOrderByCreatedAtDesc(userId, pageable);
        List<PlaceSuggestionResponse> content = paged.getContent().stream()
                .map(this::mapToResponse)
                .toList();

        return PageResponse.<PlaceSuggestionResponse>builder()
                .content(content)
                .page(paged.getNumber())
                .size(paged.getSize())
                .totalElements(paged.getTotalElements())
                .totalPages(paged.getTotalPages())
                .last(paged.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<PlaceSuggestionResponse> getAllSuggestions(String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Restaurant> paged = (status != null && !status.isBlank())
                ? restaurantRepository.findBySourceAndVerificationStatusOrderByCreatedAtDesc("SUGGESTION", status.toUpperCase(), pageable)
                : restaurantRepository.findBySourceOrderByCreatedAtDesc("SUGGESTION", pageable);

        List<PlaceSuggestionResponse> content = paged.getContent().stream()
                .map(this::mapToResponse)
                .toList();

        return PageResponse.<PlaceSuggestionResponse>builder()
                .content(content)
                .page(paged.getNumber())
                .size(paged.getSize())
                .totalElements(paged.getTotalElements())
                .totalPages(paged.getTotalPages())
                .last(paged.isLast())
                .build();
    }

    @Transactional
    public PlaceSuggestionResponse reviewSuggestion(String placeId, String status, String note, String reviewerId) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.PLACE_NOT_FOUND));

        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String upperStatus = status.toUpperCase();
        restaurant.setVerificationStatus(upperStatus);
        restaurant.setActive("APPROVED".equalsIgnoreCase(upperStatus));
        restaurant.setReviewedBy(reviewer);
        restaurant.setReviewNote(note);

        // Duyệt ảnh đóng góp gắn kèm quán nếu được APPROVED
        if ("APPROVED".equalsIgnoreCase(upperStatus)) {
            List<PlaceContribution> contributions = placeContributionRepository.findByRestaurantPlaceId(placeId);
            for (PlaceContribution pc : contributions) {
                pc.setStatus("APPROVED");
                pc.setReviewedBy(reviewer);
            }
            placeContributionRepository.saveAll(contributions);

            // Thưởng điểm cho sinh viên đã đề xuất (quán vỉa hè/xe đẩy +25đ, quán thường +20đ)
            if (restaurant.getSuggestedBy() != null) {
                boolean isStreetSpot = "STREET_STALL".equalsIgnoreCase(restaurant.getSpotType())
                        || "MOBILE_CART".equalsIgnoreCase(restaurant.getSpotType());
                int rewardPts = isStreetSpot ? 25 : 20;
                String actionType = isStreetSpot ? "STREET_SPOT_APPROVED" : "PLACE_SUGGESTION_APPROVED";
                String desc = (isStreetSpot ? "Quán vỉa hè được duyệt: " : "Đề xuất quán được duyệt: ") + restaurant.getName();
                studentProfileService.awardPoints(
                        restaurant.getSuggestedBy().getUserId(),
                        rewardPts,
                        actionType,
                        desc,
                        restaurant.getPlaceId()
                );
            }
            if ("STREET_STALL".equalsIgnoreCase(restaurant.getSpotType())
                    || "MOBILE_CART".equalsIgnoreCase(restaurant.getSpotType())) {
                restaurant.setLiveStatus("SELLING_NOW");
                restaurant.setLiveStatusUpdatedAt(java.time.Instant.now());
            }
        }

        Restaurant updated = restaurantRepository.save(restaurant);
        log.info("Place {} reviewed as {} by admin {}", placeId, upperStatus, reviewerId);
        return mapToResponse(updated);
    }

    private PlaceSuggestionResponse mapToResponse(Restaurant r) {
        return PlaceSuggestionResponse.builder()
                .placeId(r.getPlaceId())
                .suggestedBy(r.getSuggestedBy() != null ? r.getSuggestedBy().getUserId() : null)
                .suggesterName(r.getSuggestedBy() != null ? r.getSuggestedBy().getFullName() : null)
                .placeName(r.getName())
                .placeType(r.getType())
                .address(r.getAddress())
                .latitude(r.getLatitude())
                .longitude(r.getLongitude())
                .phone(r.getPhone())
                .website(r.getWebsite())
                .openingHours(r.getOpeningHours())
                .priceRange(r.getMinPrice() + " - " + r.getMaxPrice())
                .cuisine(r.getCuisine())
                .description(r.getDescription())
                .images(fromJson(r.getPhotos()))
                .features(fromJson(r.getAmenities()))
                .status(r.getVerificationStatus())
                .reviewedBy(r.getReviewedBy() != null ? r.getReviewedBy().getUserId() : null)
                .reviewNote(r.getReviewNote())
                .approvedPlaceId(r.getPlaceId())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    private String toJson(List<String> list) {
        if (list == null || list.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return null;
        }
    }

    private List<String> fromJson(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
