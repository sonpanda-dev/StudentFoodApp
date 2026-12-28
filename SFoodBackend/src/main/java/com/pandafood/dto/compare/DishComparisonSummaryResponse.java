package com.pandafood.dto.compare;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DishComparisonSummaryResponse {
    private String query;
    private Integer sampleCount;
    private BigDecimal averagePrice;
    private BigDecimal lowestRecordedPrice;
    private String lowestRecordedPlaceId;
    private String lowestRecordedPlaceName;
    private Instant lowestRecordedUpdatedAt;
    private BigDecimal highestRecordedPrice;
    private Instant latestPriceUpdatedAt;

    // Khẩu phần tổng quan
    private Integer placesWithPortionReviews;
    private String dominantPortionLabel;

    // Quán đáng tiền nhất (Value for Money)
    private String bestValuePlaceId;
    private String bestValuePlaceName;
    private Integer bestValueScore;

    // Nguyên tắc trung thực dữ liệu: không tự tuyên bố quán rẻ nhất nếu chưa đủ mẫu (>= 3 quán)
    private Boolean hasSufficientDataForLowestClaim;
    private String dataConfidenceNote;

    private List<DishComparisonItemResponse> items;
}
