package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.contribution.ContributionCreateRequest;
import com.pandafood.dto.contribution.ContributionResponse;
import com.pandafood.dto.contribution.ContributionStatusRequest;
import com.pandafood.entity.PlaceContribution;
import com.pandafood.entity.Restaurant;
import com.pandafood.entity.User;
import com.pandafood.repository.PlaceContributionRepository;
import com.pandafood.repository.RestaurantRepository;
import com.pandafood.repository.StudentProfileRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceContributionService {

    private final PlaceContributionRepository placeContributionRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final StudentProfileService studentProfileService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    /**
     * API 11: Lấy danh sách ảnh đóng góp cộng đồng đã duyệt của quán ăn
     */
    @Transactional(readOnly = true)
    public List<ContributionResponse> getApprovedContributions(String placeId) {
        if (!restaurantRepository.existsById(placeId)) {
            throw new AppException(ErrorCode.RESTAURANT_NOT_FOUND);
        }

        List<PlaceContribution> contributions = placeContributionRepository
                .findByRestaurantPlaceIdAndStatusOrderByCreatedAtDesc(placeId, "APPROVED");

        return contributions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * API 12: Sinh viên gửi ảnh đóng góp cho quán ăn (UC-24)
     */
    @Transactional
    public ContributionResponse createContribution(String userId, String placeId, ContributionCreateRequest request) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.RESTAURANT_NOT_FOUND));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        PlaceContribution contribution = PlaceContribution.builder()
                .contributionId(UUID.randomUUID().toString())
                .restaurant(restaurant)
                .user(user)
                .imageUrl(request.getImageUrl().trim())
                .caption(request.getCaption())
                .cover(Boolean.TRUE.equals(request.getIsCover()))
                .status("PENDING")
                .build();

        PlaceContribution saved = placeContributionRepository.save(contribution);

        return mapToResponse(saved);
    }

    /**
     * API 13: Quản trị viên lấy danh sách ảnh đóng góp chờ duyệt
     */
    @Transactional(readOnly = true)
    public PageResponse<ContributionResponse> getPendingContributions(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(50, Math.max(1, size)));
        Page<PlaceContribution> pageResult = placeContributionRepository
                .findByStatusOrderByCreatedAtAsc("PENDING", pageable);

        List<ContributionResponse> content = pageResult.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.<ContributionResponse>builder()
                .content(content)
                .pageNo(pageResult.getNumber())
                .pageSize(pageResult.getSize())
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .last(pageResult.isLast())
                .build();
    }

    /**
     * API 14: Quản trị viên duyệt hoặc từ chối ảnh đóng góp (UC-46)
     */
    @Transactional
    public ContributionResponse updateContributionStatus(
            String adminId, String contributionId, ContributionStatusRequest request
    ) {
        PlaceContribution contribution = placeContributionRepository.findById(contributionId)
                .orElseThrow(() -> new AppException(ErrorCode.CONTRIBUTION_NOT_FOUND));

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String newStatus = request.getStatus().trim().toUpperCase();
        if (!"APPROVED".equals(newStatus) && !"REJECTED".equals(newStatus)) {
            throw new AppException(ErrorCode.INVALID_STATUS);
        }

        contribution.setStatus(newStatus);
        contribution.setReviewedBy(admin);
        PlaceContribution saved = placeContributionRepository.save(contribution);

        int rewardPointsAdded = 0;
        if ("APPROVED".equals(newStatus)) {
            rewardPointsAdded = 5;
            if (contribution.getUser() != null) {
                studentProfileService.awardPoints(
                        contribution.getUser().getUserId(),
                        5,
                        "PHOTO_CONTRIBUTION_APPROVED",
                        "Đóng góp ảnh quán: " + (contribution.getRestaurant() != null ? contribution.getRestaurant().getName() : ""),
                        contribution.getContributionId()
                );
            }

            // Xóa cache ảnh quán
            try {
                redisTemplate.delete("contributions:place:" + contribution.getRestaurant().getPlaceId());
            } catch (Exception e) {
                log.warn("Không thể xóa cache ảnh quán: {}", e.getMessage());
            }

            // Tự động bổ sung ảnh duyệt vào danh sách Banner đại diện của quán (tối đa 6 ảnh)
            try {
                Restaurant restaurant = contribution.getRestaurant();
                if (restaurant != null) {
                    List<String> bannerList = new java.util.ArrayList<>();
                    if (restaurant.getPhotos() != null && !restaurant.getPhotos().isBlank()) {
                        try {
                            bannerList = new java.util.ArrayList<>(objectMapper.readValue(restaurant.getPhotos(), new com.fasterxml.jackson.core.type.TypeReference<List<String>>() {}));
                        } catch (Exception ignored) {}
                    }
                    String newUrl = contribution.getImageUrl();
                    boolean modified = false;
                    if (newUrl != null && !newUrl.isBlank()) {
                        if (!bannerList.contains(newUrl) && bannerList.size() < 6) {
                            bannerList.add(newUrl);
                            restaurant.setPhotos(objectMapper.writeValueAsString(bannerList));
                            modified = true;
                        }
                        if (contribution.isCover() || restaurant.getCoverUrl() == null || restaurant.getCoverUrl().isBlank()) {
                            restaurant.setCoverUrl(newUrl);
                            modified = true;
                        }
                        if (restaurant.getAvatarUrl() == null || restaurant.getAvatarUrl().isBlank()) {
                            restaurant.setAvatarUrl(newUrl);
                            modified = true;
                        }
                    }
                    if (modified) {
                        restaurantRepository.save(restaurant);
                    }
                }
            } catch (Exception e) {
                log.warn("Lỗi khi thêm ảnh duyệt vào danh sách banner của quán: {}", e.getMessage());
            }
        }

        ContributionResponse response = mapToResponse(saved);
        response.setRewardPointsAdded(rewardPointsAdded);
        return response;
    }

    private ContributionResponse mapToResponse(PlaceContribution c) {
        return ContributionResponse.builder()
                .contributionId(c.getContributionId())
                .placeId(c.getRestaurant() != null ? c.getRestaurant().getPlaceId() : null)
                .imageUrl(c.getImageUrl())
                .caption(c.getCaption())
                .isCover(c.isCover())
                .status(c.getStatus())
                .contributorId(c.getUser() != null ? c.getUser().getUserId() : null)
                .contributorName(c.getUser() != null ? c.getUser().getFullName() : null)
                .createdAt(c.getCreatedAt())
                .reviewedAt(c.getUpdatedAt())
                .build();
    }
}
