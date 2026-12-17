package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.menu.MenuItemContributionRequest;
import com.pandafood.dto.menu.MenuItemContributionResponse;
import com.pandafood.dto.menu.MenuItemContributionReviewRequest;
import com.pandafood.entity.*;
import com.pandafood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MenuItemContributionService {

    private final MenuItemContributionRepository contributionRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final MenuCategoryRepository menuCategoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final StudentProfileService studentProfileService;

    @Transactional
    public MenuItemContributionResponse createContribution(
            String userId, String placeId, MenuItemContributionRequest request
    ) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.PLACE_NOT_FOUND));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        MenuItemContribution contribution = MenuItemContribution.builder()
                .contributionId(UUID.randomUUID().toString())
                .restaurant(restaurant)
                .user(user)
                .categoryName(request.getCategoryName().trim())
                .dishName(request.getDishName().trim())
                .price(request.getPrice())
                .description(request.getDescription() != null ? request.getDescription().trim() : null)
                .photoUrl(request.getPhotoUrl() != null ? request.getPhotoUrl().trim() : null)
                .status("PENDING")
                .build();

        MenuItemContribution saved = contributionRepository.save(contribution);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MenuItemContributionResponse> getContributionsByPlace(String placeId, String status) {
        if (!restaurantRepository.existsById(placeId)) {
            throw new AppException(ErrorCode.PLACE_NOT_FOUND);
        }

        List<MenuItemContribution> list;
        if (status != null && !status.isBlank()) {
            list = contributionRepository.findByRestaurantPlaceIdAndStatusOrderByCreatedAtDesc(placeId, status.toUpperCase());
        } else {
            list = contributionRepository.findByRestaurantPlaceIdOrderByCreatedAtDesc(placeId);
        }

        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PageResponse<MenuItemContributionResponse> getPendingContributions(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(50, Math.max(1, size)));
        Page<MenuItemContribution> pageResult = contributionRepository.findByStatusOrderByCreatedAtAsc("PENDING", pageable);

        List<MenuItemContributionResponse> content = pageResult.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.<MenuItemContributionResponse>builder()
                .content(content)
                .pageNo(pageResult.getNumber())
                .pageSize(pageResult.getSize())
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .last(pageResult.isLast())
                .build();
    }

    @Transactional
    public MenuItemContributionResponse reviewContribution(
            String reviewerId, String contributionId, MenuItemContributionReviewRequest request
    ) {
        MenuItemContribution contribution = contributionRepository.findById(contributionId)
                .orElseThrow(() -> new AppException(ErrorCode.CONTRIBUTION_NOT_FOUND));

        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        Restaurant restaurant = contribution.getRestaurant();
        boolean isOwner = restaurant != null && restaurant.getOwner() != null && restaurant.getOwner().getUserId().equals(reviewerId);
        boolean isAdmin = reviewer.getRole() != null && "ADMIN".equalsIgnoreCase(reviewer.getRole().name());

        if (!isOwner && !isAdmin) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }

        String newStatus = request.getStatus().trim().toUpperCase();
        if (!"APPROVED".equals(newStatus) && !"REJECTED".equals(newStatus)) {
            throw new AppException(ErrorCode.INVALID_STATUS);
        }

        contribution.setStatus(newStatus);
        contribution.setReviewedBy(reviewer);
        contribution.setRejectionReason(request.getRejectionReason());

        int rewardPointsAdded = 0;
        if ("APPROVED".equals(newStatus)) {
            rewardPointsAdded = 10;

            // 1. Tìm hoặc tạo mới nhóm danh mục thực đơn (MenuCategory)
            String catName = contribution.getCategoryName();
            MenuCategory category = menuCategoryRepository.findByRestaurantPlaceIdAndNameIgnoreCase(restaurant.getPlaceId(), catName)
                    .orElseGet(() -> {
                        MenuCategory newCat = MenuCategory.builder()
                                .menuCategoryId(UUID.randomUUID().toString())
                                .restaurant(restaurant)
                                .name(catName)
                                .sortOrder(0)
                                .build();
                        return menuCategoryRepository.save(newCat);
                    });

            // 2. Tạo món ăn mới vào thực đơn của quán
            MenuItem menuItem = MenuItem.builder()
                    .itemId(UUID.randomUUID().toString())
                    .restaurant(restaurant)
                    .category(category)
                    .name(contribution.getDishName())
                    .price(contribution.getPrice())
                    .description(contribution.getDescription())
                    .imageUrl(contribution.getPhotoUrl())
                    .available(true)
                    .sortOrder(0)
                    .build();
            menuItemRepository.save(menuItem);

            // Đồng bộ lại minPrice / maxPrice của quán theo thực đơn hiện tại
            List<Object[]> priceRows = menuItemRepository.findPriceRangeByPlaceId(restaurant.getPlaceId());
            if (priceRows != null && !priceRows.isEmpty() && priceRows.get(0) != null && priceRows.get(0)[0] != null) {
                Object minObj = priceRows.get(0)[0];
                Object maxObj = priceRows.get(0)[1];
                BigDecimal minP = minObj instanceof BigDecimal ? (BigDecimal) minObj : new BigDecimal(minObj.toString());
                BigDecimal maxP = maxObj == null
                        ? minP
                        : (maxObj instanceof BigDecimal ? (BigDecimal) maxObj : new BigDecimal(maxObj.toString()));
                restaurant.setMinPrice(minP);
                if (maxP.compareTo(minP) >= 0) {
                    restaurant.setMaxPrice(maxP);
                }
                restaurantRepository.save(restaurant);
            }

            // 3. Tặng điểm thưởng cho sinh viên đóng góp & ghi transaction
            if (contribution.getUser() != null) {
                studentProfileService.awardPoints(
                        contribution.getUser().getUserId(),
                        10,
                        "MENU_CONTRIBUTION_APPROVED",
                        "Đóng góp món mới: " + contribution.getDishName(),
                        contribution.getContributionId()
                );
            }
        }

        MenuItemContribution saved = contributionRepository.save(contribution);
        MenuItemContributionResponse response = mapToResponse(saved);
        response.setRewardPointsAdded(rewardPointsAdded);
        return response;
    }

    private MenuItemContributionResponse mapToResponse(MenuItemContribution c) {
        return MenuItemContributionResponse.builder()
                .contributionId(c.getContributionId())
                .placeId(c.getRestaurant() != null ? c.getRestaurant().getPlaceId() : null)
                .placeName(c.getRestaurant() != null ? c.getRestaurant().getName() : null)
                .categoryName(c.getCategoryName())
                .dishName(c.getDishName())
                .price(c.getPrice())
                .description(c.getDescription())
                .photoUrl(c.getPhotoUrl())
                .status(c.getStatus())
                .contributorId(c.getUser() != null ? c.getUser().getUserId() : null)
                .contributorName(c.getUser() != null ? c.getUser().getFullName() : null)
                .reviewedById(c.getReviewedBy() != null ? c.getReviewedBy().getUserId() : null)
                .reviewedByName(c.getReviewedBy() != null ? c.getReviewedBy().getFullName() : null)
                .rejectionReason(c.getRejectionReason())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
