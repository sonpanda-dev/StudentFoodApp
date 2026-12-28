package com.pandafood.dto.restaurant;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Payload xem nhanh khi sinh viên chọn một quán trực tiếp trên Bản đồ Nearby (Feature 1.4):
 * trả về đầy đủ giá trung bình, trạng thái mở cửa tin cậy, ảnh món ăn, món nổi bật và review thực tế
 * trong 1 round-trip duy nhất.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MapPlacePreviewResponse {
    private String placeId;
    private String name;
    private String address;
    private String district;
    private String landmarkHint;
    private String spotType;
    private String cuisine;
    private String universityId;
    private String universityShortName;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Double distanceKm;

    // Giá & chi tiêu thực tế sinh viên
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private BigDecimal avgPricePerPerson;
    private BigDecimal avgSpentFromReviews;

    // Đánh giá tổng quan
    private BigDecimal rating;
    private Integer totalReviews;

    // Giờ mở cửa trung thực (chỉ báo Đang mở khi có dữ liệu giờ hoạt động tin cậy)
    private String openingHours;
    private String openTime;
    private String closeTime;
    private Boolean is24h;
    private Boolean isOpenNow;
    private Boolean hasReliableHours;
    private String openStatus;      // OPEN | CLOSED | UNKNOWN
    private String openStatusLabel; // Đang mở | Mở 24/7 | Đang bán | Đã đóng cửa | Chưa rõ giờ mở

    // Trạng thái cộng đồng trực tiếp
    private String liveStatus;
    private Instant liveStatusUpdatedAt;
    private String liveStatusReporterName;

    // Ảnh quán & ảnh món thực tế
    private String coverPhotoUrl;
    @Builder.Default
    private List<String> foodPhotos = new ArrayList<>();

    // Món nổi bật & review thực tế từ sinh viên
    @Builder.Default
    private List<RestaurantSummaryResponse.FeaturedDishSummary> featuredDishes = new ArrayList<>();
    @Builder.Default
    private List<RestaurantSummaryResponse.ReviewSnippetSummary> recentReviews = new ArrayList<>();

    private ActiveDealSummary activeDeal;
}
