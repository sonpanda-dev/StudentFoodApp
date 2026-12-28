package com.pandafood.dto.compare;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DishComparisonItemResponse {
    private String placeId;
    private String placeName;
    private String placeAddress;
    private String district;
    private String placeCoverUrl;
    private Boolean isOpenNow;
    private Double distanceKm;

    private String dishId;
    private String matchedDishName;
    private String dishImageUrl;

    // Giá ghi nhận & nguồn minh bạch kèm thời điểm cập nhật
    private BigDecimal recordedPrice;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private String priceSource;      // MENU_ITEM | STUDENT_REVIEW | PLACE_RANGE
    private String priceSourceLabel; // Thực đơn quán | Review thực tế SV | Mức giá quán
    private Instant priceUpdatedAt;
    private String priceFreshness;   // FRESH (<=14d) | RECENT (<=60d) | NEEDS_UPDATE (>60d)
    private Integer priceDiffPercent; // % chênh lệch so với giá TB của món quanh khu vực
    private Boolean isLowestRecorded; // Chỉ đánh dấu nổi bật khi đủ dữ liệu (>= 3 quán)

    // Khẩu phần do cộng đồng sinh viên đánh giá
    private BigDecimal avgPortionRating; // 1.0 - 5.0 (null nếu chưa đủ đánh giá)
    private String portionTier;          // LARGE | MEDIUM | SMALL | UNRATED
    private String portionLabel;         // Khẩu phần lớn | Khẩu phần vừa | Khẩu phần ít | Chưa đủ đánh giá khẩu phần
    private Integer portionReviewCount;

    // Chất lượng & Giá trị nhận được so với số tiền bỏ ra
    private BigDecimal avgTasteRating;
    private BigDecimal avgPriceRating;
    private BigDecimal placeRating;
    private Integer totalReviews;
    private Integer valueForMoneyScore;  // 0 - 100
    private String valueTier;            // EXCELLENT | GOOD | FAIR | LOW
    private String valueLabel;           // Rất đáng tiền | Đáng tiền | Tạm ổn | Cân nhắc
    private String valueBreakdownNote;
}
