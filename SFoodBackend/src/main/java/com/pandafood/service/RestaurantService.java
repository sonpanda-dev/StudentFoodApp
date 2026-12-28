package com.pandafood.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.restaurant.*;
import com.pandafood.dto.review.StructuredReviewMeta;
import com.pandafood.entity.*;
import com.pandafood.infrastructure.weather.WeatherClient;
import com.pandafood.infrastructure.weather.WeatherData;
import com.pandafood.repository.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UniversityRepository universityRepository;
    private final UserRepository userRepository;
    private final InteractionRepository interactionRepository;
    private final ReportRepository reportRepository;
    private final MenuItemRepository menuItemRepository;
    private final ReviewRepository reviewRepository;
    private final PromotionRepository promotionRepository;
    private final FavoriteRepository favoriteRepository;
    private final PlaceContributionRepository placeContributionRepository;
    private final PlaceCategoryRepository placeCategoryRepository;
    private final CategoryRepository categoryRepository;
    private final PlaceTagRepository placeTagRepository;
    private final FoodTagRepository foodTagRepository;
    private final WeatherClient weatherClient;
    private final OsmOverpassService osmOverpassService;
    private final StudentProfileService studentProfileService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ==========================================
    // API 1: GET /api/v1/restaurants/nearby
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<RestaurantSummaryResponse> getNearbyRestaurants(
            BigDecimal latitude,
            BigDecimal longitude,
            Double radiusKm,
            String type,
            String sortBy,
            int page,
            int size
    ) {
        return getNearbyRestaurants(latitude, longitude, radiusKm, type, null, null, null, null, sortBy, page, size);
    }

    @Transactional(readOnly = true)
    public PageResponse<RestaurantSummaryResponse> getNearbyRestaurants(
            BigDecimal latitude,
            BigDecimal longitude,
            Double radiusKm,
            String type,
            String universityId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean openNow,
            String sortBy,
            int page,
            int size
    ) {
        BigDecimal anchorLat = latitude;
        BigDecimal anchorLng = longitude;
        if (StringUtils.hasText(universityId)) {
            University university = universityRepository.findById(universityId.trim()).orElse(null);
            if (university != null && university.getLatitude() != null && university.getLongitude() != null) {
                anchorLat = university.getLatitude();
                anchorLng = university.getLongitude();
            }
        }

        if (anchorLat == null || anchorLng == null ||
                anchorLat.compareTo(new BigDecimal("-90")) < 0 || anchorLat.compareTo(new BigDecimal("90")) > 0 ||
                anchorLng.compareTo(new BigDecimal("-180")) < 0 || anchorLng.compareTo(new BigDecimal("180")) > 0) {
            throw new AppException(ErrorCode.INVALID_COORDINATES);
        }

        double radius = (radiusKm != null && radiusKm > 0) ? Math.max(0.2, Math.min(radiusKm, 15.0)) : 3.0;

        List<Restaurant> nearbyList = restaurantRepository.findNearbyRestaurants(anchorLat, anchorLng, radius);

        // Lọc theo loại hình nếu có
        if (StringUtils.hasText(type)) {
            nearbyList = nearbyList.stream()
                    .filter(r -> type.equalsIgnoreCase(r.getType()))
                    .collect(Collectors.toList());
        }

        // Chuyển đổi sang Response kèm tính khoảng cách & giờ mở cửa tin cậy
        final BigDecimal refLat = anchorLat;
        final BigDecimal refLng = anchorLng;
        List<RestaurantSummaryResponse> summaries = nearbyList.stream()
                .map(r -> toSummaryResponse(r, refLat, refLng))
                .collect(Collectors.toList());

        // Bổ sung khoảng giá thực tế từ thực đơn trước khi lọc ngân sách
        attachMenuPriceRangeToSummaries(
                summaries,
                summaries.stream().map(RestaurantSummaryResponse::getPlaceId).filter(Objects::nonNull).distinct().collect(Collectors.toList())
        );

        // Lọc theo ngân sách sinh viên (nếu có)
        if (minPrice != null || maxPrice != null) {
            summaries = summaries.stream().filter(s -> {
                BigDecimal effectiveAvg = resolveEffectiveAveragePrice(s.getAvgPricePerPerson(), s.getPriceMin(), s.getPriceMax());
                if (effectiveAvg == null) return false;
                if (minPrice != null && effectiveAvg.compareTo(minPrice) < 0) {
                    if (s.getPriceMax() == null || s.getPriceMax().compareTo(minPrice) < 0) return false;
                }
                if (maxPrice != null && effectiveAvg.compareTo(maxPrice) > 0) {
                    if (s.getPriceMin() == null || s.getPriceMin().compareTo(maxPrice) > 0) return false;
                }
                return true;
            }).collect(Collectors.toList());
        }

        // Lọc "Đang mở" CHỈ với những quán có dữ liệu giờ hoạt động đáng tin cậy & xác nhận đang mở
        if (Boolean.TRUE.equals(openNow)) {
            summaries = summaries.stream()
                    .filter(s -> Boolean.TRUE.equals(s.getHasReliableHours()) && "OPEN".equalsIgnoreCase(s.getOpenStatus()))
                    .collect(Collectors.toList());
        }

        // Sắp xếp
        if ("rating".equalsIgnoreCase(sortBy)) {
            summaries.sort((a, b) -> {
                BigDecimal ra = a.getRating() != null ? a.getRating() : BigDecimal.ZERO;
                BigDecimal rb = b.getRating() != null ? b.getRating() : BigDecimal.ZERO;
                return rb.compareTo(ra);
            });
        } else if ("popular".equalsIgnoreCase(sortBy)) {
            summaries.sort((a, b) -> Integer.compare(
                    b.getTotalReviews() != null ? b.getTotalReviews() : 0,
                    a.getTotalReviews() != null ? a.getTotalReviews() : 0
            ));
        } else if ("price_asc".equalsIgnoreCase(sortBy)) {
            summaries.sort(Comparator.comparing(
                    s -> {
                        BigDecimal p = resolveEffectiveAveragePrice(s.getAvgPricePerPerson(), s.getPriceMin(), s.getPriceMax());
                        return p != null ? p : new BigDecimal("999999999");
                    }
            ));
        } else {
            // default: distance
            summaries.sort(Comparator.comparingDouble(s -> s.getDistanceKm() != null ? s.getDistanceKm() : Double.MAX_VALUE));
        }

        // Phân trang thủ công trên tập kết quả
        int totalElements = summaries.size();
        int safeSize = Math.max(1, size);
        int fromIndex = Math.min(page * safeSize, totalElements);
        int toIndex = Math.min(fromIndex + safeSize, totalElements);
        List<RestaurantSummaryResponse> pagedList = new ArrayList<>(summaries.subList(fromIndex, toIndex));
        attachPlaceMeta(pagedList);
        attachMapPreviewMeta(pagedList);

        int totalPages = (int) Math.ceil((double) totalElements / safeSize);
        return PageResponse.<RestaurantSummaryResponse>builder()
                .content(pagedList)
                .page(page)
                .size(safeSize)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .last(page >= totalPages - 1)
                .build();
    }

    // ==========================================
    // API 1B: GET /api/v1/restaurants/{id}/map-preview
    // ==========================================
    @Transactional(readOnly = true)
    public MapPlacePreviewResponse getMapPlacePreview(String placeId, Double refLat, Double refLng) {
        if (placeId != null && placeId.startsWith("osm_")) {
            RestaurantDetailResponse osm = osmOverpassService.getOsmPlaceDetail(placeId);
            if (osm != null) {
                Double dist = null;
                if (refLat != null && refLng != null && osm.getLatitude() != null && osm.getLongitude() != null) {
                    dist = Math.round(calculateDistanceKm(refLat, refLng, osm.getLatitude().doubleValue(), osm.getLongitude().doubleValue()) * 100.0) / 100.0;
                }
                ReliableOpenResult openEval = evaluateReliableOpenStatusFromStrings(osm.getOpeningHours(), osm.getLiveStatus());
                return MapPlacePreviewResponse.builder()
                        .placeId(osm.getPlaceId())
                        .name(osm.getName())
                        .address(osm.getAddress())
                        .district(osm.getDistrict())
                        .spotType(osm.getSpotType())
                        .cuisine(osm.getCuisine())
                        .latitude(osm.getLatitude())
                        .longitude(osm.getLongitude())
                        .distanceKm(dist)
                        .priceMin(osm.getPriceMin())
                        .priceMax(osm.getPriceMax())
                        .avgPricePerPerson(resolveEffectiveAveragePrice(osm.getAvgPricePerPerson(), osm.getPriceMin(), osm.getPriceMax()))
                        .rating(osm.getRatingAverage())
                        .totalReviews(osm.getReviewCount() != null ? osm.getReviewCount() : 0)
                        .openingHours(osm.getOpeningHours())
                        .openTime(osm.getOpenTime())
                        .closeTime(osm.getCloseTime())
                        .is24h(osm.getIs24h())
                        .isOpenNow(openEval.isOpenNow)
                        .hasReliableHours(openEval.hasReliableHours)
                        .openStatus(openEval.openStatus)
                        .openStatusLabel(openEval.openStatusLabel)
                        .coverPhotoUrl(osm.getCoverUrl())
                        .foodPhotos(osm.getPhotos() != null ? osm.getPhotos() : Collections.emptyList())
                        .featuredDishes(Collections.emptyList())
                        .recentReviews(Collections.emptyList())
                        .build();
            }
        }

        Restaurant restaurant = restaurantRepository.findById(placeId)
                .filter(r -> r.isActive() && "APPROVED".equalsIgnoreCase(r.getVerificationStatus()))
                .orElseThrow(() -> new AppException(ErrorCode.PLACE_NOT_FOUND));

        Double dist = null;
        if (refLat != null && refLng != null && restaurant.getLatitude() != null && restaurant.getLongitude() != null) {
            dist = Math.round(calculateDistanceKm(
                    refLat, refLng,
                    restaurant.getLatitude().doubleValue(),
                    restaurant.getLongitude().doubleValue()
            ) * 100.0) / 100.0;
        }

        // Lấy thực đơn nổi bật
        List<MenuItem> menuItems = menuItemRepository.findFeaturedByPlaceIds(Collections.singletonList(placeId));
        List<RestaurantSummaryResponse.FeaturedDishSummary> featuredDishes = menuItems.stream()
                .limit(6)
                .map(this::toFeaturedDishSummary)
                .collect(Collectors.toList());

        // Tính khoảng giá chính xác từ thực đơn (fallback về quán)
        BigDecimal priceMin = restaurant.getMinPrice();
        BigDecimal priceMax = restaurant.getMaxPrice();
        List<BigDecimal> menuPrices = menuItems.stream()
                .map(MenuItem::getPrice)
                .filter(p -> p != null && p.compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());
        if (!menuPrices.isEmpty()) {
            priceMin = menuPrices.stream().min(Comparator.naturalOrder()).orElse(priceMin);
            priceMax = menuPrices.stream().max(Comparator.naturalOrder()).orElse(priceMax);
        }

        // Lấy top 3 review thực tế gần nhất (ưu tiên đã check-in)
        List<Review> topReviews = reviewRepository.findTopPreviewReviewsByPlaceId(placeId, PageRequest.of(0, 3));
        List<RestaurantSummaryResponse.ReviewSnippetSummary> reviewSnippets = topReviews.stream()
                .map(this::toReviewSnippetSummary)
                .collect(Collectors.toList());

        Double avgSpentVal = reviewRepository.calculateAverageSpentAmount(placeId);
        BigDecimal avgSpentFromReviews = avgSpentVal != null && avgSpentVal > 0
                ? BigDecimal.valueOf(Math.round(avgSpentVal / 1000.0) * 1000L)
                : null;

        // Gom bộ ảnh món ăn & quán (ưu tiên ảnh món thực tế & ảnh review sinh viên)
        LinkedHashSet<String> foodPhotos = new LinkedHashSet<>();
        for (MenuItem m : menuItems) {
            String url = resolveMenuItemPhoto(m);
            if (StringUtils.hasText(url)) foodPhotos.add(url);
            if (foodPhotos.size() >= 8) break;
        }
        for (RestaurantSummaryResponse.ReviewSnippetSummary rv : reviewSnippets) {
            if (StringUtils.hasText(rv.getPhotoUrl())) foodPhotos.add(rv.getPhotoUrl());
            if (foodPhotos.size() >= 10) break;
        }
        if (StringUtils.hasText(restaurant.getCoverUrl())) {
            foodPhotos.add(restaurant.getCoverUrl().trim());
        }
        for (String photo : parseJsonArray(restaurant.getPhotos())) {
            if (StringUtils.hasText(photo)) foodPhotos.add(photo.trim());
            if (foodPhotos.size() >= 10) break;
        }

        String cover = StringUtils.hasText(restaurant.getCoverUrl())
                ? restaurant.getCoverUrl().trim()
                : foodPhotos.stream().findFirst().orElse(null);

        ReliableOpenResult openEval = evaluateReliableOpenStatus(restaurant);
        String[] openClose = parseOpenClose(restaurant.getOpeningHours());

        return MapPlacePreviewResponse.builder()
                .placeId(restaurant.getPlaceId())
                .name(restaurant.getName())
                .address(restaurant.getAddress())
                .district(restaurant.getDistrict())
                .landmarkHint(restaurant.getLandmarkHint())
                .spotType(StringUtils.hasText(restaurant.getSpotType()) ? restaurant.getSpotType() : "FIXED_SHOP")
                .cuisine(restaurant.getCuisine())
                .universityId(restaurant.getUniversity() != null ? restaurant.getUniversity().getId() : null)
                .universityShortName(restaurant.getUniversity() != null ? restaurant.getUniversity().getShortName() : null)
                .latitude(restaurant.getLatitude())
                .longitude(restaurant.getLongitude())
                .distanceKm(dist)
                .priceMin(priceMin)
                .priceMax(priceMax)
                .avgPricePerPerson(resolveEffectiveAveragePrice(restaurant.getAvgPricePerPerson(), priceMin, priceMax))
                .avgSpentFromReviews(avgSpentFromReviews)
                .rating(restaurant.getRating())
                .totalReviews(restaurant.getTotalReviews() != null ? restaurant.getTotalReviews() : 0)
                .openingHours(restaurant.getOpeningHours())
                .openTime(openClose[0])
                .closeTime(openClose[1])
                .is24h(is24hHours(restaurant.getOpeningHours()))
                .isOpenNow(openEval.isOpenNow)
                .hasReliableHours(openEval.hasReliableHours)
                .openStatus(openEval.openStatus)
                .openStatusLabel(openEval.openStatusLabel)
                .liveStatus(restaurant.getEffectiveLiveStatus())
                .liveStatusUpdatedAt(restaurant.getEffectiveLiveStatus() != null ? restaurant.getLiveStatusUpdatedAt() : null)
                .liveStatusReporterName(restaurant.getEffectiveLiveStatus() != null ? restaurant.getLiveStatusReporterName() : null)
                .coverPhotoUrl(cover)
                .foodPhotos(new ArrayList<>(foodPhotos))
                .featuredDishes(featuredDishes)
                .recentReviews(reviewSnippets)
                .activeDeal(activeDealForPlace(placeId))
                .build();
    }

    // ==========================================
    // API 2: GET /api/v1/restaurants/by-university/{universityId}
    // ==========================================
    @Transactional(readOnly = true)
    public Map<String, Object> getRestaurantsByUniversity(String universityId, int page, int size, String cuisine) {
        University university = universityRepository.findById(universityId)
                .orElseThrow(() -> new AppException(ErrorCode.UNIVERSITY_NOT_FOUND));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "rating"));
        Page<Restaurant> restaurantPage = restaurantRepository.findByUniversityIdAndActiveTrueAndVerificationStatus(
                universityId, "APPROVED", pageable
        );

        List<RestaurantSummaryResponse> summaries = restaurantPage.getContent().stream()
                .map(r -> toSummaryResponse(r, university.getLatitude(), university.getLongitude()))
                .collect(Collectors.toList());
        attachPlaceMeta(summaries);

        Map<String, Object> response = new HashMap<>();
        response.put("university", UniversityResponse.builder()
                .id(university.getId())
                .name(university.getName())
                .shortName(university.getShortName())
                .province(university.getProvince())
                .logoUrl(university.getLogoUrl())
                .latitude(university.getLatitude())
                .longitude(university.getLongitude())
                .address(university.getAddress())
                .build());

        response.put("restaurants", PageResponse.<RestaurantSummaryResponse>builder()
                .content(summaries)
                .page(page)
                .size(size)
                .totalElements(restaurantPage.getTotalElements())
                .totalPages(restaurantPage.getTotalPages())
                .last(restaurantPage.isLast())
                .build());

        return response;
    }

    // ==========================================
    // API 3: GET /api/v1/restaurants/{id}
    // ==========================================
    @Transactional
    public RestaurantDetailResponse getRestaurantDetail(String placeId, String currentUserId) {
        if (placeId != null && placeId.startsWith("osm_")) {
            RestaurantDetailResponse osmDetail = osmOverpassService.getOsmPlaceDetail(placeId);
            if (osmDetail != null) {
                if (StringUtils.hasText(currentUserId)) {
                    osmDetail.setIsFavorited(favoriteRepository.existsByUserUserIdAndTargetIdAndTargetType(
                            currentUserId, placeId, "PLACE"
                    ));
                }
                return osmDetail;
            }
        }

        Restaurant restaurant = restaurantRepository.findById(placeId)
                .filter(r -> r.isActive() && "APPROVED".equalsIgnoreCase(r.getVerificationStatus()))
                .orElseThrow(() -> new AppException(ErrorCode.PLACE_NOT_FOUND));

        restaurantRepository.incrementViewCount(placeId);

        boolean isFavorited = false;
        if (StringUtils.hasText(currentUserId)) {
            isFavorited = favoriteRepository.existsByUserUserIdAndTargetIdAndTargetType(
                    currentUserId, placeId, "PLACE"
            );
        }

        // Lấy danh sách ảnh banner (tách biệt hoàn toàn với avatarUrl của quán)
        List<String> photosList = new ArrayList<>();
        if (StringUtils.hasText(restaurant.getCoverUrl())) {
            photosList.add(restaurant.getCoverUrl().trim());
        }
        for (String photo : parseJsonArray(restaurant.getPhotos())) {
            if (StringUtils.hasText(photo) && !photosList.contains(photo.trim())) {
                photosList.add(photo.trim());
            }
        }
        List<String> amenitiesList = parseJsonArray(restaurant.getAmenities());

        // Lấy khuyến mãi đang chạy
        List<RestaurantDetailResponse.PromotionSummary> promoList = promotionRepository
                .findByRestaurantPlaceIdAndActiveTrue(placeId)
                .stream()
                .map(p -> RestaurantDetailResponse.PromotionSummary.builder()
                        .promoId(p.getPromoId())
                        .code(p.getCode())
                        .title(p.getTitle())
                        .discountValue(p.getDiscountValue())
                        .build())
                .collect(Collectors.toList());

        // Lấy menu món ăn đặc sắc
        List<RestaurantDetailResponse.MenuItemSummary> menuList = menuItemRepository
                .findByRestaurantPlaceIdAndAvailableTrue(placeId)
                .stream()
                .limit(5)
                .map(m -> RestaurantDetailResponse.MenuItemSummary.builder()
                        .itemId(m.getItemId())
                        .name(m.getName())
                        .price(m.getPrice())
                        .photoUrl(m.getPhotoUrl())
                        .recommendCount(m.getRecommendCount() != null ? m.getRecommendCount() : 0)
                        .isSignature(m.isSignature())
                        .build())
                .collect(Collectors.toList());

        List<Category> placeCategories = sortedCategoriesForPlace(placeId);

        RestaurantDetailResponse.OwnerSummary ownerSummary = null;
        if (restaurant.getOwner() != null) {
            ownerSummary = RestaurantDetailResponse.OwnerSummary.builder()
                    .ownerId(restaurant.getOwner().getUserId())
                    .fullName(restaurant.getOwner().getFullName())
                    .isVerified(restaurant.isVerified())
                    .build();
        }

        BigDecimal resolvedPriceMin = restaurant.getMinPrice();
        BigDecimal resolvedPriceMax = restaurant.getMaxPrice();
        List<Object[]> priceRangeRows = menuItemRepository.findPriceRangeByPlaceId(placeId);
        if (priceRangeRows != null && !priceRangeRows.isEmpty()
                && priceRangeRows.get(0) != null && priceRangeRows.get(0)[0] != null) {
            Object minObj = priceRangeRows.get(0)[0];
            Object maxObj = priceRangeRows.get(0)[1];
            resolvedPriceMin = minObj instanceof BigDecimal ? (BigDecimal) minObj : new BigDecimal(minObj.toString());
            resolvedPriceMax = maxObj == null
                    ? resolvedPriceMin
                    : (maxObj instanceof BigDecimal ? (BigDecimal) maxObj : new BigDecimal(maxObj.toString()));
        }

        ReliableOpenResult detailOpenEval = evaluateReliableOpenStatus(restaurant);

        return RestaurantDetailResponse.builder()
                .placeId(restaurant.getPlaceId())
                .name(restaurant.getName())
                .address(restaurant.getAddress())
                .district(restaurant.getDistrict())
                .ward(restaurant.getWard())
                .city(restaurant.getCity())
                .phoneNumber(restaurant.getPhone())
                .website(restaurant.getWebsite())
                .latitude(restaurant.getLatitude())
                .longitude(restaurant.getLongitude())
                .ratingAverage(restaurant.getRating())
                .reviewCount(restaurant.getTotalReviews())
                .priceMin(resolvedPriceMin)
                .priceMax(resolvedPriceMax)
                .avgPricePerPerson(restaurant.getAvgPricePerPerson())
                .openingHours(restaurant.getOpeningHours())
                .isOpenNow(detailOpenEval.isOpenNow)
                .hasReliableHours(detailOpenEval.hasReliableHours)
                .openStatus(detailOpenEval.openStatus)
                .openStatusLabel(detailOpenEval.openStatusLabel)
                .type(restaurant.getType())
                .spotType(StringUtils.hasText(restaurant.getSpotType()) ? restaurant.getSpotType() : "FIXED_SHOP")
                .landmarkHint(restaurant.getLandmarkHint())
                .timeSlots(parseTimeSlots(restaurant.getTimeSlots()))
                .liveStatus(restaurant.getEffectiveLiveStatus())
                .liveStatusUpdatedAt(restaurant.getEffectiveLiveStatus() != null ? restaurant.getLiveStatusUpdatedAt() : null)
                .liveStatusReporterName(restaurant.getEffectiveLiveStatus() != null ? restaurant.getLiveStatusReporterName() : null)
                .cuisine(restaurant.getCuisine())
                .description(restaurant.getDescription())
                .verificationStatus(restaurant.getVerificationStatus())
                .checkInCount(restaurant.getCheckInCount() != null ? restaurant.getCheckInCount() : 0)
                .viewCount((restaurant.getViewCount() != null ? restaurant.getViewCount() : 0) + 1)
                .favoriteCount(restaurant.getFavoriteCount() != null ? restaurant.getFavoriteCount() : 0)
                .avatarUrl(restaurant.getAvatarUrl())
                .coverUrl(restaurant.getCoverUrl())
                .amenities(amenitiesList)
                .studentDiscountNote(restaurant.getStudentDiscountNote())
                .bestForTags(parseJsonArray(restaurant.getBestForTags()))
                .universityId(restaurant.getUniversity() != null ? restaurant.getUniversity().getId() : null)
                .universityShortName(restaurant.getUniversity() != null ? restaurant.getUniversity().getShortName() : null)
                .photos(photosList)
                .owner(ownerSummary)
                .isFavorited(isFavorited)
                .activePromotions(promoList)
                .featuredMenuItems(menuList)
                .categoryIds(placeCategories.stream().map(Category::getCategoryId).collect(Collectors.toList()))
                .categoryNames(placeCategories.stream().map(Category::getName).collect(Collectors.toList()))
                .tags(tagsForPlace(placeId))
                .groupFriendly(restaurant.isGroupFriendly())
                .studyFriendly(restaurant.isStudyFriendly())
                .openTime(parseOpenClose(restaurant.getOpeningHours())[0])
                .closeTime(parseOpenClose(restaurant.getOpeningHours())[1])
                .is24h(is24hHours(restaurant.getOpeningHours()))
                .activeDeal(activeDealForPlace(placeId))
                .build();
    }

    // ==========================================
    // API 4: GET /api/v1/restaurants/search
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<RestaurantSummaryResponse> searchRestaurants(
            String keyword,
            String type,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            BigDecimal minRating,
            String sortBy,
            int page,
            int size
    ) {
        return searchRestaurants(keyword, type, minPrice, maxPrice, minRating, null, null, null, sortBy, page, size);
    }

    @Transactional(readOnly = true)
    public PageResponse<RestaurantSummaryResponse> searchRestaurants(
            String keyword,
            String type,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            BigDecimal minRating,
            String universityId,
            Boolean openNow,
            String amenity,
            String sortBy,
            int page,
            int size
    ) {
        return searchRestaurants(keyword, type, minPrice, maxPrice, minRating, universityId, openNow, amenity, null, sortBy, page, size);
    }

    @Transactional(readOnly = true)
    public PageResponse<RestaurantSummaryResponse> searchRestaurants(
            String keyword,
            String type,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            BigDecimal minRating,
            String universityId,
            Boolean openNow,
            String amenity,
            String studentPreset,
            String sortBy,
            int page,
            int size
    ) {
        return searchRestaurants(
                keyword, type, minPrice, maxPrice, minRating, universityId, openNow,
                amenity, null, null, null, null, null, null, null,
                studentPreset, sortBy, page, size
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<RestaurantSummaryResponse> searchRestaurants(
            String keyword,
            String type,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            BigDecimal minRating,
            String universityId,
            Boolean openNow,
            String amenity,
            String amenitiesCsv,
            Double latitude,
            Double longitude,
            Double radiusKm,
            String timeSlot,
            String mealNeed,
            String groupSize,
            String studentPreset,
            String sortBy,
            int page,
            int size
    ) {
        String preset = StringUtils.hasText(studentPreset) ? studentPreset.trim().toUpperCase(Locale.ROOT) : null;
        BigDecimal resolvedMinPrice = minPrice;
        BigDecimal resolvedMaxPrice = maxPrice;
        BigDecimal resolvedMinRating = minRating;
        Boolean resolvedOpenNow = openNow;
        Double resolvedRadiusKm = radiusKm;
        String resolvedTimeSlot = StringUtils.hasText(timeSlot) ? timeSlot.trim().toUpperCase(Locale.ROOT) : null;
        String resolvedMealNeed = StringUtils.hasText(mealNeed) ? mealNeed.trim().toUpperCase(Locale.ROOT) : null;
        String resolvedGroupSize = StringUtils.hasText(groupSize) ? groupSize.trim().toUpperCase(Locale.ROOT) : null;
        String resolvedSortBy = sortBy;

        Set<String> amenityTokens = new LinkedHashSet<>();
        if (StringUtils.hasText(amenity)) {
            amenityTokens.add(amenity.trim());
        }
        if (StringUtils.hasText(amenitiesCsv)) {
            for (String token : amenitiesCsv.split(",")) {
                if (StringUtils.hasText(token)) {
                    amenityTokens.add(token.trim());
                }
            }
        }

        // Apply canonical student scenario presets cleanly without overriding explicit user choices
        if ("END_OF_MONTH".equals(preset) || "BUDGET_25K".equals(preset)) {
            if (resolvedMaxPrice == null) resolvedMaxPrice = BigDecimal.valueOf(25000);
            if (!StringUtils.hasText(resolvedSortBy) || "rating".equalsIgnoreCase(resolvedSortBy)) {
                resolvedSortBy = "price_asc";
            }
        } else if ("DAILY_LUNCH".equals(preset)) {
            if (resolvedMinPrice == null) resolvedMinPrice = BigDecimal.valueOf(20000);
            if (resolvedMaxPrice == null) resolvedMaxPrice = BigDecimal.valueOf(35000);
            if (resolvedTimeSlot == null) resolvedTimeSlot = "NOON";
            if (resolvedMealNeed == null) resolvedMealNeed = "FILLING";
        } else if ("NEAR_CAMPUS".equals(preset)) {
            if (resolvedRadiusKm == null && latitude != null && longitude != null) resolvedRadiusKm = 1.0;
            if (resolvedMinRating == null) resolvedMinRating = BigDecimal.valueOf(4.0);
            if (!StringUtils.hasText(resolvedSortBy) || "rating".equalsIgnoreCase(resolvedSortBy)) {
                resolvedSortBy = "distance";
            }
        } else if ("GOOD_AND_CHEAP".equals(preset)) {
            if (resolvedMaxPrice == null) resolvedMaxPrice = BigDecimal.valueOf(35000);
            if (resolvedMinRating == null) resolvedMinRating = BigDecimal.valueOf(4.0);
            if (!StringUtils.hasText(resolvedSortBy) || "rating".equalsIgnoreCase(resolvedSortBy)) {
                resolvedSortBy = "value";
            }
        } else if ("STUDY_DEADLINE".equals(preset)) {
            if (amenityTokens.isEmpty()) {
                amenityTokens.add("WIFI");
                amenityTokens.add("SEATING");
            }
        } else if ("GROUP_BILL".equals(preset)) {
            if (resolvedGroupSize == null) resolvedGroupSize = "GROUP";
            if (resolvedMinRating == null) resolvedMinRating = BigDecimal.valueOf(4.0);
        } else if ("LATE_NIGHT".equals(preset)) {
            if (resolvedTimeSlot == null) resolvedTimeSlot = "LATE_NIGHT";
        }

        Sort sort = Sort.by(Sort.Direction.DESC, "rating");
        if ("price_asc".equalsIgnoreCase(resolvedSortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "minPrice");
        } else if ("avg_price_asc".equalsIgnoreCase(resolvedSortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "avgPricePerPerson");
        } else if ("price_desc".equalsIgnoreCase(resolvedSortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "maxPrice");
        } else if ("popular".equalsIgnoreCase(resolvedSortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "totalReviews");
        }

        int safePage = Math.max(0, page);
        int safeSize = Math.min(50, Math.max(1, size));
        String cleanKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        String cleanType = StringUtils.hasText(type) ? type.trim() : null;
        String cleanUniId = StringUtils.hasText(universityId) ? universityId.trim() : null;
        BigDecimal userLat = latitude != null ? BigDecimal.valueOf(latitude) : null;
        BigDecimal userLng = longitude != null ? BigDecimal.valueOf(longitude) : null;

        boolean requiresPostFilter = Boolean.TRUE.equals(resolvedOpenNow)
                || (resolvedRadiusKm != null && resolvedRadiusKm > 0 && latitude != null && longitude != null)
                || resolvedTimeSlot != null
                || resolvedMealNeed != null
                || resolvedGroupSize != null
                || !amenityTokens.isEmpty()
                || "LATE_NIGHT".equals(preset)
                || "GROUP_BILL".equals(preset)
                || "QUICK_BITE".equals(preset)
                || "STUDY_DEADLINE".equals(preset)
                || "distance".equalsIgnoreCase(resolvedSortBy)
                || "value".equalsIgnoreCase(resolvedSortBy);

        if (requiresPostFilter) {
            final Double finalRadiusKm = resolvedRadiusKm;
            final String finalTimeSlot = resolvedTimeSlot;
            final String finalMealNeed = resolvedMealNeed;
            final String finalGroupSize = resolvedGroupSize;
            final Set<String> finalAmenities = amenityTokens;

            List<Restaurant> matched = restaurantRepository.searchRestaurants(
                            cleanKeyword, cleanType, resolvedMinPrice, resolvedMaxPrice, resolvedMinRating, cleanUniId, null,
                            PageRequest.of(0, 300, sort)
                    ).getContent().stream()
                    .filter(r -> !Boolean.TRUE.equals(resolvedOpenNow) || isCurrentlyOpen(r.getOpeningHours()))
                    .filter(r -> matchesRadius(r, latitude, longitude, finalRadiusKm))
                    .filter(r -> matchesTimeSlot(r, finalTimeSlot))
                    .filter(r -> matchesMealNeed(r, finalMealNeed))
                    .filter(r -> matchesGroupSize(r, finalGroupSize))
                    .filter(r -> matchesAmenities(r, finalAmenities))
                    .filter(r -> matchesStudentPreset(r, preset))
                    .collect(Collectors.toList());

            if ("distance".equalsIgnoreCase(resolvedSortBy) && latitude != null && longitude != null) {
                matched.sort(Comparator.comparingDouble(r -> computeSafeDistanceKm(r, latitude, longitude)));
            } else if ("value".equalsIgnoreCase(resolvedSortBy)) {
                matched.sort((a, b) -> Double.compare(computeValueScore(b), computeValueScore(a)));
            }

            int from = Math.min(safePage * safeSize, matched.size());
            int to = Math.min(from + safeSize, matched.size());
            List<RestaurantSummaryResponse> slice = matched.subList(from, to).stream()
                    .map(r -> toSummaryResponse(r, userLat, userLng))
                    .collect(Collectors.toList());
            attachPlaceMeta(slice);
            int totalPages = (int) Math.ceil((double) matched.size() / safeSize);

            return PageResponse.<RestaurantSummaryResponse>builder()
                    .content(slice)
                    .page(safePage)
                    .size(safeSize)
                    .totalElements(matched.size())
                    .totalPages(totalPages)
                    .last(safePage >= Math.max(0, totalPages - 1))
                    .build();
        }

        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        Page<Restaurant> result = restaurantRepository.searchRestaurants(
                cleanKeyword,
                cleanType,
                resolvedMinPrice,
                resolvedMaxPrice,
                resolvedMinRating,
                cleanUniId,
                null,
                pageable
        );

        List<RestaurantSummaryResponse> content = result.getContent().stream()
                .map(r -> toSummaryResponse(r, userLat, userLng))
                .collect(Collectors.toList());
        attachPlaceMeta(content);

        return PageResponse.<RestaurantSummaryResponse>builder()
                .content(content)
                .page(safePage)
                .size(safeSize)
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .last(result.isLast())
                .build();
    }

    private double computeSafeDistanceKm(Restaurant r, Double lat, Double lng) {
        if (lat == null || lng == null || r.getLatitude() == null || r.getLongitude() == null) {
            return Double.MAX_VALUE;
        }
        return calculateDistanceKm(lat, lng, r.getLatitude().doubleValue(), r.getLongitude().doubleValue());
    }

    private double computeValueScore(Restaurant r) {
        double rating = r.getRating() != null ? r.getRating().doubleValue() : 3.5;
        double effectivePrice = 35000.0;
        if (r.getAvgPricePerPerson() != null && r.getAvgPricePerPerson().doubleValue() > 0) {
            effectivePrice = r.getAvgPricePerPerson().doubleValue();
        } else if (r.getMinPrice() != null && r.getMinPrice().doubleValue() > 0) {
            effectivePrice = r.getMinPrice().doubleValue();
        }
        double priceBonus = Math.max(0.4, 60000.0 / Math.max(15000.0, effectivePrice));
        return rating * 2.0 + Math.min(2.5, priceBonus);
    }

    private String buildPlaceSearchBlob(Restaurant r) {
        return (Objects.toString(r.getName(), "") + " "
                + Objects.toString(r.getCuisine(), "") + " "
                + Objects.toString(r.getDescription(), "") + " "
                + Objects.toString(r.getAmenities(), "") + " "
                + Objects.toString(r.getBestForTags(), "") + " "
                + Objects.toString(r.getType(), "") + " "
                + Objects.toString(r.getSpotType(), "")).toLowerCase(Locale.ROOT);
    }

    private boolean matchesRadius(Restaurant r, Double lat, Double lng, Double radiusKm) {
        if (radiusKm == null || radiusKm <= 0 || lat == null || lng == null) return true;
        if (r.getLatitude() == null || r.getLongitude() == null) return false;
        double dist = calculateDistanceKm(lat, lng, r.getLatitude().doubleValue(), r.getLongitude().doubleValue());
        return dist <= radiusKm;
    }

    private boolean matchesTimeSlot(Restaurant r, String slot) {
        if (!StringUtils.hasText(slot)) return true;
        List<String> slots = parseTimeSlots(r.getTimeSlots());
        String normalized = slot.toUpperCase(Locale.ROOT);
        if (!slots.isEmpty()) {
            if ("NOON".equals(normalized) || "LUNCH".equals(normalized)) {
                if (slots.contains("NOON") || slots.contains("LUNCH") || slots.contains("AFTERNOON")) return true;
            } else if (slots.contains(normalized)) {
                return true;
            }
        }
        String oh = Objects.toString(r.getOpeningHours(), "").trim();
        String text = buildPlaceSearchBlob(r);
        if ("LATE_NIGHT".equals(normalized)) {
            return isLateNightOpen(oh) || text.contains("đêm") || text.contains("khuya") || text.contains("24/7") || text.contains("24h");
        }
        if (StringUtils.hasText(oh) && oh.contains("-")) {
            try {
                String[] parts = oh.split("-");
                int openHour = Integer.parseInt(parts[0].trim().split(":")[0].trim());
                int closeHour = Integer.parseInt(parts[1].trim().split(":")[0].trim());
                boolean crossesMidnight = closeHour < openHour;
                int effectiveClose = crossesMidnight ? closeHour + 24 : closeHour;
                switch (normalized) {
                    case "MORNING":
                        return openHour <= 10 && effectiveClose >= 7;
                    case "NOON":
                    case "LUNCH":
                        return openHour <= 13 && effectiveClose >= 11;
                    case "EVENING":
                        return openHour <= 21 && effectiveClose >= 18;
                    default:
                        return true;
                }
            } catch (Exception ignored) {
                // fallback below
            }
        }
        if ("MORNING".equals(normalized)) {
            return text.contains("sáng") || text.contains("bánh mì") || text.contains("xôi") || text.contains("phở") || text.contains("bún") || text.contains("cháo");
        }
        return true;
    }

    private boolean matchesMealNeed(Restaurant r, String mealNeed) {
        if (!StringUtils.hasText(mealNeed)) return true;
        String text = buildPlaceSearchBlob(r);
        String t = Objects.toString(r.getType(), "").toUpperCase(Locale.ROOT);
        switch (mealNeed.toUpperCase(Locale.ROOT)) {
            case "FILLING":
                return "RESTAURANT".equals(t) || "CANTEEN".equals(t)
                        || text.contains("cơm") || text.contains("bún") || text.contains("phở")
                        || text.contains("mì") || text.contains("lẩu") || text.contains("nướng")
                        || text.contains("xôi") || text.contains("cháo") || text.contains("buffet");
            case "SNACK":
                return "STREET_FOOD".equals(t) || "FAST_FOOD".equals(t) || "BAKERY".equals(t)
                        || text.contains("ăn vặt") || text.contains("vỉa hè") || text.contains("bánh mì")
                        || text.contains("chè") || text.contains("gà rán") || text.contains("xiên")
                        || text.contains("nem") || text.contains("bánh tráng") || text.contains("kem");
            case "DRINK":
                return "CAFE".equals(t)
                        || text.contains("trà sữa") || text.contains("cà phê") || text.contains("cafe")
                        || text.contains("coffee") || text.contains("đồ uống") || text.contains("nước ép")
                        || text.contains("sinh tố") || text.contains("trà chanh") || text.contains("matcha");
            default:
                return true;
        }
    }

    private boolean matchesGroupSize(Restaurant r, String groupSize) {
        if (!StringUtils.hasText(groupSize)) return true;
        String text = buildPlaceSearchBlob(r);
        String t = Objects.toString(r.getType(), "").toUpperCase(Locale.ROOT);
        switch (groupSize.toUpperCase(Locale.ROOT)) {
            case "SOLO":
                return "CANTEEN".equals(t) || "FAST_FOOD".equals(t) || "STREET_FOOD".equals(t) || "CAFE".equals(t)
                        || text.contains("cơm") || text.contains("bún") || text.contains("phở")
                        || text.contains("bánh mì") || text.contains("xôi") || text.contains("một mình")
                        || text.contains("nhanh") || r.isStudyFriendly();
            case "COUPLE":
                return "CAFE".equals(t) || "RESTAURANT".equals(t) || "BAKERY".equals(t)
                        || text.contains("trà sữa") || text.contains("cà phê") || text.contains("cafe")
                        || text.contains("lẩu") || text.contains("nướng") || text.contains("hẹn hò")
                        || text.contains("view") || text.contains("chill");
            case "GROUP":
                return r.isGroupFriendly()
                        || text.contains("lẩu") || text.contains("nướng") || text.contains("nhóm")
                        || text.contains("bbq") || text.contains("buffet") || text.contains("rộng")
                        || text.contains("bàn lớn") || text.contains("gà rán") || text.contains("pizza");
            default:
                return true;
        }
    }

    private boolean matchesAmenities(Restaurant r, Set<String> amenities) {
        if (amenities == null || amenities.isEmpty()) return true;
        String text = (Objects.toString(r.getAmenities(), "") + " "
                + Objects.toString(r.getBestForTags(), "") + " "
                + Objects.toString(r.getDescription(), "")).toLowerCase(Locale.ROOT);
        for (String raw : amenities) {
            String token = raw.trim().toUpperCase(Locale.ROOT);
            boolean matched;
            switch (token) {
                case "WIFI":
                case "WI-FI":
                    matched = text.contains("wi-fi") || text.contains("wifi") || r.isStudyFriendly();
                    break;
                case "AC":
                case "AIR_CONDITIONING":
                case "ĐIỀU HÒA":
                case "MÁY LẠNH":
                    matched = text.contains("điều hòa") || text.contains("máy lạnh") || text.contains("air_conditioning") || text.contains("ac");
                    break;
                case "SEATING":
                case "CÓ CHỖ NGỒI":
                    matched = !"MOBILE_CART".equalsIgnoreCase(r.getSpotType())
                            || text.contains("chỗ ngồi") || text.contains("bàn") || text.contains("rộng");
                    break;
                case "STUDY":
                case "HỌC BÀI":
                    matched = r.isStudyFriendly() || "CAFE".equalsIgnoreCase(r.getType())
                            || text.contains("học bài") || text.contains("ổ cắm") || text.contains("yên tĩnh") || text.contains("deadline");
                    break;
                case "PARKING":
                case "CHỖ ĐẬU XE":
                case "GỬI XE":
                    matched = text.contains("đậu xe") || text.contains("đỗ xe") || text.contains("gửi xe") || text.contains("parking");
                    break;
                case "QR":
                case "THANH TOÁN QR":
                    matched = text.contains("qr") || text.contains("chuyển khoản") || text.contains("thẻ") || text.contains("momo");
                    break;
                default:
                    matched = text.contains(raw.trim().toLowerCase(Locale.ROOT));
                    break;
            }
            if (!matched) return false;
        }
        return true;
    }

    private boolean matchesStudentPreset(Restaurant r, String preset) {
        if (preset == null) return true;
        String text = buildPlaceSearchBlob(r);
        switch (preset) {
            case "LATE_NIGHT":
                return matchesTimeSlot(r, "LATE_NIGHT");
            case "GROUP_BILL":
                return matchesGroupSize(r, "GROUP");
            case "STUDY_DEADLINE":
                return r.isStudyFriendly() || "CAFE".equalsIgnoreCase(r.getType())
                        || text.contains("wifi") || text.contains("wi-fi") || text.contains("học bài") || text.contains("ổ cắm");
            case "QUICK_BITE":
                return "FAST_FOOD".equalsIgnoreCase(r.getType())
                        || "STREET_FOOD".equalsIgnoreCase(r.getType())
                        || "CANTEEN".equalsIgnoreCase(r.getType())
                        || text.contains("bánh mì") || text.contains("xôi") || text.contains("cơm")
                        || text.contains("nhanh") || text.contains("mang đi");
            default:
                return true;
        }
    }

    private boolean isLateNightOpen(String openingHours) {
        if (!StringUtils.hasText(openingHours) || !openingHours.contains("-")) return false;
        try {
            String closePart = openingHours.split("-")[1].trim().split(":")[0].trim();
            int closeHour = Integer.parseInt(closePart);
            return closeHour >= 22 || closeHour <= 4;
        } catch (Exception e) {
            return false;
        }
    }

    // ==========================================
    // API 5: GET /api/v1/restaurants/categories
    // ==========================================
    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories() {
        return categoryRepository.findByActiveTrueOrderBySortOrderAsc().stream()
                .map(c -> new CategoryResponse(
                        c.getCategoryId(),
                        c.getName(),
                        c.getIcon(),
                        c.getSortOrder()
                ))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RestaurantSummaryResponse getRandomRecommendation(
            Double latitude, Double longitude, BigDecimal maxPrice, String universityId, Boolean openNow, String type
    ) {
        List<Restaurant> pool;
        if (latitude != null && longitude != null) {
            pool = restaurantRepository.findNearbyRestaurants(
                    BigDecimal.valueOf(latitude), BigDecimal.valueOf(longitude), 5.0
            );
        } else {
            pool = restaurantRepository.searchRestaurants(
                    null, type, null, maxPrice, null, universityId, null, PageRequest.of(0, 50)
            ).getContent();
        }

        Map<String, BigDecimal> minMenuPriceByPlace = Collections.emptyMap();
        if (maxPrice != null && !pool.isEmpty()) {
            List<String> poolIds = pool.stream()
                    .map(Restaurant::getPlaceId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            if (!poolIds.isEmpty()) {
                Map<String, BigDecimal> priceMap = new HashMap<>();
                for (Object[] row : menuItemRepository.findPriceRangeByPlaceIds(poolIds)) {
                    if (row != null && row.length >= 2 && row[0] != null && row[1] != null) {
                        BigDecimal minP = row[1] instanceof BigDecimal
                                ? (BigDecimal) row[1]
                                : new BigDecimal(row[1].toString());
                        priceMap.put(String.valueOf(row[0]), minP);
                    }
                }
                minMenuPriceByPlace = priceMap;
            }
        }

        final Map<String, BigDecimal> resolvedMinPrices = minMenuPriceByPlace;
        List<Restaurant> filtered = pool.stream()
                .filter(r -> type == null || type.isBlank() || type.equalsIgnoreCase(r.getType()))
                .filter(r -> universityId == null || universityId.isBlank()
                        || (r.getUniversity() != null && universityId.equalsIgnoreCase(r.getUniversity().getId())))
                .filter(r -> {
                    if (maxPrice == null) return true;
                    BigDecimal menuMin = resolvedMinPrices.get(r.getPlaceId());
                    if (menuMin != null) {
                        return menuMin.compareTo(maxPrice) <= 0;
                    }
                    return r.getMinPrice() != null
                            && r.getMinPrice().compareTo(BigDecimal.ZERO) > 0
                            && r.getMinPrice().compareTo(maxPrice) <= 0;
                })
                .filter(r -> !Boolean.TRUE.equals(openNow) || isCurrentlyOpen(r.getOpeningHours()))
                .collect(Collectors.toList());

        if (filtered.isEmpty() && !pool.isEmpty()) {
            filtered = pool;
        }
        if (filtered.isEmpty()) {
            throw new AppException(ErrorCode.RESTAURANT_NOT_FOUND);
        }

        Restaurant picked = filtered.get(new Random().nextInt(filtered.size()));
        BigDecimal latDec = latitude != null ? BigDecimal.valueOf(latitude) : null;
        BigDecimal lngDec = longitude != null ? BigDecimal.valueOf(longitude) : null;
        RestaurantSummaryResponse response = toSummaryResponse(picked, latDec, lngDec);
        attachPlaceMeta(List.of(response));
        return response;
    }

    // ==========================================
    // API 6: GET /api/v1/restaurants/trending
    // ==========================================
    @Transactional(readOnly = true)
    public List<RestaurantSummaryResponse> getTrendingRestaurants(int limit) {
        int maxLimit = Math.min(Math.max(limit, 1), 20);
        List<RestaurantSummaryResponse> list = restaurantRepository
                .findTop10ByActiveTrueAndVerificationStatusOrderByRatingDescTotalReviewsDesc("APPROVED")
                .stream()
                .limit(maxLimit)
                .map(r -> toSummaryResponse(r, null, null))
                .collect(Collectors.toList());
        attachPlaceMeta(list);
        return list;
    }

    // ==========================================
    // API 7: GET /api/v1/restaurants/weather-recommend
    // ==========================================
    @Transactional(readOnly = true)
    public WeatherRecommendationResponse getWeatherRecommendations(double latitude, double longitude, int limit) {
        WeatherData weather = weatherClient.getCurrentWeatherData(latitude, longitude);

        // Phân loại FoodProfile
        String profile;
        String message;
        int currentHour = LocalTime.now().getHour();

        boolean isRainy = weather.getCondition() != null &&
                (weather.getCondition().equalsIgnoreCase("Rain") ||
                 weather.getCondition().equalsIgnoreCase("Drizzle") ||
                 weather.getCondition().equalsIgnoreCase("Thunderstorm"));

        if (currentHour >= 6 && currentHour < 9) {
            profile = "MORNING";
            message = "Chào buổi sáng! Nạp năng lượng ngày mới với phở, xôi hoặc bánh mì thơm ngon nhé! ☕";
        } else if (isRainy || weather.getTemperature() < 17.0f || (weather.getTemperature() < 20.0f && weather.getHumidity() > 90)) {
            profile = "COLD_OR_WET";
            message = "Hôm nay trời mưa lạnh " + weather.getTemperature() + "°C, làm bát lẩu hoặc bún bò nóng hổi thôi bạn ơi! 🍲";
        } else if (weather.getTemperature() >= 29.0f) {
            profile = "HOT";
            message = "Trời nắng nóng " + weather.getTemperature() + "°C, giải nhiệt ngay với trà sữa mát lạnh hoặc kem chè nhé! 🥤";
        } else {
            profile = "NEUTRAL";
            message = "Thời tiết hôm nay rất đẹp, cùng bạn bè thưởng thức những món ngon sinh viên gần bạn nhé! 🍱";
        }

        // Lấy danh sách quán gần đây để chọn món
        List<Restaurant> nearby = restaurantRepository.findNearbyRestaurants(
                BigDecimal.valueOf(latitude), BigDecimal.valueOf(longitude), 5.0
        );

        List<WeatherRecommendationResponse.WeatherSuggestionItem> suggestions = new ArrayList<>();
        int count = Math.min(limit > 0 ? limit : 6, 12);

        for (Restaurant r : nearby) {
            if (suggestions.size() >= count) break;
            List<MenuItem> items = menuItemRepository.findByRestaurantPlaceIdAndAvailableTrue(r.getPlaceId());
            for (MenuItem item : items) {
                if (suggestions.size() >= count) break;
                double dist = calculateDistanceKm(latitude, longitude, r.getLatitude().doubleValue(), r.getLongitude().doubleValue());
                suggestions.add(WeatherRecommendationResponse.WeatherSuggestionItem.builder()
                        .itemId(item.getItemId())
                        .itemName(item.getName())
                        .price(item.getPrice())
                        .photoUrl(item.getPhotoUrl())
                        .placeId(r.getPlaceId())
                        .restaurantName(r.getName())
                        .distanceKm(Math.round(dist * 100.0) / 100.0)
                        .build());
            }
        }

        return WeatherRecommendationResponse.builder()
                .weather(WeatherRecommendationResponse.WeatherInfo.builder()
                        .temperature(weather.getTemperature())
                        .humidity(weather.getHumidity())
                        .condition(weather.getCondition())
                        .description(weather.getDescription())
                        .cityName(weather.getCityName())
                        .build())
                .profile(profile)
                .recommendationMessage(message)
                .suggestions(suggestions)
                .build();
    }

    // ==========================================
    // API 8: POST /api/v1/restaurants/suggest
    // ==========================================
    @Transactional
    public Map<String, Object> suggestRestaurant(String userId, RestaurantSuggestRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (user.getStatus() == com.pandafood.common.UserStatus.BANNED) {
            throw new AppException(ErrorCode.ACCOUNT_BANNED);
        }

        String photosJson = null;
        if (request.getPhotoUrl() != null && !request.getPhotoUrl().isBlank()) {
            try {
                photosJson = objectMapper.writeValueAsString(List.of(request.getPhotoUrl().trim()));
            } catch (Exception ignored) {}
        }

        String placeId = UUID.randomUUID().toString();
        Restaurant restaurant = Restaurant.builder()
                .placeId(placeId)
                .name(request.getName().trim())
                .address(request.getAddress().trim())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .minPrice(request.getEstimatedPrice() != null ? request.getEstimatedPrice() : BigDecimal.ZERO)
                .maxPrice(request.getEstimatedPrice() != null ? request.getEstimatedPrice() : BigDecimal.ZERO)
                .photos(photosJson)
                .description(request.getNotes())
                .suggestedBy(user)
                .active(false)
                .verificationStatus("PENDING")
                .source("SUGGESTION")
                .build();

        restaurantRepository.save(restaurant);

        if (request.getPhotoUrl() != null && !request.getPhotoUrl().isBlank()) {
            PlaceContribution pc = PlaceContribution.builder()
                    .contributionId(UUID.randomUUID().toString())
                    .restaurant(restaurant)
                    .user(user)
                    .imageUrl(request.getPhotoUrl())
                    .caption("Ảnh đề xuất: " + request.getName())
                    .status("PENDING")
                    .build();
            placeContributionRepository.save(pc);
        }

        // Tích điểm thưởng cho sinh viên & ghi lịch sử giao dịch điểm
        studentProfileService.awardPoints(
                userId,
                20,
                "PLACE_SUGGESTED",
                "Đề xuất quán mới: " + restaurant.getName(),
                placeId
        );

        Map<String, Object> result = new HashMap<>();
        result.put("suggestionId", placeId);
        result.put("status", "PENDING");
        result.put("rewardPointsAdded", 20);
        return result;
    }

    // ==========================================
    // API 9: POST /api/v1/restaurants/{id}/favorite
    // ==========================================
    @Transactional
    public Map<String, Object> addFavorite(String userId, String placeId) {
        if (!restaurantRepository.existsById(placeId)) {
            throw new AppException(ErrorCode.PLACE_NOT_FOUND);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (favoriteRepository.existsByUserUserIdAndTargetIdAndTargetType(userId, placeId, "PLACE")) {
            throw new AppException(ErrorCode.ALREADY_FAVORITED);
        }

        Favorite favorite = Favorite.builder()
                .favoriteId(UUID.randomUUID().toString())
                .user(user)
                .targetId(placeId)
                .targetType("PLACE")
                .build();

        favoriteRepository.save(favorite);
        restaurantRepository.adjustFavoriteCount(placeId, 1);

        Map<String, Object> res = new HashMap<>();
        res.put("placeId", placeId);
        res.put("isFavorited", true);
        return res;
    }

    // ==========================================
    // API 10: DELETE /api/v1/restaurants/{id}/favorite
    // ==========================================
    @Transactional
    public Map<String, Object> removeFavorite(String userId, String placeId) {
        if (!restaurantRepository.existsById(placeId)) {
            throw new AppException(ErrorCode.PLACE_NOT_FOUND);
        }

        Favorite favorite = favoriteRepository
                .findByUserUserIdAndTargetIdAndTargetType(userId, placeId, "PLACE")
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FAVORITED));

        favoriteRepository.delete(favorite);
        restaurantRepository.adjustFavoriteCount(placeId, -1);

        Map<String, Object> res = new HashMap<>();
        res.put("placeId", placeId);
        res.put("isFavorited", false);
        return res;
    }

    // ==========================================
    // API 11: GET /api/v1/restaurants/favorites
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<RestaurantSummaryResponse> getFavoriteRestaurants(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Favorite> favPage = favoriteRepository
                .findByUserUserIdAndTargetTypeOrderByCreatedAtDesc(userId, "PLACE", pageable);

        List<String> placeIds = favPage.getContent().stream()
                .map(Favorite::getTargetId)
                .collect(Collectors.toList());

        if (placeIds.isEmpty()) {
            return PageResponse.<RestaurantSummaryResponse>builder()
                    .content(Collections.emptyList())
                    .page(page)
                    .size(size)
                    .totalElements(0)
                    .totalPages(0)
                    .last(true)
                    .build();
        }

        List<Restaurant> restaurants = restaurantRepository.findAllById(placeIds).stream()
                .filter(r -> r.isActive() && "APPROVED".equalsIgnoreCase(r.getVerificationStatus()))
                .collect(Collectors.toList());

        List<RestaurantSummaryResponse> summaries = restaurants.stream()
                .map(r -> toSummaryResponse(r, null, null))
                .collect(Collectors.toList());
        attachPlaceMeta(summaries);

        return PageResponse.<RestaurantSummaryResponse>builder()
                .content(summaries)
                .page(page)
                .size(size)
                .totalElements(favPage.getTotalElements())
                .totalPages(favPage.getTotalPages())
                .last(favPage.isLast())
                .build();
    }

    // ==========================================
    // API 12: POST /api/v1/restaurants/{id}/report
    // ==========================================
    @Transactional
    public Map<String, Object> reportRestaurant(String userId, String placeId, RestaurantReportRequest request) {
        if (!restaurantRepository.existsById(placeId)) {
            throw new AppException(ErrorCode.PLACE_NOT_FOUND);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String evidenceJson = null;
        if (request.getEvidenceImages() != null && !request.getEvidenceImages().isEmpty()) {
            try {
                evidenceJson = objectMapper.writeValueAsString(request.getEvidenceImages());
            } catch (Exception ignored) {}
        }

        Report report = Report.builder()
                .targetType("PLACE")
                .targetId(placeId)
                .reporter(user)
                .reportType(request.getReportType())
                .description(request.getDescription())
                .evidenceImages(evidenceJson)
                .status("PENDING")
                .build();

        Report saved = reportRepository.save(report);

        Map<String, Object> res = new HashMap<>();
        res.put("reportId", saved.getReportId());
        res.put("status", "PENDING");
        return res;
    }

    // ==========================================
    // API 13: PUT /api/v1/restaurants/{id}
    // ==========================================
    @Transactional
    public RestaurantResponse updateRestaurant(String userId, String placeId, RestaurantUpdateRequest request) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.PLACE_NOT_FOUND));

        User user = userRepository.findById(userId).orElse(null);
        boolean isAdmin = user != null && user.getRole() == com.pandafood.common.Role.ADMIN;
        if (!isAdmin && (restaurant.getOwner() == null || !userId.equals(restaurant.getOwner().getUserId()))) {
            throw new AppException(ErrorCode.NOT_PLACE_OWNER);
        }

        if (request.getPhoneNumber() != null) restaurant.setPhone(request.getPhoneNumber().trim());
        if (request.getOpeningHours() != null) restaurant.setOpeningHours(request.getOpeningHours().trim());
        if (request.getDescription() != null) restaurant.setDescription(request.getDescription().trim());
        if (request.getPriceMin() != null) restaurant.setMinPrice(request.getPriceMin());
        if (request.getPriceMax() != null) restaurant.setMaxPrice(request.getPriceMax());
        if (request.getGroupFriendly() != null) restaurant.setGroupFriendly(request.getGroupFriendly());
        if (request.getStudyFriendly() != null) restaurant.setStudyFriendly(request.getStudyFriendly());

        if (request.getAmenities() != null) {
            try {
                restaurant.setAmenities(objectMapper.writeValueAsString(request.getAmenities()));
            } catch (Exception ignored) {}
        }

        if (request.getPhotos() != null) {
            try {
                restaurant.setPhotos(objectMapper.writeValueAsString(request.getPhotos()));
            } catch (Exception ignored) {}
        }

        Restaurant updated = restaurantRepository.save(restaurant);
        return toRestaurantResponse(updated);
    }

    @Transactional
    public List<String> updateRestaurantBanners(String userId, String placeId, List<String> banners) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.PLACE_NOT_FOUND));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        boolean isOwner = restaurant.getOwner() != null && restaurant.getOwner().getUserId().equals(userId);
        boolean isAdmin = user.getRole() != null && "ADMIN".equalsIgnoreCase(user.getRole().name());

        if (!isOwner && !isAdmin) {
            throw new AppException(ErrorCode.FORBIDDEN_NOT_OWNER);
        }

        List<String> list = banners != null 
                ? banners.stream().filter(org.springframework.util.StringUtils::hasText).limit(6).collect(Collectors.toList()) 
                : new ArrayList<>();
        try {
            restaurant.setPhotos(objectMapper.writeValueAsString(list));
        } catch (Exception e) {
            log.error("Lỗi parse banner json", e);
        }
        restaurantRepository.save(restaurant);
        return list;
    }

    // ==========================================
    // API 15: GET/PUT /api/v1/restaurants/{id}/categories
    // ==========================================
    @Transactional(readOnly = true)
    public Map<String, Object> getRestaurantCategories(String placeId) {
        if (!restaurantRepository.existsById(placeId)) {
            throw new AppException(ErrorCode.PLACE_NOT_FOUND);
        }
        List<Category> cats = sortedCategoriesForPlace(placeId);
        Map<String, Object> res = new HashMap<>();
        res.put("placeId", placeId);
        res.put("categoryIds", cats.stream().map(Category::getCategoryId).collect(Collectors.toList()));
        res.put("categoryNames", cats.stream().map(Category::getName).collect(Collectors.toList()));
        return res;
    }

    @Transactional
    public Map<String, Object> updateRestaurantCategories(String userId, String placeId, List<String> categoryIds) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.PLACE_NOT_FOUND));

        User user = userRepository.findById(userId).orElse(null);
        boolean isAdmin = user != null && user.getRole() == com.pandafood.common.Role.ADMIN;
        if (!isAdmin && (restaurant.getOwner() == null || !userId.equals(restaurant.getOwner().getUserId()))) {
            throw new AppException(ErrorCode.NOT_PLACE_OWNER);
        }

        List<String> ids = categoryIds != null
                ? categoryIds.stream().filter(StringUtils::hasText).distinct().collect(Collectors.toList())
                : Collections.emptyList();

        Map<String, Category> cats = ids.isEmpty()
                ? Collections.emptyMap()
                : categoryRepository.findAllById(ids).stream()
                        .collect(Collectors.toMap(Category::getCategoryId, c -> c, (a, b) -> a));
        if (cats.size() != ids.size()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Một số danh mục không tồn tại.");
        }

        placeCategoryRepository.deleteByPlaceId(placeId);
        placeCategoryRepository.saveAll(ids.stream()
                .map(cid -> PlaceCategory.builder().placeId(placeId).categoryId(cid).build())
                .collect(Collectors.toList()));

        List<Category> sorted = ids.stream()
                .map(cats::get)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(c -> c.getSortOrder() != null ? c.getSortOrder() : Integer.MAX_VALUE))
                .collect(Collectors.toList());

        Map<String, Object> res = new HashMap<>();
        res.put("placeId", placeId);
        res.put("categoryIds", sorted.stream().map(Category::getCategoryId).collect(Collectors.toList()));
        res.put("categoryNames", sorted.stream().map(Category::getName).collect(Collectors.toList()));
        return res;
    }

    // ==========================================
    // API 16: PUT /api/v1/restaurants/{id}/tags
    // ==========================================
    @Transactional
    public Map<String, Object> updateRestaurantTags(String userId, String placeId, List<String> tagIds) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.PLACE_NOT_FOUND));

        User user = userRepository.findById(userId).orElse(null);
        boolean isAdmin = user != null && user.getRole() == com.pandafood.common.Role.ADMIN;
        if (!isAdmin && (restaurant.getOwner() == null || !userId.equals(restaurant.getOwner().getUserId()))) {
            throw new AppException(ErrorCode.NOT_PLACE_OWNER);
        }

        List<String> ids = tagIds != null
                ? tagIds.stream().filter(StringUtils::hasText).distinct().collect(Collectors.toList())
                : Collections.emptyList();

        Map<String, FoodTag> tags = ids.isEmpty()
                ? Collections.emptyMap()
                : foodTagRepository.findAllById(ids).stream()
                        .filter(FoodTag::isActive)
                        .collect(Collectors.toMap(FoodTag::getTagId, t -> t, (a, b) -> a));
        if (tags.size() != ids.size()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Một số nhãn không tồn tại hoặc đã ngừng hoạt động.");
        }

        placeTagRepository.deleteByPlaceId(placeId);
        placeTagRepository.saveAll(ids.stream()
                .map(tid -> PlaceTag.builder().placeId(placeId).tagId(tid).voteCount(1).build())
                .collect(Collectors.toList()));

        List<FoodTag> sorted = ids.stream()
                .map(tags::get)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(t -> t.getSortOrder() != null ? t.getSortOrder() : Integer.MAX_VALUE))
                .collect(Collectors.toList());

        Map<String, Object> res = new HashMap<>();
        res.put("placeId", placeId);
        res.put("tags", sorted.stream()
                .map(t -> PlaceTagSummary.builder()
                        .tagId(t.getTagId())
                        .name(t.getName())
                        .groupType(t.getGroupType())
                        .build())
                .collect(Collectors.toList()));
        return res;
    }

    // ==========================================
    // API 17: POST /api/v1/restaurants/street-food (Ghim nhanh quán vỉa hè / xe đẩy theo giờ)
    // ==========================================
    @Transactional
    public RestaurantSummaryResponse pinStreetFoodSpot(String userId, Map<String, Object> body) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String name = body.get("name") != null ? String.valueOf(body.get("name")).trim() : "";
        if (!StringUtils.hasText(name)) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Vui lòng nhập tên quán vỉa hè hoặc tên xe đẩy.");
        }

        BigDecimal lat = parseBigDecimal(body.get("latitude"));
        BigDecimal lng = parseBigDecimal(body.get("longitude"));
        if (lat == null || lng == null) {
            throw new AppException(ErrorCode.INVALID_COORDINATES);
        }

        String rawSpotType = body.get("spotType") != null ? String.valueOf(body.get("spotType")).trim().toUpperCase(Locale.ROOT) : "STREET_STALL";
        String spotType = "MOBILE_CART".equals(rawSpotType) ? "MOBILE_CART" : "STREET_STALL";

        String landmarkHint = body.get("landmarkHint") != null ? String.valueOf(body.get("landmarkHint")).trim() : null;
        String address = body.get("address") != null ? String.valueOf(body.get("address")).trim() : "";
        if (!StringUtils.hasText(address)) {
            address = StringUtils.hasText(landmarkHint) ? landmarkHint : "Khu vực sinh viên";
        }

        List<String> validSlots = extractTimeSlotsFromBody(body.get("timeSlots"));
        if (validSlots.isEmpty()) {
            validSlots = List.of("AFTERNOON", "EVENING");
        }
        String timeSlotsCsv = String.join(",", validSlots);

        String openingHours = body.get("openingHours") != null ? String.valueOf(body.get("openingHours")).trim() : "";
        if (!StringUtils.hasText(openingHours)) {
            openingHours = deriveOpeningHoursFromSlots(validSlots);
        }

        BigDecimal minPrice = parseBigDecimal(body.get("minPrice"));
        BigDecimal maxPrice = parseBigDecimal(body.get("maxPrice"));
        if (minPrice == null || minPrice.compareTo(BigDecimal.ZERO) <= 0) {
            minPrice = BigDecimal.valueOf(15000);
        }
        if (maxPrice == null || maxPrice.compareTo(minPrice) < 0) {
            maxPrice = minPrice.add(BigDecimal.valueOf(15000));
        }
        BigDecimal avgPrice = minPrice.add(maxPrice).divide(BigDecimal.valueOf(2), 0, RoundingMode.HALF_UP);

        String cuisine = body.get("cuisine") != null ? String.valueOf(body.get("cuisine")).trim() : "Ăn vặt vỉa hè";
        if (!StringUtils.hasText(cuisine)) {
            cuisine = "Ăn vặt vỉa hè";
        }
        if (cuisine.length() > 250) {
            cuisine = cuisine.substring(0, 250);
        }
        String description = body.get("description") != null ? String.valueOf(body.get("description")).trim() : null;
        String photoUrl = body.get("photoUrl") != null ? String.valueOf(body.get("photoUrl")).trim() : null;

        University university = null;
        if (body.get("universityId") != null && StringUtils.hasText(String.valueOf(body.get("universityId")))) {
            university = universityRepository.findById(String.valueOf(body.get("universityId")).trim()).orElse(null);
        }
        if (university == null) {
            university = findNearestUniversity(lat.doubleValue(), lng.doubleValue(), 3.0);
        }

        String placeId = "street_" + UUID.randomUUID().toString().substring(0, 8);
        String photosJson = null;
        if (StringUtils.hasText(photoUrl)) {
            try {
                photosJson = objectMapper.writeValueAsString(List.of(photoUrl));
            } catch (Exception ignored) {}
        }

        String reporterName = StringUtils.hasText(user.getFullName()) ? user.getFullName() : user.getUsername();

        Restaurant spot = Restaurant.builder()
                .placeId(placeId)
                .name(name)
                .address(address)
                .city("Hà Nội")
                .latitude(lat)
                .longitude(lng)
                .openingHours(openingHours)
                .type("STREET_FOOD")
                .spotType(spotType)
                .landmarkHint(landmarkHint)
                .timeSlots(timeSlotsCsv)
                .liveStatus("SELLING_NOW")
                .liveStatusUpdatedAt(Instant.now())
                .liveStatusReporterName(reporterName)
                .cuisine(cuisine)
                .description(description)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .avgPricePerPerson(avgPrice)
                .coverUrl(StringUtils.hasText(photoUrl) ? photoUrl : null)
                .avatarUrl(StringUtils.hasText(photoUrl) ? photoUrl : null)
                .photos(photosJson)
                .university(university)
                .suggestedBy(user)
                .source("SUGGESTION")
                .verificationStatus("PENDING")
                .active(false)
                .rating(BigDecimal.ZERO)
                .totalReviews(0)
                .build();

        Restaurant saved = restaurantRepository.save(spot);
        return toSummaryResponse(saved, lat, lng);
    }

    // ==========================================
    // API 18: POST /api/v1/restaurants/{id}/live-status (Báo tình trạng bán hàng trực tiếp kiểu Waze)
    // ==========================================
    @Transactional
    public Map<String, Object> reportLiveStatus(String userId, String placeId, String status) {
        String normalized = status != null ? status.trim().toUpperCase(Locale.ROOT) : "";
        if (!Set.of("SELLING_NOW", "SOLD_OUT", "CLOSED_TODAY").contains(normalized)) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Trạng thái không hợp lệ (chỉ chấp nhận SELLING_NOW, SOLD_OUT, CLOSED_TODAY).");
        }

        if (placeId != null && placeId.startsWith("osm_")) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Quán từ bản đồ OpenStreetMap chưa nằm trong cộng đồng sinh viên. Hãy ghim quán vỉa hè hoặc chọn quán sinh viên để cập nhật trạng thái!");
        }

        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.PLACE_NOT_FOUND));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String reporterName = StringUtils.hasText(user.getFullName()) ? user.getFullName() : user.getUsername();
        Instant now = Instant.now();

        restaurant.setLiveStatus(normalized);
        restaurant.setLiveStatusUpdatedAt(now);
        restaurant.setLiveStatusReporterName(reporterName);
        restaurantRepository.save(restaurant);

        try {
            studentProfileService.awardPoints(
                    userId,
                    3,
                    "LIVE_STATUS_REPORT",
                    "Báo trạng thái quán: " + restaurant.getName(),
                    placeId
            );
        } catch (Exception e) {
            log.warn("Could not award live status points for user {}: {}", userId, e.getMessage());
        }

        Map<String, Object> res = new HashMap<>();
        res.put("placeId", placeId);
        res.put("liveStatus", normalized);
        res.put("liveStatusUpdatedAt", now);
        res.put("liveStatusReporterName", reporterName);
        res.put("isOpenNow", isEffectivelyOpen(restaurant));
        res.put("rewardPointsAdded", 3);
        return res;
    }

    @PostConstruct
    public void seedSampleStreetFoodSpots() {
        try {
            boolean hasStreetSpots = restaurantRepository.findAll().stream()
                    .anyMatch(r -> "STREET_STALL".equalsIgnoreCase(r.getSpotType())
                            || "MOBILE_CART".equalsIgnoreCase(r.getSpotType()));
            if (hasStreetSpots) {
                return;
            }

            University utc = findNearestUniversity(21.0282, 105.8034, 5.0);
            Instant now = Instant.now();

            List<Restaurant> samples = List.of(
                    Restaurant.builder()
                            .placeId("street_utc_xoi_01")
                            .name("Xe Xôi Mặn Cô Hoa")
                            .address("Số 3 Cầu Giấy, Láng Thượng, Đống Đa, Hà Nội")
                            .district("Đống Đa")
                            .city("Hà Nội")
                            .latitude(new BigDecimal("21.0286"))
                            .longitude(new BigDecimal("105.8031"))
                            .openingHours("06:00 - 10:00")
                            .type("STREET_FOOD")
                            .spotType("MOBILE_CART")
                            .landmarkHint("Trước cổng phụ UTC, cạnh cây ATM BIDV")
                            .timeSlots("MORNING")
                            .liveStatus("SELLING_NOW")
                            .liveStatusUpdatedAt(now)
                            .liveStatusReporterName("SV Minh Anh")
                            .cuisine("Xôi sáng - Bánh mì")
                            .description("Xôi xéo, xôi thịt kho trứng nóng hổi siêu đầy đặn cho sinh viên đi học sáng.")
                            .minPrice(new BigDecimal("15000"))
                            .maxPrice(new BigDecimal("25000"))
                            .avgPricePerPerson(new BigDecimal("20000"))
                            .rating(new BigDecimal("4.8"))
                            .totalReviews(18)
                            .university(utc)
                            .source("STUDENT_STREET_PIN")
                            .verificationStatus("APPROVED")
                            .active(true)
                            .build(),
                    Restaurant.builder()
                            .placeId("street_utc_banhtrang_02")
                            .name("Bánh Tráng Trộn & Trứng Cút Nướng Chùa Láng")
                            .address("Ngõ 84 Chùa Láng, Đống Đa, Hà Nội")
                            .district("Đống Đa")
                            .city("Hà Nội")
                            .latitude(new BigDecimal("21.0258"))
                            .longitude(new BigDecimal("105.8054"))
                            .openingHours("14:30 - 21:30")
                            .type("STREET_FOOD")
                            .spotType("STREET_STALL")
                            .landmarkHint("Đầu ngõ 84 Chùa Láng, đối diện quán photocopy")
                            .timeSlots("AFTERNOON,EVENING")
                            .liveStatus("SELLING_NOW")
                            .liveStatusUpdatedAt(now)
                            .liveStatusReporterName("SV Quốc Bảo")
                            .cuisine("Ăn vặt vỉa hè")
                            .description("Combo bánh tráng trộn bò khô + trà tắc khổng lồ chuẩn gu sinh viên Ngoại Thương & Giao Thông.")
                            .minPrice(new BigDecimal("15000"))
                            .maxPrice(new BigDecimal("30000"))
                            .avgPricePerPerson(new BigDecimal("22000"))
                            .rating(new BigDecimal("4.7"))
                            .totalReviews(34)
                            .university(utc)
                            .source("STUDENT_STREET_PIN")
                            .verificationStatus("APPROVED")
                            .active(true)
                            .build(),
                    Restaurant.builder()
                            .placeId("street_utc_nemchua_03")
                            .name("Nem Chua Rán & Khoai Lắc Vỉa Hè Hồ Láng")
                            .address("Ven hồ Láng Thượng, Đống Đa, Hà Nội")
                            .district("Đống Đa")
                            .city("Hà Nội")
                            .latitude(new BigDecimal("21.0267"))
                            .longitude(new BigDecimal("105.8020"))
                            .openingHours("16:00 - 22:30")
                            .type("STREET_FOOD")
                            .spotType("STREET_STALL")
                            .landmarkHint("Bờ hồ Láng, ngay dưới gốc cây xà cừ lớn")
                            .timeSlots("AFTERNOON,EVENING")
                            .liveStatus("SELLING_NOW")
                            .liveStatusUpdatedAt(now)
                            .liveStatusReporterName("SV Thu Hà")
                            .cuisine("Đồ chiên - Trà chanh")
                            .description("Ngồi ghế nhựa mát mẻ ven hồ, tụ tập nhóm bạn cực hợp.")
                            .minPrice(new BigDecimal("20000"))
                            .maxPrice(new BigDecimal("45000"))
                            .avgPricePerPerson(new BigDecimal("30000"))
                            .rating(new BigDecimal("4.6"))
                            .totalReviews(27)
                            .groupFriendly(true)
                            .university(utc)
                            .source("STUDENT_STREET_PIN")
                            .verificationStatus("APPROVED")
                            .active(true)
                            .build(),
                    Restaurant.builder()
                            .placeId("street_utc_banhmi_dem_04")
                            .name("Xe Bánh Mì Dân Tổ & Sữa Đậu Đêm Cầu Giấy")
                            .address("Đường Láng giao Cầu Giấy, Đống Đa, Hà Nội")
                            .district("Đống Đa")
                            .city("Hà Nội")
                            .latitude(new BigDecimal("21.0294"))
                            .longitude(new BigDecimal("105.8018"))
                            .openingHours("20:00 - 02:00")
                            .type("STREET_FOOD")
                            .spotType("MOBILE_CART")
                            .landmarkHint("Gần chân cầu vượt Cầu Giấy, phía đầu đường Láng")
                            .timeSlots("EVENING,LATE_NIGHT")
                            .liveStatus("SELLING_NOW")
                            .liveStatusUpdatedAt(now)
                            .liveStatusReporterName("SV Hoàng Nam")
                            .cuisine("Ăn đêm sinh viên")
                            .description("Cứu đói cày deadline sau 22h với bánh mì chảo nóng hổi và sữa đậu nành 10k.")
                            .minPrice(new BigDecimal("15000"))
                            .maxPrice(new BigDecimal("35000"))
                            .avgPricePerPerson(new BigDecimal("25000"))
                            .rating(new BigDecimal("4.9"))
                            .totalReviews(41)
                            .university(utc)
                            .source("STUDENT_STREET_PIN")
                            .verificationStatus("APPROVED")
                            .active(true)
                            .build()
            );
            restaurantRepository.saveAll(samples);
            log.info("Seeded {} sample student street-food/mobile-cart spots.", samples.size());
        } catch (Exception e) {
            log.warn("Could not seed sample street-food spots: {}", e.getMessage());
        }
    }

    private BigDecimal parseBigDecimal(Object val) {
        if (val == null) return null;
        try {
            if (val instanceof BigDecimal bd) return bd;
            if (val instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
            String s = String.valueOf(val).trim();
            return s.isEmpty() ? null : new BigDecimal(s);
        } catch (Exception e) {
            return null;
        }
    }

    private List<String> extractTimeSlotsFromBody(Object raw) {
        Set<String> allowed = Set.of("MORNING", "LUNCH", "AFTERNOON", "EVENING", "LATE_NIGHT");
        List<String> result = new ArrayList<>();
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                if (item != null) {
                    String s = String.valueOf(item).trim().toUpperCase(Locale.ROOT);
                    if (allowed.contains(s) && !result.contains(s)) result.add(s);
                }
            }
        } else if (raw instanceof String str && StringUtils.hasText(str)) {
            for (String part : str.split(",")) {
                String s = part.trim().toUpperCase(Locale.ROOT);
                if (allowed.contains(s) && !result.contains(s)) result.add(s);
            }
        }
        return result;
    }

    private List<String> parseTimeSlots(String raw) {
        if (!StringUtils.hasText(raw)) return Collections.emptyList();
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(s -> s.toUpperCase(Locale.ROOT))
                .distinct()
                .collect(Collectors.toList());
    }

    private String deriveOpeningHoursFromSlots(List<String> slots) {
        if (slots == null || slots.isEmpty()) return "15:00 - 22:00";
        int start = 24;
        int end = 0;
        boolean crossesMidnight = false;
        for (String slot : slots) {
            switch (slot) {
                case "MORNING" -> { start = Math.min(start, 6); end = Math.max(end, 10); }
                case "LUNCH" -> { start = Math.min(start, 10); end = Math.max(end, 14); }
                case "AFTERNOON" -> { start = Math.min(start, 14); end = Math.max(end, 18); }
                case "EVENING" -> { start = Math.min(start, 18); end = Math.max(end, 22); }
                case "LATE_NIGHT" -> { start = Math.min(start, 22); crossesMidnight = true; }
            }
        }
        if (start == 24) start = 15;
        if (crossesMidnight) {
            return String.format("%02d:00 - 02:00", start);
        }
        if (end <= start) end = Math.min(23, start + 4);
        return String.format("%02d:00 - %02d:00", start, end);
    }

    private University findNearestUniversity(double lat, double lng, double maxKm) {
        University nearest = null;
        double bestDist = maxKm;
        for (University u : universityRepository.findAll()) {
            if (u.getLatitude() == null || u.getLongitude() == null) continue;
            double d = calculateDistanceKm(lat, lng, u.getLatitude().doubleValue(), u.getLongitude().doubleValue());
            if (d <= bestDist) {
                bestDist = d;
                nearest = u;
            }
        }
        return nearest;
    }

    private static class ReliableOpenResult {
        final boolean hasReliableHours;
        final Boolean isOpenNow;
        final String openStatus;
        final String openStatusLabel;

        ReliableOpenResult(boolean hasReliableHours, Boolean isOpenNow, String openStatus, String openStatusLabel) {
            this.hasReliableHours = hasReliableHours;
            this.isOpenNow = isOpenNow;
            this.openStatus = openStatus;
            this.openStatusLabel = openStatusLabel;
        }
    }

    /**
     * Trung thực hóa trạng thái mở cửa:
     * CHỈ kết luận "Đang mở" hoặc "Đã đóng cửa" khi có dữ liệu giờ hoạt động đáng tin cậy
     * (liveStatus cộng đồng còn hạn, 24/7, hoặc chuỗi giờ mở-đóng phân tích được rõ ràng).
     * Nếu quán chưa khai báo giờ rõ ràng, trả về UNKNOWN ("Chưa rõ giờ mở") thay vì tự giả định đang mở.
     */
    private ReliableOpenResult evaluateReliableOpenStatus(Restaurant r) {
        if (r == null) {
            return new ReliableOpenResult(false, null, "UNKNOWN", "Chưa rõ giờ mở");
        }
        return evaluateReliableOpenStatusFromStrings(r.getOpeningHours(), r.getEffectiveLiveStatus());
    }

    private ReliableOpenResult evaluateReliableOpenStatusFromStrings(String openingHours, String liveStatus) {
        if ("SELLING_NOW".equalsIgnoreCase(liveStatus)) {
            return new ReliableOpenResult(true, true, "OPEN", "Đang bán");
        }
        if ("SOLD_OUT".equalsIgnoreCase(liveStatus)) {
            return new ReliableOpenResult(true, false, "CLOSED", "Sắp hết hàng");
        }
        if ("CLOSED_TODAY".equalsIgnoreCase(liveStatus)) {
            return new ReliableOpenResult(true, false, "CLOSED", "Hôm nay nghỉ");
        }

        if (is24hHours(openingHours)) {
            return new ReliableOpenResult(true, true, "OPEN", "Mở 24/7");
        }

        String[] openClose = parseOpenClose(openingHours);
        if (openClose[0] != null && openClose[1] != null) {
            try {
                LocalTime start = LocalTime.parse(openClose[0], DateTimeFormatter.ofPattern("H:mm"));
                LocalTime end = LocalTime.parse(openClose[1], DateTimeFormatter.ofPattern("H:mm"));
                LocalTime now = LocalTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
                boolean open;
                if (start.equals(end)) {
                    open = true;
                } else if (start.isBefore(end)) {
                    open = !now.isBefore(start) && now.isBefore(end);
                } else {
                    // Mở qua đêm (vd: 20:00 - 02:00)
                    open = !now.isBefore(start) || now.isBefore(end);
                }
                return new ReliableOpenResult(
                        true,
                        open,
                        open ? "OPEN" : "CLOSED",
                        open ? "Đang mở" : "Đã đóng cửa"
                );
            } catch (Exception ignored) {
                // Fall through to UNKNOWN
            }
        }

        return new ReliableOpenResult(false, null, "UNKNOWN", "Chưa rõ giờ mở");
    }

    private boolean isEffectivelyOpen(Restaurant r) {
        return Boolean.TRUE.equals(evaluateReliableOpenStatus(r).isOpenNow);
    }

    private BigDecimal resolveEffectiveAveragePrice(BigDecimal avgPricePerPerson, BigDecimal priceMin, BigDecimal priceMax) {
        if (avgPricePerPerson != null && avgPricePerPerson.compareTo(BigDecimal.ZERO) > 0) {
            return avgPricePerPerson;
        }
        if (priceMin != null && priceMin.compareTo(BigDecimal.ZERO) > 0 && priceMax != null && priceMax.compareTo(BigDecimal.ZERO) > 0) {
            return priceMin.add(priceMax).divide(BigDecimal.valueOf(2), 0, RoundingMode.HALF_UP);
        }
        if (priceMin != null && priceMin.compareTo(BigDecimal.ZERO) > 0) {
            return priceMin;
        }
        if (priceMax != null && priceMax.compareTo(BigDecimal.ZERO) > 0) {
            return priceMax;
        }
        return null;
    }

    private String resolveMenuItemPhoto(MenuItem m) {
        if (m == null) return null;
        if (StringUtils.hasText(m.getPhotoUrl())) return m.getPhotoUrl().trim();
        if (StringUtils.hasText(m.getImageUrl())) return m.getImageUrl().trim();
        List<String> media = parseJsonArray(m.getMediaUrls());
        return media.stream().filter(StringUtils::hasText).findFirst().orElse(null);
    }

    private RestaurantSummaryResponse.FeaturedDishSummary toFeaturedDishSummary(MenuItem m) {
        return RestaurantSummaryResponse.FeaturedDishSummary.builder()
                .itemId(m.getItemId())
                .name(m.getName())
                .price(m.getPrice())
                .photoUrl(resolveMenuItemPhoto(m))
                .isSignature(m.isSignature())
                .recommendCount(m.getRecommendCount() != null ? m.getRecommendCount() : 0)
                .build();
    }

    private RestaurantSummaryResponse.ReviewSnippetSummary toReviewSnippetSummary(Review rv) {
        List<String> media = parseJsonArray(rv.getMediaUrls());
        String firstPhoto = media.stream().filter(StringUtils::hasText).findFirst().orElse(null);
        List<String> rawOrdered = parseJsonArray(rv.getOrderedItems());
        StructuredReviewMeta.ParsedOrderedItems parsed = StructuredReviewMeta.extractFromOrderedItems(rawOrdered, objectMapper);
        StructuredReviewMeta meta = parsed != null ? parsed.getMeta() : null;
        User author = rv.getUser();
        String authorName = author != null && StringUtils.hasText(author.getFullName())
                ? author.getFullName()
                : (author != null && StringUtils.hasText(author.getUsername()) ? author.getUsername() : "Sinh viên");
        String uniShort = (author != null && author.getUniversity() != null)
                ? author.getUniversity().getShortName()
                : null;
        return RestaurantSummaryResponse.ReviewSnippetSummary.builder()
                .reviewId(rv.getReviewId())
                .authorName(authorName)
                .authorAvatarUrl(author != null ? author.getAvatarUrl() : null)
                .universityShortName(uniShort)
                .rating(rv.getRating())
                .spentAmount(rv.getSpentAmount())
                .portionRating(meta != null ? meta.getPortionRating() : null)
                .tasteRating(rv.getTasteRating())
                .diningMode(meta != null ? meta.getDiningMode() : null)
                .content(rv.getContent())
                .photoUrl(firstPhoto)
                .verifiedCheckin(rv.isVerifiedCheckin())
                .createdAt(rv.getCreatedAt())
                .build();
    }

    private void attachMapPreviewMeta(List<RestaurantSummaryResponse> summaries) {
        if (summaries == null || summaries.isEmpty()) return;
        List<String> placeIds = summaries.stream()
                .map(RestaurantSummaryResponse::getPlaceId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (placeIds.isEmpty()) return;

        // Batch load món nổi bật (tối đa 3 món/quán)
        List<MenuItem> allMenu = menuItemRepository.findFeaturedByPlaceIds(placeIds);
        Map<String, List<RestaurantSummaryResponse.FeaturedDishSummary>> dishesByPlace = new HashMap<>();
        for (MenuItem m : allMenu) {
            String pid = m.getPlaceId();
            if (pid == null) continue;
            List<RestaurantSummaryResponse.FeaturedDishSummary> list = dishesByPlace.computeIfAbsent(pid, k -> new ArrayList<>());
            if (list.size() < 3) {
                list.add(toFeaturedDishSummary(m));
            }
        }

        // Batch load review gần nhất (tối đa 2 review/quán)
        List<Review> allReviews = reviewRepository.findRecentActiveByPlaceIds(placeIds);
        Map<String, List<RestaurantSummaryResponse.ReviewSnippetSummary>> reviewsByPlace = new HashMap<>();
        for (Review rv : allReviews) {
            String pid = rv.getPlaceId();
            if (pid == null) continue;
            List<RestaurantSummaryResponse.ReviewSnippetSummary> list = reviewsByPlace.computeIfAbsent(pid, k -> new ArrayList<>());
            if (list.size() < 2) {
                list.add(toReviewSnippetSummary(rv));
            }
        }

        for (RestaurantSummaryResponse s : summaries) {
            List<RestaurantSummaryResponse.FeaturedDishSummary> dishes = dishesByPlace.get(s.getPlaceId());
            if (dishes != null) {
                s.setFeaturedDishes(dishes);
            }
            List<RestaurantSummaryResponse.ReviewSnippetSummary> snippets = reviewsByPlace.get(s.getPlaceId());
            if (snippets != null) {
                s.setRecentReviewSnippets(snippets);
            }
            if (s.getAvgPricePerPerson() == null) {
                s.setAvgPricePerPerson(resolveEffectiveAveragePrice(null, s.getPriceMin(), s.getPriceMax()));
            }
        }
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================
    private void attachPlaceMeta(List<RestaurantSummaryResponse> summaries) {
        if (summaries == null || summaries.isEmpty()) {
            return;
        }
        List<String> placeIds = summaries.stream()
                .map(RestaurantSummaryResponse::getPlaceId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (placeIds.isEmpty()) {
            return;
        }

        attachCategoriesToSummaries(summaries, placeIds);
        attachTagsToSummaries(summaries, placeIds);
        attachDealsToSummaries(summaries, placeIds);
        attachMenuPriceRangeToSummaries(summaries, placeIds);
    }

    private void attachMenuPriceRangeToSummaries(List<RestaurantSummaryResponse> summaries, List<String> placeIds) {
        List<Object[]> rows = menuItemRepository.findPriceRangeByPlaceIds(placeIds);
        if (rows == null || rows.isEmpty()) {
            return;
        }
        Map<String, BigDecimal[]> rangeByPlace = new HashMap<>();
        for (Object[] row : rows) {
            if (row == null || row.length < 3 || row[0] == null || row[1] == null) {
                continue;
            }
            String pid = String.valueOf(row[0]);
            BigDecimal minP = row[1] instanceof BigDecimal ? (BigDecimal) row[1] : new BigDecimal(row[1].toString());
            BigDecimal maxP = row[2] == null
                    ? minP
                    : (row[2] instanceof BigDecimal ? (BigDecimal) row[2] : new BigDecimal(row[2].toString()));
            rangeByPlace.put(pid, new BigDecimal[]{minP, maxP});
        }
        for (RestaurantSummaryResponse s : summaries) {
            BigDecimal[] range = rangeByPlace.get(s.getPlaceId());
            if (range != null) {
                s.setPriceMin(range[0]);
                s.setPriceMax(range[1]);
            }
        }
    }

    private void attachDealsToSummaries(List<RestaurantSummaryResponse> summaries, List<String> placeIds) {
        List<Promotion> promos = promotionRepository.findValidPromotionsByPlaceIds(placeIds, Instant.now());
        if (promos.isEmpty()) {
            return;
        }
        Map<String, Promotion> best = new HashMap<>();
        for (Promotion p : promos) {
            String pid = p.getPlaceId();
            if (pid != null) {
                best.putIfAbsent(pid, p);
            }
        }
        for (RestaurantSummaryResponse s : summaries) {
            Promotion p = best.get(s.getPlaceId());
            if (p != null) {
                s.setActiveDeal(toActiveDeal(p));
            }
        }
    }

    private ActiveDealSummary toActiveDeal(Promotion p) {
        return ActiveDealSummary.builder()
                .promoId(p.getPromoId())
                .title(p.getTitle())
                .dealTag(p.getDealTag())
                .conditionText(p.getConditionText())
                .discountType(p.getDiscountType())
                .discountValue(p.getDiscountValue())
                .minOrderValue(p.getMinOrderValue())
                .confirmCount(p.getConfirmCount() != null ? p.getConfirmCount() : 0)
                .reportExpiredCount(p.getReportExpiredCount() != null ? p.getReportExpiredCount() : 0)
                .endDate(p.getEndDate())
                .build();
    }

    private ActiveDealSummary activeDealForPlace(String placeId) {
        return promotionRepository.findValidPromotionsByPlaceId(placeId, Instant.now()).stream()
                .findFirst()
                .map(this::toActiveDeal)
                .orElse(null);
    }

    private String[] parseOpenClose(String openingHours) {
        if (openingHours == null || openingHours.isBlank()) {
            return new String[]{null, null};
        }
        String s = openingHours.trim().toLowerCase(Locale.ROOT);
        if (is24hHours(s)) {
            return new String[]{"00:00", "23:59"};
        }
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(\\d{1,2})[:hH](\\d{2})\\s*[-–—]\\s*(\\d{1,2})[:hH](\\d{2})")
                .matcher(s);
        if (m.find()) {
            return new String[]{
                    String.format("%02d:%02d", Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2))),
                    String.format("%02d:%02d", Integer.parseInt(m.group(3)), Integer.parseInt(m.group(4)))
            };
        }
        return new String[]{null, null};
    }

    private boolean is24hHours(String openingHours) {
        if (openingHours == null) {
            return false;
        }
        String s = openingHours.toLowerCase(Locale.ROOT);
        return s.contains("24h") || s.contains("24/7") || s.contains("cả ngày") || s.contains("ca ngay");
    }

    private void attachCategoriesToSummaries(List<RestaurantSummaryResponse> summaries, List<String> placeIds) {
        List<PlaceCategory> pcs = placeCategoryRepository.findByPlaceIdIn(placeIds);
        if (pcs.isEmpty()) {
            return;
        }

        Map<String, Category> cats = loadCategories(pcs);
        Map<String, List<PlaceCategory>> byPlace = pcs.stream()
                .collect(Collectors.groupingBy(PlaceCategory::getPlaceId));

        for (RestaurantSummaryResponse s : summaries) {
            List<Category> placeCats = sortCategories(
                    byPlace.getOrDefault(s.getPlaceId(), Collections.emptyList()), cats);
            s.setCategoryIds(placeCats.stream().map(Category::getCategoryId).collect(Collectors.toList()));
            s.setCategoryNames(placeCats.stream().map(Category::getName).collect(Collectors.toList()));
        }
    }

    private void attachTagsToSummaries(List<RestaurantSummaryResponse> summaries, List<String> placeIds) {
        List<PlaceTag> pts = placeTagRepository.findByPlaceIdIn(placeIds);
        if (pts.isEmpty()) {
            return;
        }

        Set<String> tagIds = pts.stream().map(PlaceTag::getTagId).collect(Collectors.toSet());
        Map<String, FoodTag> tagMap = foodTagRepository.findAllById(tagIds).stream()
                .filter(FoodTag::isActive)
                .collect(Collectors.toMap(FoodTag::getTagId, t -> t, (a, b) -> a));
        Map<String, List<PlaceTag>> byPlace = pts.stream()
                .collect(Collectors.groupingBy(PlaceTag::getPlaceId));

        for (RestaurantSummaryResponse s : summaries) {
            List<PlaceTagSummary> tagList = byPlace.getOrDefault(s.getPlaceId(), Collections.emptyList()).stream()
                    .map(pt -> tagMap.get(pt.getTagId()))
                    .filter(Objects::nonNull)
                    .sorted(Comparator.comparingInt((FoodTag t) -> t.getSortOrder() != null ? t.getSortOrder() : Integer.MAX_VALUE))
                    .map(t -> PlaceTagSummary.builder()
                            .tagId(t.getTagId())
                            .name(t.getName())
                            .groupType(t.getGroupType())
                            .build())
                    .collect(Collectors.toList());
            s.setTags(tagList);
        }
    }

    private List<PlaceTagSummary> tagsForPlace(String placeId) {
        return placeTagRepository.findActiveByPlaceIdOrderByVoteCountDesc(placeId).stream()
                .map(pt -> PlaceTagSummary.builder()
                        .tagId(pt.getTag().getTagId())
                        .name(pt.getTag().getName())
                        .groupType(pt.getTag().getGroupType())
                        .voteCount(pt.getVoteCount())
                        .build())
                .collect(Collectors.toList());
    }

    private List<Category> sortedCategoriesForPlace(String placeId) {
        List<PlaceCategory> pcs = placeCategoryRepository.findByPlaceId(placeId);
        return sortCategories(pcs, loadCategories(pcs));
    }

    private Map<String, Category> loadCategories(Collection<PlaceCategory> pcs) {
        Set<String> ids = pcs.stream().map(PlaceCategory::getCategoryId).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return categoryRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Category::getCategoryId, c -> c, (a, b) -> a));
    }

    private List<Category> sortCategories(List<PlaceCategory> pcs, Map<String, Category> cats) {
        return pcs.stream()
                .map(pc -> cats.get(pc.getCategoryId()))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(c -> c.getSortOrder() != null ? c.getSortOrder() : Integer.MAX_VALUE))
                .collect(Collectors.toList());
    }

    private RestaurantSummaryResponse toSummaryResponse(Restaurant r, BigDecimal userLat, BigDecimal userLng) {
        Double dist = null;
        if (userLat != null && userLng != null && r.getLatitude() != null && r.getLongitude() != null) {
            dist = calculateDistanceKm(
                    userLat.doubleValue(), userLng.doubleValue(),
                    r.getLatitude().doubleValue(), r.getLongitude().doubleValue()
            );
            dist = Math.round(dist * 100.0) / 100.0;
        }

        List<String> photos = parseJsonArray(r.getPhotos());
        String cover = StringUtils.hasText(r.getCoverUrl())
                ? r.getCoverUrl().trim()
                : ((photos != null && !photos.isEmpty()) ? photos.get(0) : null);

        ReliableOpenResult openEval = evaluateReliableOpenStatus(r);
        String[] openClose = parseOpenClose(r.getOpeningHours());

        return RestaurantSummaryResponse.builder()
                .placeId(r.getPlaceId())
                .name(r.getName())
                .address(r.getAddress())
                .district(r.getDistrict())
                .ward(r.getWard())
                .city(r.getCity())
                .latitude(r.getLatitude())
                .longitude(r.getLongitude())
                .distanceKm(dist)
                .type(r.getType())
                .spotType(StringUtils.hasText(r.getSpotType()) ? r.getSpotType() : "FIXED_SHOP")
                .landmarkHint(r.getLandmarkHint())
                .timeSlots(parseTimeSlots(r.getTimeSlots()))
                .liveStatus(r.getEffectiveLiveStatus())
                .liveStatusUpdatedAt(r.getEffectiveLiveStatus() != null ? r.getLiveStatusUpdatedAt() : null)
                .liveStatusReporterName(r.getEffectiveLiveStatus() != null ? r.getLiveStatusReporterName() : null)
                .cuisine(r.getCuisine())
                .priceMin(r.getMinPrice())
                .priceMax(r.getMaxPrice())
                .avgPricePerPerson(resolveEffectiveAveragePrice(r.getAvgPricePerPerson(), r.getMinPrice(), r.getMaxPrice()))
                .rating(r.getRating())
                .totalReviews(r.getTotalReviews())
                .coverPhotoUrl(cover)
                .avatarUrl(r.getAvatarUrl())
                .coverUrl(r.getCoverUrl())
                .isOpenNow(openEval.isOpenNow)
                .hasReliableHours(openEval.hasReliableHours)
                .openStatus(openEval.openStatus)
                .openStatusLabel(openEval.openStatusLabel)
                .openingHours(r.getOpeningHours())
                .isVerified(r.isVerified())
                .isPartner(r.isPartner())
                .verificationStatus(r.getVerificationStatus())
                .checkInCount(r.getCheckInCount() != null ? r.getCheckInCount() : 0)
                .viewCount(r.getViewCount() != null ? r.getViewCount() : 0)
                .favoriteCount(r.getFavoriteCount() != null ? r.getFavoriteCount() : 0)
                .amenities(parseJsonArray(r.getAmenities()))
                .studentDiscountNote(r.getStudentDiscountNote())
                .bestForTags(parseJsonArray(r.getBestForTags()))
                .universityId(r.getUniversity() != null ? r.getUniversity().getId() : null)
                .universityShortName(r.getUniversity() != null ? r.getUniversity().getShortName() : null)
                .groupFriendly(r.isGroupFriendly())
                .studyFriendly(r.isStudyFriendly())
                .openTime(openClose[0])
                .closeTime(openClose[1])
                .is24h(is24hHours(r.getOpeningHours()))
                .build();
    }

    private RestaurantResponse toRestaurantResponse(Restaurant r) {
        return RestaurantResponse.builder()
                .placeId(r.getPlaceId())
                .name(r.getName())
                .address(r.getAddress())
                .latitude(r.getLatitude())
                .longitude(r.getLongitude())
                .phoneNumber(r.getPhone())
                .priceMin(r.getMinPrice())
                .priceMax(r.getMaxPrice())
                .avgPricePerPerson(r.getAvgPricePerPerson())
                .openingHours(r.getOpeningHours())
                .categories(r.getCuisine())
                .photos(r.getPhotos())
                .amenities(r.getAmenities())
                .studentDiscountNote(r.getStudentDiscountNote())
                .bestForTags(r.getBestForTags())
                .ratingAverage(r.getRating())
                .reviewCount(r.getTotalReviews())
                .checkInCount(r.getCheckInCount() != null ? r.getCheckInCount() : 0)
                .verified(r.isVerified())
                .build();
    }

    private double calculateDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Bán kính Trái Đất (km)
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private boolean isCurrentlyOpen(String openingHours) {
        if (!StringUtils.hasText(openingHours)) return true;
        try {
            // Định dạng chuỗi thường gặp: "09:00 - 21:00" hoặc "08:30-22:00"
            String[] parts = openingHours.split("[-–]");
            if (parts.length == 2) {
                LocalTime start = LocalTime.parse(parts[0].trim(), DateTimeFormatter.ofPattern("H:mm"));
                LocalTime end = LocalTime.parse(parts[1].trim(), DateTimeFormatter.ofPattern("H:mm"));
                LocalTime now = LocalTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
                if (start.isBefore(end)) {
                    return now.isAfter(start) && now.isBefore(end);
                } else {
                    // Mở qua đêm (vd: 18:00 - 02:00)
                    return now.isAfter(start) || now.isBefore(end);
                }
            }
        } catch (Exception ignored) {}
        return true;
    }

    private List<String> parseJsonArray(String json) {
        if (!StringUtils.hasText(json)) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
