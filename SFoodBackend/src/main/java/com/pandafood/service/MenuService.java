package com.pandafood.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.dto.menu.*;
import com.pandafood.entity.MenuCategory;
import com.pandafood.entity.MenuItem;
import com.pandafood.entity.MenuItemVote;
import com.pandafood.entity.Restaurant;
import com.pandafood.repository.MenuCategoryRepository;
import com.pandafood.repository.MenuItemRepository;
import com.pandafood.repository.MenuItemVoteRepository;
import com.pandafood.repository.RestaurantRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MenuService {

    private final RestaurantRepository restaurantRepository;
    private final MenuCategoryRepository menuCategoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final MenuItemVoteRepository menuItemVoteRepository;
    private final StudentProfileService studentProfileService;
    private final UserRepository userRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String MENU_CACHE_PREFIX = "menu:place:";
    private static final long MENU_CACHE_TTL_MINUTES = 30;

    /**
     * API 1: Lấy thực đơn đầy đủ của quán phân nhóm theo danh mục
     */
    @Transactional(readOnly = true)
    public MenuResponse getRestaurantMenu(String placeId, boolean includeUnavailable) {
        return getRestaurantMenu(placeId, includeUnavailable, null);
    }

    @Transactional(readOnly = true)
    public MenuResponse getRestaurantMenu(String placeId, boolean includeUnavailable, String currentUserId) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.RESTAURANT_NOT_FOUND));

        String cacheKey = MENU_CACHE_PREFIX + placeId;

        // Chỉ đọc từ cache nếu không yêu cầu các món hết hàng (dành cho sinh viên/khách)
        if (!includeUnavailable) {
            try {
                Object cached = redisTemplate.opsForValue().get(cacheKey);
                if (cached != null) {
                    MenuResponse cachedResponse = objectMapper.readValue(cached.toString(), MenuResponse.class);
                    enrichMenuRecommendations(cachedResponse, currentUserId);
                    return cachedResponse;
                }
            } catch (Exception e) {
                log.warn("Lỗi khi đọc cache Redis cho menu quán {}: {}", placeId, e.getMessage());
            }
        }

        // Lấy tất cả danh mục của quán theo sortOrder
        List<MenuCategory> categories = menuCategoryRepository.findByRestaurantPlaceIdOrderBySortOrderAsc(placeId);

        // Lấy tất cả món ăn của quán
        List<MenuItem> items;
        if (includeUnavailable) {
            items = menuItemRepository.findByRestaurantPlaceIdAndActiveTrueOrderBySortOrderAsc(placeId);
        } else {
            items = menuItemRepository.findByRestaurantPlaceIdAndActiveTrueAndAvailableTrueOrderBySortOrderAsc(placeId);
        }

        // Gom nhóm món ăn theo category
        Map<String, List<MenuItem>> itemsByCat = new HashMap<>();
        List<MenuItem> uncategorized = new ArrayList<>();

        for (MenuItem item : items) {
            if (item.getCategory() != null) {
                String catId = item.getCategory().getMenuCategoryId();
                itemsByCat.computeIfAbsent(catId, k -> new ArrayList<>()).add(item);
            } else {
                uncategorized.add(item);
            }
        }

        List<MenuCategoryWithItemsResponse> categoryResponses = new ArrayList<>();
        for (MenuCategory cat : categories) {
            List<MenuItem> catItems = itemsByCat.getOrDefault(cat.getMenuCategoryId(), Collections.emptyList());
            List<MenuItemSummaryResponse> itemSummaries = catItems.stream()
                    .map(this::mapToSummary)
                    .collect(Collectors.toList());

            categoryResponses.add(MenuCategoryWithItemsResponse.builder()
                    .categoryId(cat.getMenuCategoryId())
                    .name(cat.getName())
                    .sortOrder(cat.getSortOrder())
                    .items(itemSummaries)
                    .build());
        }

        List<MenuItemSummaryResponse> uncategorizedSummaries = uncategorized.stream()
                .map(this::mapToSummary)
                .collect(Collectors.toList());

        MenuResponse response = MenuResponse.builder()
                .placeId(restaurant.getPlaceId())
                .placeName(restaurant.getName())
                .totalCategories(categoryResponses.size())
                .totalItems(items.size())
                .categories(categoryResponses)
                .uncategorizedItems(uncategorizedSummaries)
                .build();

        // Lưu vào cache Redis (chỉ cache view public)
        if (!includeUnavailable) {
            try {
                String json = objectMapper.writeValueAsString(response);
                redisTemplate.opsForValue().set(cacheKey, json, MENU_CACHE_TTL_MINUTES, TimeUnit.MINUTES);
            } catch (Exception e) {
                log.warn("Lỗi khi ghi cache Redis cho menu quán {}: {}", placeId, e.getMessage());
            }
        }

        enrichMenuRecommendations(response, currentUserId);
        return response;
    }

    /**
     * API 2: Xem chi tiết món ăn
     */
    @Transactional(readOnly = true)
    public MenuItemDetailResponse getMenuItemDetail(String itemId) {
        MenuItem item = menuItemRepository.findByItemIdAndActiveTrue(itemId)
                .orElseThrow(() -> new AppException(ErrorCode.MENU_ITEM_NOT_FOUND));

        return mapToDetail(item);
    }

    /**
     * API 14: Sinh viên bình chọn / bỏ bình chọn "Món nên thử"
     */
    @Transactional
    public Map<String, Object> toggleRecommendMenuItem(String userId, String itemId) {
        MenuItem item = menuItemRepository.findByItemIdAndActiveTrue(itemId)
                .orElseThrow(() -> new AppException(ErrorCode.MENU_ITEM_NOT_FOUND));

        Optional<MenuItemVote> existing = menuItemVoteRepository.findByItemIdAndUserId(itemId, userId);
        boolean isRecommended;
        int currentCount = item.getRecommendCount() != null ? item.getRecommendCount() : 0;

        if (existing.isPresent()) {
            menuItemVoteRepository.delete(existing.get());
            item.setRecommendCount(Math.max(0, currentCount - 1));
            isRecommended = false;
        } else {
            MenuItemVote vote = MenuItemVote.builder()
                    .itemId(itemId)
                    .userId(userId)
                    .build();
            menuItemVoteRepository.save(vote);
            item.setRecommendCount(currentCount + 1);
            // Tự động gắn nhãn Signature nếu được từ 10 sinh viên khuyên thử
            if (item.getRecommendCount() >= 10) {
                item.setSignature(true);
            }
            isRecommended = true;
            studentProfileService.awardPoints(
                    userId,
                    2,
                    "MENU_RECOMMEND",
                    "Bình chọn món nên thử: " + item.getName(),
                    itemId,
                    false
            );
        }

        menuItemRepository.save(item);
        if (item.getRestaurant() != null) {
            evictMenuCache(item.getRestaurant().getPlaceId());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("itemId", itemId);
        result.put("isRecommended", isRecommended);
        result.put("recommendCount", item.getRecommendCount());
        result.put("isSignature", item.isSignature());
        return result;
    }

    private void enrichMenuRecommendations(MenuResponse response, String currentUserId) {
        if (response == null) return;
        List<MenuItemSummaryResponse> allItems = new ArrayList<>();
        if (response.getCategories() != null) {
            for (MenuCategoryWithItemsResponse cat : response.getCategories()) {
                if (cat.getItems() != null) allItems.addAll(cat.getItems());
            }
        }
        if (response.getUncategorizedItems() != null) {
            allItems.addAll(response.getUncategorizedItems());
        }
        if (allItems.isEmpty()) return;

        Set<String> votedSet = Collections.emptySet();
        if (currentUserId != null && !currentUserId.isBlank()) {
            List<String> ids = allItems.stream()
                    .map(MenuItemSummaryResponse::getItemId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            if (!ids.isEmpty()) {
                votedSet = new HashSet<>(menuItemVoteRepository.findVotedItemIdsByUserIdAndItemIds(currentUserId, ids));
            }
        }
        for (MenuItemSummaryResponse item : allItems) {
            item.setIsRecommended(votedSet.contains(item.getItemId()));
            if (item.getRecommendCount() == null) item.setRecommendCount(0);
            if (item.getIsSignature() == null) item.setIsSignature(false);
        }
    }

    /**
     * API 3: Tạo nhóm danh mục thực đơn mới
     */
    @Transactional
    public MenuCategoryResponse createCategory(String userId, String placeId, MenuCategoryRequest request) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.RESTAURANT_NOT_FOUND));

        checkPlaceOwner(restaurant, userId);

        if (menuCategoryRepository.existsByRestaurantPlaceIdAndNameIgnoreCase(placeId, request.getName().trim())) {
            throw new AppException(ErrorCode.DUPLICATE_CATEGORY_NAME);
        }

        int sortOrder = request.getSortOrder() != null
                ? request.getSortOrder()
                : menuCategoryRepository.findMaxSortOrderByPlaceId(placeId) + 1;

        MenuCategory category = MenuCategory.builder()
                .menuCategoryId(UUID.randomUUID().toString())
                .restaurant(restaurant)
                .name(request.getName().trim())
                .sortOrder(sortOrder)
                .build();

        MenuCategory saved = menuCategoryRepository.save(category);
        evictMenuCache(placeId);

        return MenuCategoryResponse.builder()
                .categoryId(saved.getMenuCategoryId())
                .placeId(placeId)
                .name(saved.getName())
                .sortOrder(saved.getSortOrder())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    /**
     * API 4: Cập nhật nhóm danh mục thực đơn
     */
    @Transactional
    public MenuCategoryResponse updateCategory(String userId, String categoryId, MenuCategoryRequest request) {
        MenuCategory category = menuCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

        checkPlaceOwner(category.getRestaurant(), userId);

        String newName = request.getName().trim();
        if (!newName.equalsIgnoreCase(category.getName())) {
            if (menuCategoryRepository.existsByRestaurantPlaceIdAndNameIgnoreCase(category.getRestaurant().getPlaceId(), newName)) {
                throw new AppException(ErrorCode.DUPLICATE_CATEGORY_NAME);
            }
            category.setName(newName);
        }

        if (request.getSortOrder() != null) {
            category.setSortOrder(request.getSortOrder());
        }

        MenuCategory saved = menuCategoryRepository.save(category);
        evictMenuCache(category.getRestaurant().getPlaceId());

        return MenuCategoryResponse.builder()
                .categoryId(saved.getMenuCategoryId())
                .placeId(saved.getRestaurant().getPlaceId())
                .name(saved.getName())
                .sortOrder(saved.getSortOrder())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    /**
     * API 5: Xóa nhóm danh mục thực đơn
     */
    @Transactional
    public void deleteCategory(String userId, String categoryId) {
        MenuCategory category = menuCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

        String placeId = category.getRestaurant().getPlaceId();
        checkPlaceOwner(category.getRestaurant(), userId);

        // Chuyển các món ăn sang nhóm chưa phân loại (NULL)
        menuItemRepository.clearCategoryFromItems(categoryId);
        menuCategoryRepository.delete(category);

        evictMenuCache(placeId);
    }

    /**
     * API 6: Thêm món ăn mới vào thực đơn (UC-17)
     */
    @Transactional
    public MenuItemDetailResponse createMenuItem(String userId, String placeId, MenuItemRequest request) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.RESTAURANT_NOT_FOUND));

        checkPlaceOwner(restaurant, userId);
        validatePrice(request.getPrice(), request.getOriginalPrice());

        MenuCategory category = null;
        if (request.getCategoryId() != null && !request.getCategoryId().isBlank()) {
            category = menuCategoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
            if (!placeId.equals(category.getRestaurant().getPlaceId())) {
                throw new AppException(ErrorCode.CATEGORY_NOT_FOUND);
            }
        }

        int sortOrder = request.getSortOrder() != null
                ? request.getSortOrder()
                : menuItemRepository.findMaxSortOrderByPlaceId(placeId) + 1;

        MenuItem item = MenuItem.builder()
                .itemId(UUID.randomUUID().toString())
                .restaurant(restaurant)
                .category(category)
                .name(request.getName().trim())
                .description(request.getDescription())
                .price(request.getPrice())
                .originalPrice(request.getOriginalPrice())
                .imageUrl(request.getImageUrl())
                .available(request.getIsAvailable() != null ? request.getIsAvailable() : true)
                .signature(Boolean.TRUE.equals(request.getIsSignature()))
                .active(true)
                .soldCount(0)
                .recommendCount(0)
                .sortOrder(sortOrder)
                .build();

        MenuItem saved = menuItemRepository.save(item);
        syncRestaurantPriceRange(placeId);
        evictMenuCache(placeId);

        return mapToDetail(saved);
    }

    /**
     * API 7: Cập nhật thông tin chi tiết món ăn
     */
    @Transactional
    public MenuItemDetailResponse updateMenuItem(String userId, String itemId, MenuItemUpdateRequest request) {
        MenuItem item = menuItemRepository.findByItemIdAndActiveTrue(itemId)
                .orElseThrow(() -> new AppException(ErrorCode.MENU_ITEM_NOT_FOUND));

        String placeId = item.getRestaurant().getPlaceId();
        checkPlaceOwner(item.getRestaurant(), userId);
        validatePrice(request.getPrice(), request.getOriginalPrice());

        if (request.getCategoryId() != null && !request.getCategoryId().isBlank()) {
            MenuCategory category = menuCategoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
            if (!placeId.equals(category.getRestaurant().getPlaceId())) {
                throw new AppException(ErrorCode.CATEGORY_NOT_FOUND);
            }
            item.setCategory(category);
        } else {
            item.setCategory(null);
        }

        item.setName(request.getName().trim());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setOriginalPrice(request.getOriginalPrice());
        item.setImageUrl(request.getImageUrl());
        if (request.getIsSignature() != null) {
            item.setSignature(request.getIsSignature());
        }
        if (request.getSortOrder() != null) {
            item.setSortOrder(request.getSortOrder());
        }

        MenuItem saved = menuItemRepository.save(item);
        syncRestaurantPriceRange(placeId);
        evictMenuCache(placeId);

        return mapToDetail(saved);
    }

    /**
     * API 8: Bật/tắt tình trạng Còn/Hết món tức thì (UC-18)
     */
    @Transactional
    public MenuItemSummaryResponse updateItemAvailability(String userId, String itemId, MenuItemAvailabilityRequest request) {
        MenuItem item = menuItemRepository.findByItemIdAndActiveTrue(itemId)
                .orElseThrow(() -> new AppException(ErrorCode.MENU_ITEM_NOT_FOUND));

        checkPlaceOwner(item.getRestaurant(), userId);

        item.setAvailable(request.getIsAvailable());
        MenuItem saved = menuItemRepository.save(item);

        String placeId = item.getRestaurant().getPlaceId();
        syncRestaurantPriceRange(placeId);
        evictMenuCache(placeId);

        return mapToSummary(saved);
    }

    /**
     * API 9: Xóa món ăn khỏi thực đơn (Soft Delete)
     */
    @Transactional
    public void deleteMenuItem(String userId, String itemId) {
        MenuItem item = menuItemRepository.findByItemIdAndActiveTrue(itemId)
                .orElseThrow(() -> new AppException(ErrorCode.MENU_ITEM_NOT_FOUND));

        checkPlaceOwner(item.getRestaurant(), userId);

        item.setActive(false);
        menuItemRepository.save(item);

        String placeId = item.getRestaurant().getPlaceId();
        syncRestaurantPriceRange(placeId);
        evictMenuCache(placeId);
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================
    private void syncRestaurantPriceRange(String placeId) {
        if (placeId == null || placeId.isBlank()) {
            return;
        }
        List<Object[]> rows = menuItemRepository.findPriceRangeByPlaceId(placeId);
        if (rows == null || rows.isEmpty() || rows.get(0) == null || rows.get(0)[0] == null) {
            return;
        }
        Object minObj = rows.get(0)[0];
        Object maxObj = rows.get(0)[1];
        BigDecimal minMenuPrice = minObj instanceof BigDecimal ? (BigDecimal) minObj : new BigDecimal(minObj.toString());
        BigDecimal maxMenuPrice = maxObj == null
                ? minMenuPrice
                : (maxObj instanceof BigDecimal ? (BigDecimal) maxObj : new BigDecimal(maxObj.toString()));

        restaurantRepository.findById(placeId).ifPresent(restaurant -> {
            restaurant.setMinPrice(minMenuPrice);
            if (maxMenuPrice.compareTo(minMenuPrice) >= 0) {
                restaurant.setMaxPrice(maxMenuPrice);
            }
            restaurantRepository.save(restaurant);
        });
    }
    private void checkPlaceOwner(Restaurant restaurant, String userId) {
        com.pandafood.entity.User user = userRepository.findById(userId).orElse(null);
        if (user != null && user.getRole() == com.pandafood.common.Role.ADMIN) {
            return;
        }
        if (restaurant.getOwner() == null || !userId.equals(restaurant.getOwner().getUserId())) {
            throw new AppException(ErrorCode.FORBIDDEN_NOT_OWNER);
        }
    }

    private void validatePrice(BigDecimal price, BigDecimal originalPrice) {
        if (price == null || price.compareTo(new BigDecimal("1000")) < 0) {
            throw new AppException(ErrorCode.INVALID_PRICE);
        }
        if (originalPrice != null && originalPrice.compareTo(price) < 0) {
            throw new AppException(ErrorCode.INVALID_PRICE);
        }
    }

    private void evictMenuCache(String placeId) {
        try {
            redisTemplate.delete(MENU_CACHE_PREFIX + placeId);
            log.info("Đã xóa cache thực đơn Redis cho quán placeId: {}", placeId);
        } catch (Exception e) {
            log.warn("Không thể xóa cache menu quán {}: {}", placeId, e.getMessage());
        }
    }

    private MenuItemSummaryResponse mapToSummary(MenuItem item) {
        Double discountPercent = null;
        if (item.getOriginalPrice() != null && item.getOriginalPrice().compareTo(item.getPrice()) > 0) {
            BigDecimal diff = item.getOriginalPrice().subtract(item.getPrice());
            discountPercent = diff.divide(item.getOriginalPrice(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(1, RoundingMode.HALF_UP)
                    .doubleValue();
        }

        return MenuItemSummaryResponse.builder()
                .itemId(item.getItemId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .originalPrice(item.getOriginalPrice())
                .discountPercent(discountPercent)
                .imageUrl(item.getImageUrl())
                .soldCount(item.getSoldCount())
                .recommendCount(item.getRecommendCount() != null ? item.getRecommendCount() : 0)
                .isSignature(item.isSignature())
                .isRecommended(false)
                .isAvailable(item.isAvailable())
                .sortOrder(item.getSortOrder())
                .build();
    }

    private MenuItemDetailResponse mapToDetail(MenuItem item) {
        Double discountPercent = null;
        if (item.getOriginalPrice() != null && item.getOriginalPrice().compareTo(item.getPrice()) > 0) {
            BigDecimal diff = item.getOriginalPrice().subtract(item.getPrice());
            discountPercent = diff.divide(item.getOriginalPrice(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(1, RoundingMode.HALF_UP)
                    .doubleValue();
        }

        return MenuItemDetailResponse.builder()
                .itemId(item.getItemId())
                .placeId(item.getRestaurant() != null ? item.getRestaurant().getPlaceId() : null)
                .placeName(item.getRestaurant() != null ? item.getRestaurant().getName() : null)
                .categoryId(item.getCategory() != null ? item.getCategory().getMenuCategoryId() : null)
                .categoryName(item.getCategory() != null ? item.getCategory().getName() : null)
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .originalPrice(item.getOriginalPrice())
                .discountPercent(discountPercent)
                .imageUrl(item.getImageUrl())
                .soldCount(item.getSoldCount())
                .recommendCount(item.getRecommendCount() != null ? item.getRecommendCount() : 0)
                .isSignature(item.isSignature())
                .isRecommended(false)
                .isAvailable(item.isAvailable())
                .sortOrder(item.getSortOrder())
                .createdAt(item.getCreatedAt())
                .build();
    }
}
