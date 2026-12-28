package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.restaurant.*;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/v1/restaurants", "/api/v1/places"})
@RequiredArgsConstructor
@Tag(name = "Module 2: Restaurant & Place Discovery Management", description = "Quản lý cơ sở quán ăn, bản đồ GPS & khám phá ẩm thực sinh viên")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final com.pandafood.service.OsmOverpassService osmOverpassService;
    private final com.pandafood.service.SearchHistoryService searchHistoryService;

    // API: Lấy danh sách địa điểm ẩm thực từ OpenStreetMap (OSM)
    @GetMapping("/osm/nearby")
    @Operation(summary = "Lấy danh sách địa điểm ẩm thực OSM (OpenStreetMap) quanh tọa độ GPS")
    public ResponseEntity<ApiResponse<List<RestaurantSummaryResponse>>> getNearbyOsm(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude,
            @RequestParam(required = false, defaultValue = "1000") Double radius
    ) {
        List<RestaurantSummaryResponse> list = osmOverpassService.getNearbyOsmPlaces(
                latitude.doubleValue(), longitude.doubleValue(), radius
        );
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách địa điểm OSM thành công.", list));
    }

    // API 1: Khám phá quán ăn gần đây theo GPS hoặc bán kính quanh trường
    @GetMapping("/nearby")
    @Operation(summary = "API 1: Lấy danh sách quán ăn quanh trường / gần tọa độ GPS kèm giá trung bình, món nổi bật, review & giờ mở tin cậy")
    public ResponseEntity<ApiResponse<PageResponse<RestaurantSummaryResponse>>> getNearby(
            @RequestParam(required = false) BigDecimal latitude,
            @RequestParam(required = false) BigDecimal longitude,
            @RequestParam(required = false, defaultValue = "3.0") Double radius,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String universityId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean openNow,
            @RequestParam(required = false, defaultValue = "distance") String sortBy,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size
    ) {
        PageResponse<RestaurantSummaryResponse> response = restaurantService.getNearbyRestaurants(
                latitude, longitude, radius, type, universityId, minPrice, maxPrice, openNow, sortBy, page, size
        );
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách quán ăn gần đây thành công.", response));
    }

    // API 1B: Xem nhanh thông tin quán trực tiếp trên Bản đồ (Giá + Ảnh món + Món nổi bật + Review thực tế)
    @GetMapping("/{id}/map-preview")
    @Operation(summary = "Xem nhanh giá trung bình, ảnh món, món nổi bật và review sinh viên khi chọn ghim trên bản đồ")
    public ResponseEntity<ApiResponse<MapPlacePreviewResponse>> getMapPreview(
            @PathVariable String id,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude
    ) {
        MapPlacePreviewResponse response = restaurantService.getMapPlacePreview(id, latitude, longitude);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin xem nhanh quán trên bản đồ thành công.", response));
    }

    // API 2: Lấy danh sách quán ăn theo trường Đại học
    @GetMapping("/by-university/{universityId}")
    @Operation(summary = "API 2: Lấy danh sách quán ăn thuộc khu vực trường Đại học")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getByUniversity(
            @PathVariable String universityId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @RequestParam(required = false) String cuisine
    ) {
        Map<String, Object> response = restaurantService.getRestaurantsByUniversity(universityId, page, size, cuisine);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách quán ăn quanh trường thành công.", response));
    }

    // API 4: Tìm kiếm & Lọc quán ăn đa tiêu chí 6 chiều theo nhu cầu sinh viên
    @GetMapping("/search")
    @Operation(summary = "API 4: Tìm kiếm & lọc quán ăn theo 6 chiều nhu cầu sinh viên (ngân sách, khoảng cách, thời điểm, nhu cầu, nhóm, tiện ích) và kịch bản nhanh")
    public ResponseEntity<ApiResponse<PageResponse<RestaurantSummaryResponse>>> search(
            @RequestParam(required = false, name = "q") String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(required = false) String universityId,
            @RequestParam(required = false) Boolean openNow,
            @RequestParam(required = false) String amenity,
            @RequestParam(required = false) String amenities,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusKm,
            @RequestParam(required = false) String timeSlot,
            @RequestParam(required = false) String mealNeed,
            @RequestParam(required = false) String groupSize,
            @RequestParam(required = false) String studentPreset,
            @RequestParam(required = false, defaultValue = "rating") String sortBy,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails != null && keyword != null && !keyword.isBlank()) {
            searchHistoryService.recordSearch(userDetails.getUserId(), keyword, null);
        }
        PageResponse<RestaurantSummaryResponse> response = restaurantService.searchRestaurants(
                keyword, type, minPrice, maxPrice, minRating, universityId, openNow,
                amenity, amenities, latitude, longitude, radiusKm, timeSlot, mealNeed, groupSize,
                studentPreset, sortBy, page, size
        );
        return ResponseEntity.ok(ApiResponse.success("Tìm kiếm quán ăn thành công.", response));
    }

    @GetMapping("/random")
    @Operation(summary = "Hôm nay ăn gì? Gợi ý ngẫu nhiên quán ăn phù hợp ngân sách & giờ mở cửa cho sinh viên")
    public ResponseEntity<ApiResponse<RestaurantSummaryResponse>> getRandomPick(
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String universityId,
            @RequestParam(required = false) Boolean openNow,
            @RequestParam(required = false) String type
    ) {
        RestaurantSummaryResponse pick = restaurantService.getRandomRecommendation(
                latitude, longitude, maxPrice, universityId, openNow, type
        );
        return ResponseEntity.ok(ApiResponse.success("Gợi ý 'Hôm nay ăn gì?' thành công.", pick));
    }

    // API 5: Danh mục ẩm thực sinh viên
    @GetMapping("/categories")
    @Operation(summary = "API 5: Lấy danh mục các nhóm ẩm thực chuẩn của hệ thống")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategories() {
        List<CategoryResponse> list = restaurantService.getCategories();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh mục ẩm thực thành công.", list));
    }

    // API 6: Quán ăn thịnh hành & Đánh giá cao
    @GetMapping("/trending")
    @Operation(summary = "API 6: Lấy top các quán ăn thịnh hành và có điểm đánh giá cao nhất")
    public ResponseEntity<ApiResponse<List<RestaurantSummaryResponse>>> getTrending(
            @RequestParam(required = false, defaultValue = "10") int limit
    ) {
        List<RestaurantSummaryResponse> list = restaurantService.getTrendingRestaurants(limit);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách quán ăn thịnh hành thành công.", list));
    }

    // API 7: Gợi ý món ăn theo thời tiết thực tế
    @GetMapping("/weather-recommend")
    @Operation(summary = "API 7: Gợi ý món ăn và quán ăn tự động theo thời tiết thực tế tại tọa độ GPS")
    public ResponseEntity<ApiResponse<WeatherRecommendationResponse>> getWeatherRecommendation(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(required = false, defaultValue = "6") int limit
    ) {
        WeatherRecommendationResponse response = restaurantService.getWeatherRecommendations(latitude, longitude, limit);
        return ResponseEntity.ok(ApiResponse.success("Gợi ý món ăn theo thời tiết thành công.", response));
    }

    // API 11: Lấy danh sách quán yêu thích của sinh viên
    @GetMapping("/favorites")
    @Operation(summary = "API 11: Lấy danh sách quán ăn đã lưu yêu thích của người dùng hiện tại")
    public ResponseEntity<ApiResponse<PageResponse<RestaurantSummaryResponse>>> getFavorites(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        PageResponse<RestaurantSummaryResponse> response = restaurantService.getFavoriteRestaurants(
                userDetails.getUserId(), page, size
        );
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách quán yêu thích thành công.", response));
    }

    // API 8: Sinh viên đề xuất quán ăn mới
    @PostMapping("/suggest")
    @Operation(summary = "API 8: Sinh viên gửi đề xuất quán ăn mới vào hệ thống (chờ duyệt)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> suggestRestaurant(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody RestaurantSuggestRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        Map<String, Object> result = restaurantService.suggestRestaurant(userDetails.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Gửi đề xuất quán ăn mới thành công. Cảm ơn đóng góp của bạn!", result));
    }

    // API 17: Sinh viên gửi đề xuất quán vỉa hè / xe đẩy theo khung giờ (chờ Admin duyệt)
    @PostMapping("/street-food")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Gửi đề xuất quán vỉa hè / xe đẩy theo khung giờ (chờ Admin duyệt, +25 điểm khi được duyệt)")
    public ResponseEntity<ApiResponse<RestaurantSummaryResponse>> pinStreetFoodSpot(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody Map<String, Object> request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        RestaurantSummaryResponse result = restaurantService.pinStreetFoodSpot(userDetails.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đã gửi yêu cầu thêm quán lên bản đồ! Chờ Admin duyệt để hiển thị.", result));
    }

    // API 18: Báo trạng thái đang bán trực tiếp (Waze-style: SELLING_NOW / SOLD_OUT / CLOSED_TODAY)
    @PostMapping("/{id}/live-status")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Cập nhật trạng thái bán trực tiếp (Hôm nay cô có bán không? +3 điểm)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> reportLiveStatus(
            @PathVariable String id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody Map<String, String> request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        String status = request != null ? request.get("status") : null;
        Map<String, Object> result = restaurantService.reportLiveStatus(userDetails.getUserId(), id, status);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái quán thành công! (+3 điểm thưởng)", result));
    }

    // API 15: Danh mục (categories) của quán ăn
    @GetMapping("/{id}/categories")
    @Operation(summary = "Lấy danh sách danh mục (categoryIds/categoryNames) được gán cho quán ăn")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRestaurantCategories(@PathVariable String id) {
        Map<String, Object> result = restaurantService.getRestaurantCategories(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh mục quán ăn thành công.", result));
    }

    @PutMapping("/{id}/categories")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "Chủ quán/Admin gán danh mục cho quán ăn (ghi đè toàn bộ)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateRestaurantCategories(
            @PathVariable String id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody Map<String, Object> request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        List<String> categoryIds = new ArrayList<>();
        Object raw = request.get("categoryIds");
        if (raw instanceof List<?> list) {
            for (Object o : list) {
                if (o != null) categoryIds.add(String.valueOf(o));
            }
        }
        Map<String, Object> result = restaurantService.updateRestaurantCategories(
                userDetails.getUserId(), id, categoryIds
        );
        return ResponseEntity.ok(ApiResponse.success("Cập nhật danh mục quán ăn thành công.", result));
    }

    @PutMapping("/{id}/tags")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "Chủ quán/Admin gán nhãn đặc điểm (tags) cho quán ăn (ghi đè toàn bộ)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateRestaurantTags(
            @PathVariable String id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody Map<String, Object> request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        List<String> tagIds = new ArrayList<>();
        Object raw = request.get("tagIds");
        if (raw instanceof List<?> list) {
            for (Object o : list) {
                if (o != null) tagIds.add(String.valueOf(o));
            }
        }
        Map<String, Object> result = restaurantService.updateRestaurantTags(
                userDetails.getUserId(), id, tagIds
        );
        return ResponseEntity.ok(ApiResponse.success("Cập nhật nhãn quán ăn thành công.", result));
    }

    // API 3: Xem thông tin chi tiết quán ăn (đặt sau các sub-path cụ thể)
    @GetMapping("/{id}")
    @Operation(summary = "API 3: Lấy thông tin chi tiết quán ăn (menu, khuyến mãi, tiện ích, trạng thái lưu)")
    public ResponseEntity<ApiResponse<RestaurantDetailResponse>> getDetail(
            @PathVariable String id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        RestaurantDetailResponse response = restaurantService.getRestaurantDetail(id, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin chi tiết quán ăn thành công.", response));
    }

    // API 9: Lưu quán ăn yêu thích
    @GetMapping("/{id}/stats")
    @Operation(summary = "Lấy số liệu thống kê lượt xem, yêu thích, đánh giá của quán ăn")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getRestaurantStats(@PathVariable String id) {
        RestaurantDetailResponse detail = restaurantService.getRestaurantDetail(id, null);
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("placeId", id);
        stats.put("rating", detail.getRatingAverage());
        stats.put("totalReviews", detail.getReviewCount());
        stats.put("likeCount", detail.getReviewCount() != null ? detail.getReviewCount() * 2 : 0);
        stats.put("viewCount", 100);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @PostMapping("/{id}/favorite")
    @Operation(summary = "API 9: Lưu (thả tim) quán ăn vào bộ sưu tập yêu thích cá nhân")
    public ResponseEntity<ApiResponse<Map<String, Object>>> addFavorite(
            @PathVariable String id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        Map<String, Object> result = restaurantService.addFavorite(userDetails.getUserId(), id);
        return ResponseEntity.ok(ApiResponse.success("Đã lưu quán ăn vào danh sách yêu thích.", result));
    }

    // API 10: Xóa quán ăn khỏi yêu thích
    @DeleteMapping("/{id}/favorite")
    @Operation(summary = "API 10: Xóa quán ăn khỏi bộ sưu tập yêu thích cá nhân")
    public ResponseEntity<ApiResponse<Map<String, Object>>> removeFavorite(
            @PathVariable String id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        Map<String, Object> result = restaurantService.removeFavorite(userDetails.getUserId(), id);
        return ResponseEntity.ok(ApiResponse.success("Đã bỏ lưu quán ăn.", result));
    }

    // API 12: Báo cáo vi phạm / sai lệch quán ăn
    @PostMapping("/{id}/report")
    @Operation(summary = "API 12: Báo cáo quán ăn đóng cửa, sai địa chỉ, đổi tên hoặc spam")
    public ResponseEntity<ApiResponse<Map<String, Object>>> reportRestaurant(
            @PathVariable String id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody RestaurantReportRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        Map<String, Object> result = restaurantService.reportRestaurant(userDetails.getUserId(), id, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Gửi báo cáo quán ăn thành công. Chúng tôi sẽ xử lý sớm nhất.", result));
    }

    // API 13: Chủ quán cập nhật cơ sở
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "API 13: Chủ quán cập nhật thông tin vận hành (giờ mở cửa, SĐT, giá, tiện ích)")
    public ResponseEntity<ApiResponse<RestaurantResponse>> updateRestaurant(
            @PathVariable String id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody RestaurantUpdateRequest request
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        RestaurantResponse response = restaurantService.updateRestaurant(userDetails.getUserId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thông tin quán ăn thành công.", response));
    }

    // API 14: Chủ quán cập nhật danh sách ảnh banner (tối đa 6 ảnh)
    @PutMapping("/{id}/banners")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "API 14: Chủ quán/Admin cập nhật danh sách ảnh banner đại diện (tối đa 6 ảnh)")
    public ResponseEntity<ApiResponse<java.util.List<String>>> updateBanners(
            @PathVariable String id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody java.util.List<String> banners
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        java.util.List<String> response = restaurantService.updateRestaurantBanners(userDetails.getUserId(), id, banners);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật ảnh banner đại diện thành công.", response));
    }
}
