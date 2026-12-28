package com.pandafood.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.dto.compare.DishComparisonItemResponse;
import com.pandafood.dto.compare.DishComparisonSummaryResponse;
import com.pandafood.dto.compare.PopularCompareDishResponse;
import com.pandafood.dto.review.StructuredReviewMeta;
import com.pandafood.entity.MenuItem;
import com.pandafood.entity.Restaurant;
import com.pandafood.entity.Review;
import com.pandafood.repository.MenuItemRepository;
import com.pandafood.repository.RestaurantRepository;
import com.pandafood.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Dịch vụ So sánh Giá & Khẩu phần theo từng món ăn quanh khu vực (Priority #3 — Feature 1.3):
 * - So sánh cùng 1 món ăn giữa nhiều quán (từ Thực đơn quán, Review thực tế SV có giá trả, và Quán chuyên món)
 * - Tính 5 chỉ số chuyên sâu: Giá trung bình, Giá thấp nhất ghi nhận, Thời điểm cập nhật giá, Khẩu phần cộng đồng,
 *   và Giá trị nhận được / số tiền bỏ ra (Value for Money 0-100)
 * - Nguyên tắc trung thực dữ liệu: KHÔNG tự tuyên bố quán rẻ nhất khu vực nếu chưa đủ mẫu (>= 3 quán)
 *   và mọi mức giá đều gắn kèm nguồn + thời điểm cập nhật gần nhất.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DishComparisonService {

    private static final int MIN_SAMPLE_FOR_LOWEST_CLAIM = 3;

    private static final List<String> POPULAR_STUDENT_DISHES = Arrays.asList(
            "Cơm gà",
            "Bánh mì",
            "Xôi",
            "Bún bò",
            "Phở",
            "Cơm tấm",
            "Bún đậu",
            "Trà sữa",
            "Bánh tráng",
            "Nem chua rán"
    );

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReviewRepository reviewRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public DishComparisonSummaryResponse compareDish(
            String query,
            Double latitude,
            Double longitude,
            Double radiusKm,
            String universityId,
            String sortBy
    ) {
        String cleanQuery = (query != null && !query.isBlank()) ? query.trim() : "Cơm gà";
        String normQuery = normalizeVietnamese(cleanQuery);
        List<String> queryTokens = tokenize(normQuery);

        // 1. Tải ứng viên từ MenuItem và Restaurant APPROVED
        List<MenuItem> allMenuItems = menuItemRepository.findAllActiveApprovedWithRestaurant();
        List<Restaurant> approvedPlaces = restaurantRepository
                .findByActiveTrueAndVerificationStatus("APPROVED", PageRequest.of(0, 300))
                .getContent();

        String cleanUniId = (universityId != null && !universityId.isBlank()) ? universityId.trim() : null;

        // Map giữ ứng viên mạnh nhất cho mỗi quán (placeId -> Candidate)
        Map<String, Candidate> candidatesByPlace = new LinkedHashMap<>();

        // 1A. Khớp trực tiếp trên thực đơn món ăn (MENU_ITEM — độ chính xác cao nhất)
        for (MenuItem item : allMenuItems) {
            Restaurant place = item.getRestaurant();
            if (place == null || !place.isActive()) continue;
            if (!matchesScope(place, cleanUniId, latitude, longitude, radiusKm)) continue;

            String itemText = normalizeVietnamese(
                    (item.getName() != null ? item.getName() : "") + " " +
                            (item.getDescription() != null ? item.getDescription() : "")
            );
            if (!matchesDishQuery(itemText, normQuery, queryTokens)) continue;

            Instant updatedAt = item.getUpdatedAt() != null ? item.getUpdatedAt() : item.getCreatedAt();
            BigDecimal price = item.getPrice();
            if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) continue;

            Candidate candidate = new Candidate(
                    place,
                    item.getItemId(),
                    item.getName(),
                    item.getImageUrl(),
                    price,
                    price,
                    price,
                    "MENU_ITEM",
                    "Thực đơn quán",
                    updatedAt != null ? updatedAt : Instant.now(),
                    1
            );

            Candidate existing = candidatesByPlace.get(place.getPlaceId());
            if (existing == null || price.compareTo(existing.recordedPrice) < 0) {
                candidatesByPlace.put(place.getPlaceId(), candidate);
            }
        }

        // 1B. Khớp với quán chuyên món (tên quán / cuisine / mô tả) nếu quán chưa có menu item cụ thể
        for (Restaurant place : approvedPlaces) {
            if (place == null || !place.isActive()) continue;
            if (!matchesScope(place, cleanUniId, latitude, longitude, radiusKm)) continue;

            String placeText = normalizeVietnamese(
                    (place.getName() != null ? place.getName() : "") + " " +
                            (place.getCuisine() != null ? place.getCuisine() : "") + " " +
                            (place.getDescription() != null ? place.getDescription() : "") + " " +
                            (place.getBestForTags() != null ? place.getBestForTags() : "")
            );
            if (!matchesDishQuery(placeText, normQuery, queryTokens)) continue;

            if (!candidatesByPlace.containsKey(place.getPlaceId())) {
                BigDecimal resolvedPrice = resolvePlaceRepresentativePrice(place);
                if (resolvedPrice != null && resolvedPrice.compareTo(BigDecimal.ZERO) > 0) {
                    Instant updatedAt = place.getUpdatedAt() != null ? place.getUpdatedAt() : place.getCreatedAt();
                    candidatesByPlace.put(place.getPlaceId(), new Candidate(
                            place,
                            null,
                            cleanQuery + " · " + place.getName(),
                            resolvePlaceCover(place),
                            resolvedPrice,
                            place.getMinPrice() != null ? place.getMinPrice() : resolvedPrice,
                            place.getMaxPrice() != null ? place.getMaxPrice() : resolvedPrice,
                            "PLACE_RANGE",
                            "Mức giá tham khảo quán",
                            updatedAt != null ? updatedAt : Instant.now(),
                            3
                    ));
                }
            }
        }

        // 2. Bổ sung dữ liệu cộng đồng từ Review thực tế SV (khẩu phần, hương vị, giá thực trả mới nhất)
        List<EnrichedCandidate> enrichedList = new ArrayList<>();
        for (Candidate c : candidatesByPlace.values()) {
            Restaurant place = c.place;
            List<Review> placeReviews = reviewRepository.findByRestaurantPlaceIdAndActiveTrue(place.getPlaceId());

            double portionSum = 0.0;
            int portionCount = 0;
            double tasteSum = 0.0;
            int tasteCount = 0;
            double priceRatingSum = 0.0;
            int priceRatingCount = 0;

            BigDecimal latestStudentDishPrice = null;
            Instant latestStudentPriceAt = null;
            String latestStudentDishName = null;

            for (Review rev : placeReviews) {
                StructuredReviewMeta.ParsedOrderedItems parsed =
                        StructuredReviewMeta.extractFromOrderedItems(parseJsonList(rev.getOrderedItems()), objectMapper);
                StructuredReviewMeta meta = parsed.getMeta();

                if (meta.getPortionRating() != null) {
                    portionSum += meta.getPortionRating().doubleValue();
                    portionCount++;
                }
                if (rev.getTasteRating() != null) {
                    tasteSum += rev.getTasteRating().doubleValue();
                    tasteCount++;
                }
                if (rev.getPriceRating() != null) {
                    priceRatingSum += rev.getPriceRating().doubleValue();
                    priceRatingCount++;
                }

                // Nếu review ghi rõ món trùng khớp & giá tiền thực trả -> kiểm tra cập nhật giá mới hơn
                if (rev.getSpentAmount() != null && rev.getSpentAmount().compareTo(new BigDecimal("5000")) >= 0) {
                    String matchedDishFromRev = findMatchingDishInList(parsed.getDishes(), normQuery, queryTokens);
                    boolean matchesRev = matchedDishFromRev != null
                            || ("PLACE_RANGE".equals(c.priceSource) && matchesDishQuery(
                            normalizeVietnamese((rev.getTitle() != null ? rev.getTitle() : "") + " " + rev.getContent()),
                            normQuery,
                            queryTokens
                    ));
                    if (matchesRev) {
                        Instant revAt = rev.getCreatedAt() != null ? rev.getCreatedAt() : Instant.now();
                        if (latestStudentPriceAt == null || revAt.isAfter(latestStudentPriceAt)) {
                            latestStudentPriceAt = revAt;
                            latestStudentDishPrice = rev.getSpentAmount();
                            latestStudentDishName = matchedDishFromRev != null ? matchedDishFromRev : c.matchedDishName;
                        }
                    }
                }
            }

            // Nếu giá từ review thực tế SV mới hơn (hoặc quán chỉ có khoảng giá ước lượng), ưu tiên hiển thị giá thực tế SV
            BigDecimal finalPrice = c.recordedPrice;
            String finalPriceSource = c.priceSource;
            String finalPriceSourceLabel = c.priceSourceLabel;
            Instant finalUpdatedAt = c.priceUpdatedAt;
            String finalDishName = c.matchedDishName;

            if (latestStudentDishPrice != null && latestStudentPriceAt != null) {
                boolean preferStudentPrice = "PLACE_RANGE".equals(c.priceSource)
                        || (finalUpdatedAt == null || latestStudentPriceAt.isAfter(finalUpdatedAt));
                if (preferStudentPrice) {
                    finalPrice = latestStudentDishPrice;
                    finalPriceSource = "STUDENT_REVIEW";
                    finalPriceSourceLabel = "Review thực tế SV";
                    finalUpdatedAt = latestStudentPriceAt;
                    if (latestStudentDishName != null && !latestStudentDishName.isBlank()) {
                        finalDishName = latestStudentDishName;
                    }
                }
            }

            BigDecimal avgPortion = portionCount > 0
                    ? BigDecimal.valueOf(portionSum / portionCount).setScale(1, RoundingMode.HALF_UP) : null;
            BigDecimal avgTaste = tasteCount > 0
                    ? BigDecimal.valueOf(tasteSum / tasteCount).setScale(1, RoundingMode.HALF_UP) : null;
            BigDecimal avgPriceRating = priceRatingCount > 0
                    ? BigDecimal.valueOf(priceRatingSum / priceRatingCount).setScale(1, RoundingMode.HALF_UP) : null;

            Double distKm = computeDistanceKm(latitude, longitude, place);

            enrichedList.add(new EnrichedCandidate(
                    place,
                    c.dishId,
                    finalDishName,
                    c.dishImageUrl != null ? c.dishImageUrl : resolvePlaceCover(place),
                    finalPrice,
                    c.priceMin,
                    c.priceMax,
                    finalPriceSource,
                    finalPriceSourceLabel,
                    finalUpdatedAt != null ? finalUpdatedAt : Instant.now(),
                    distKm,
                    avgPortion,
                    portionCount,
                    avgTaste,
                    avgPriceRating
            ));
        }

        // 3. Tính toán thống kê tổng hợp khu vực & 5 chỉ số chuyên sâu
        int sampleCount = enrichedList.size();
        if (sampleCount == 0) {
            return DishComparisonSummaryResponse.builder()
                    .query(cleanQuery)
                    .sampleCount(0)
                    .placesWithPortionReviews(0)
                    .hasSufficientDataForLowestClaim(false)
                    .dataConfidenceNote("Chưa có đủ dữ liệu quán bán món \"" + cleanQuery + "\" trong phạm vi đã chọn. Hãy mở rộng bán kính hoặc đóng góp thực đơn/review nhé!")
                    .items(Collections.emptyList())
                    .build();
        }

        double priceSum = enrichedList.stream().mapToDouble(e -> e.recordedPrice.doubleValue()).sum();
        BigDecimal averagePrice = BigDecimal.valueOf(priceSum / sampleCount).setScale(0, RoundingMode.HALF_UP);

        EnrichedCandidate lowestItem = enrichedList.stream()
                .min(Comparator.comparing(e -> e.recordedPrice))
                .orElse(enrichedList.get(0));
        EnrichedCandidate highestItem = enrichedList.stream()
                .max(Comparator.comparing(e -> e.recordedPrice))
                .orElse(enrichedList.get(0));
        Instant latestUpdatedAt = enrichedList.stream()
                .map(e -> e.priceUpdatedAt)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(Instant.now());

        // Nguyên tắc trung thực: Chỉ đủ điều kiện ghi nhận mức thấp nhất nổi bật khi có >= 3 quán trong mẫu
        boolean hasSufficientData = sampleCount >= MIN_SAMPLE_FOR_LOWEST_CLAIM;

        List<DishComparisonItemResponse> responseItems = new ArrayList<>();
        int placesWithPortion = 0;
        Map<String, Integer> portionTierCounts = new HashMap<>();

        for (EnrichedCandidate e : enrichedList) {
            int diffPct = averagePrice.compareTo(BigDecimal.ZERO) > 0
                    ? (int) Math.round(((e.recordedPrice.doubleValue() - averagePrice.doubleValue()) / averagePrice.doubleValue()) * 100.0)
                    : 0;

            String portionTier = classifyPortionTier(e.avgPortionRating, e.portionReviewCount);
            String portionLabel = portionTierLabel(portionTier);
            if (!"UNRATED".equals(portionTier)) {
                placesWithPortion++;
                portionTierCounts.merge(portionLabel, 1, Integer::sum);
            }

            ValueAssessment value = computeValueForMoney(
                    e.recordedPrice.doubleValue(),
                    averagePrice.doubleValue(),
                    e.avgPortionRating,
                    e.avgTasteRating,
                    e.avgPriceRating,
                    e.place.getRating(),
                    diffPct,
                    portionLabel
            );

            boolean isLowest = hasSufficientData
                    && e.recordedPrice.compareTo(lowestItem.recordedPrice) == 0;

            responseItems.add(DishComparisonItemResponse.builder()
                    .placeId(e.place.getPlaceId())
                    .placeName(e.place.getName())
                    .placeAddress(e.place.getAddress())
                    .district(e.place.getDistrict())
                    .placeCoverUrl(resolvePlaceCover(e.place))
                    .isOpenNow(e.place.isOpenNow())
                    .distanceKm(e.distanceKm)
                    .dishId(e.dishId)
                    .matchedDishName(e.matchedDishName)
                    .dishImageUrl(e.dishImageUrl)
                    .recordedPrice(e.recordedPrice)
                    .priceMin(e.priceMin)
                    .priceMax(e.priceMax)
                    .priceSource(e.priceSource)
                    .priceSourceLabel(e.priceSourceLabel)
                    .priceUpdatedAt(e.priceUpdatedAt)
                    .priceFreshness(resolvePriceFreshness(e.priceUpdatedAt))
                    .priceDiffPercent(diffPct)
                    .isLowestRecorded(isLowest)
                    .avgPortionRating(e.avgPortionRating)
                    .portionTier(portionTier)
                    .portionLabel(portionLabel)
                    .portionReviewCount(e.portionReviewCount)
                    .avgTasteRating(e.avgTasteRating)
                    .avgPriceRating(e.avgPriceRating)
                    .placeRating(e.place.getRating())
                    .totalReviews(e.place.getTotalReviews() != null ? e.place.getTotalReviews() : 0)
                    .valueForMoneyScore(value.score)
                    .valueTier(value.tier)
                    .valueLabel(value.label)
                    .valueBreakdownNote(value.note)
                    .build());
        }

        // 4. Sắp xếp kết quả theo lựa chọn của sinh viên
        sortComparisonItems(responseItems, sortBy);

        DishComparisonItemResponse bestValue = responseItems.stream()
                .max(Comparator.comparingInt(it -> it.getValueForMoneyScore() != null ? it.getValueForMoneyScore() : 0))
                .orElse(responseItems.get(0));

        String dominantPortion = portionTierCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Chưa đủ đánh giá khẩu phần");

        String confidenceNote = hasSufficientData
                ? String.format("Tổng hợp từ %d quán quanh khu vực. Giá luôn gắn nguồn và thời điểm cập nhật gần nhất — không khẳng định tuyệt đối ngoài phạm vi dữ liệu đã ghi nhận.", sampleCount)
                : String.format("Mới ghi nhận dữ liệu từ %d quán cho món \"%s\" (cần tối thiểu %d quán để so sánh mức thấp nhất khu vực). Hãy đóng góp thêm review giá thực tế!", sampleCount, cleanQuery, MIN_SAMPLE_FOR_LOWEST_CLAIM);

        return DishComparisonSummaryResponse.builder()
                .query(cleanQuery)
                .sampleCount(sampleCount)
                .averagePrice(averagePrice)
                .lowestRecordedPrice(lowestItem.recordedPrice)
                .lowestRecordedPlaceId(lowestItem.place.getPlaceId())
                .lowestRecordedPlaceName(lowestItem.place.getName())
                .lowestRecordedUpdatedAt(lowestItem.priceUpdatedAt)
                .highestRecordedPrice(highestItem.recordedPrice)
                .latestPriceUpdatedAt(latestUpdatedAt)
                .placesWithPortionReviews(placesWithPortion)
                .dominantPortionLabel(dominantPortion)
                .bestValuePlaceId(bestValue.getPlaceId())
                .bestValuePlaceName(bestValue.getPlaceName())
                .bestValueScore(bestValue.getValueForMoneyScore())
                .hasSufficientDataForLowestClaim(hasSufficientData)
                .dataConfidenceNote(confidenceNote)
                .items(responseItems)
                .build();
    }

    @Transactional(readOnly = true)
    public List<PopularCompareDishResponse> getPopularComparableDishes(String universityId) {
        List<PopularCompareDishResponse> list = new ArrayList<>();
        for (String dish : POPULAR_STUDENT_DISHES) {
            DishComparisonSummaryResponse summary = compareDish(dish, null, null, null, universityId, "value");
            list.add(PopularCompareDishResponse.builder()
                    .keyword(dish)
                    .label(dish)
                    .placeCount(summary.getSampleCount())
                    .avgPrice(summary.getAveragePrice())
                    .minPrice(summary.getLowestRecordedPrice())
                    .latestUpdatedAt(summary.getLatestPriceUpdatedAt())
                    .build());
        }
        list.sort((a, b) -> Integer.compare(
                b.getPlaceCount() != null ? b.getPlaceCount() : 0,
                a.getPlaceCount() != null ? a.getPlaceCount() : 0
        ));
        return list;
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private void sortComparisonItems(List<DishComparisonItemResponse> items, String sortBy) {
        String mode = sortBy != null ? sortBy.trim().toLowerCase(Locale.ROOT) : "value";
        switch (mode) {
            case "price_asc":
                items.sort(Comparator
                        .comparing(DishComparisonItemResponse::getRecordedPrice, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Comparator.comparingInt((DishComparisonItemResponse i) -> i.getValueForMoneyScore() != null ? i.getValueForMoneyScore() : 0).reversed()));
                break;
            case "portion_desc":
                items.sort((a, b) -> {
                    double pa = a.getAvgPortionRating() != null ? a.getAvgPortionRating().doubleValue() : 0.0;
                    double pb = b.getAvgPortionRating() != null ? b.getAvgPortionRating().doubleValue() : 0.0;
                    int cmp = Double.compare(pb, pa);
                    if (cmp != 0) return cmp;
                    return Integer.compare(
                            b.getValueForMoneyScore() != null ? b.getValueForMoneyScore() : 0,
                            a.getValueForMoneyScore() != null ? a.getValueForMoneyScore() : 0
                    );
                });
                break;
            case "distance":
                items.sort(Comparator.comparing(
                        DishComparisonItemResponse::getDistanceKm,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ));
                break;
            case "freshness":
                items.sort(Comparator.comparing(
                        DishComparisonItemResponse::getPriceUpdatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ));
                break;
            case "value":
            default:
                items.sort((a, b) -> {
                    int cmp = Integer.compare(
                            b.getValueForMoneyScore() != null ? b.getValueForMoneyScore() : 0,
                            a.getValueForMoneyScore() != null ? a.getValueForMoneyScore() : 0
                    );
                    if (cmp != 0) return cmp;
                    return Comparator.nullsLast(BigDecimal::compareTo).compare(a.getRecordedPrice(), b.getRecordedPrice());
                });
                break;
        }
    }

    private ValueAssessment computeValueForMoney(
            double price,
            double avgPrice,
            BigDecimal avgPortion,
            BigDecimal avgTaste,
            BigDecimal avgPriceRating,
            BigDecimal placeRating,
            int diffPct,
            String portionLabel
    ) {
        // 1. Price competitiveness (0..40 pts)
        double ratio = avgPrice > 0 ? (price / avgPrice) : 1.0;
        double priceComponent = Math.max(8.0, Math.min(40.0, 28.0 + (1.0 - ratio) * 40.0));

        // 2. Portion generosity (0..25 pts)
        double portionVal = avgPortion != null ? avgPortion.doubleValue() : 3.5;
        double portionComponent = (portionVal / 5.0) * 25.0;

        // 3. Quality / Taste / Overall Rating (0..25 pts)
        double qualityBase = avgTaste != null
                ? avgTaste.doubleValue()
                : (placeRating != null && placeRating.doubleValue() > 0 ? placeRating.doubleValue() : 4.0);
        double qualityComponent = (qualityBase / 5.0) * 25.0;

        // 4. Student price-fairness sentiment (0..10 pts)
        double fairnessBase = avgPriceRating != null ? avgPriceRating.doubleValue() : (ratio <= 1.0 ? 4.2 : 3.6);
        double fairnessComponent = (fairnessBase / 5.0) * 10.0;

        int score = (int) Math.round(Math.max(10.0, Math.min(99.0,
                priceComponent + portionComponent + qualityComponent + fairnessComponent)));

        String tier;
        String label;
        if (score >= 80) {
            tier = "EXCELLENT";
            label = "Rất đáng tiền";
        } else if (score >= 68) {
            tier = "GOOD";
            label = "Đáng tiền";
        } else if (score >= 55) {
            tier = "FAIR";
            label = "Hợp lý";
        } else {
            tier = "LOW";
            label = "Cân nhắc";
        }

        List<String> notes = new ArrayList<>();
        if (diffPct <= -5) {
            notes.add("rẻ hơn " + Math.abs(diffPct) + "% so với TB");
        } else if (diffPct >= 8) {
            notes.add("cao hơn " + diffPct + "% so với TB");
        } else {
            notes.add("sát mức giá TB khu vực");
        }
        if (avgPortion != null) {
            notes.add(portionLabel.toLowerCase(Locale.ROOT) + " (" + avgPortion + "/5)");
        }
        if (qualityBase > 0) {
            notes.add("đánh giá " + BigDecimal.valueOf(qualityBase).setScale(1, RoundingMode.HALF_UP) + "★");
        }
        return new ValueAssessment(score, tier, label, String.join(" · ", notes));
    }

    private String classifyPortionTier(BigDecimal avgPortion, int count) {
        if (avgPortion == null || count <= 0) return "UNRATED";
        double val = avgPortion.doubleValue();
        if (val >= 4.3) return "LARGE";
        if (val >= 3.3) return "MEDIUM";
        return "SMALL";
    }

    private String portionTierLabel(String tier) {
        switch (tier) {
            case "LARGE":
                return "Khẩu phần lớn";
            case "MEDIUM":
                return "Khẩu phần vừa";
            case "SMALL":
                return "Khẩu phần ít";
            default:
                return "Chưa đủ đánh giá khẩu phần";
        }
    }

    private String resolvePriceFreshness(Instant updatedAt) {
        if (updatedAt == null) return "NEEDS_UPDATE";
        long days = Duration.between(updatedAt, Instant.now()).toDays();
        if (days <= 14) return "FRESH";
        if (days <= 60) return "RECENT";
        return "NEEDS_UPDATE";
    }

    private boolean matchesScope(Restaurant place, String universityId, Double lat, Double lng, Double radiusKm) {
        if (universityId != null && (place.getUniversity() == null || !universityId.equals(place.getUniversity().getId()))) {
            return false;
        }
        if (radiusKm != null && radiusKm > 0 && lat != null && lng != null) {
            Double dist = computeDistanceKm(lat, lng, place);
            if (dist != null && dist > radiusKm) {
                return false;
            }
        }
        return true;
    }

    private Double computeDistanceKm(Double lat, Double lng, Restaurant place) {
        if (lat == null || lng == null || place.getLatitude() == null || place.getLongitude() == null) {
            return null;
        }
        double lat1 = Math.toRadians(lat);
        double lat2 = Math.toRadians(place.getLatitude().doubleValue());
        double dLat = lat2 - lat1;
        double dLng = Math.toRadians(place.getLongitude().doubleValue() - lng);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double km = 6371.0 * c;
        return Math.round(km * 100.0) / 100.0;
    }

    private BigDecimal resolvePlaceRepresentativePrice(Restaurant place) {
        if (place.getAvgPricePerPerson() != null && place.getAvgPricePerPerson().compareTo(BigDecimal.ZERO) > 0) {
            return place.getAvgPricePerPerson();
        }
        BigDecimal min = place.getMinPrice();
        BigDecimal max = place.getMaxPrice();
        if (min != null && min.compareTo(BigDecimal.ZERO) > 0 && max != null && max.compareTo(BigDecimal.ZERO) > 0) {
            return min.add(max).divide(new BigDecimal("2"), 0, RoundingMode.HALF_UP);
        }
        if (min != null && min.compareTo(BigDecimal.ZERO) > 0) return min;
        if (max != null && max.compareTo(BigDecimal.ZERO) > 0) return max;
        return null;
    }

    private String resolvePlaceCover(Restaurant r) {
        if (r.getCoverUrl() != null && !r.getCoverUrl().isBlank()) return r.getCoverUrl().trim();
        if (r.getAvatarUrl() != null && !r.getAvatarUrl().isBlank()) return r.getAvatarUrl().trim();
        List<String> photos = parseJsonList(r.getPhotos());
        return photos.isEmpty() ? null : photos.get(0);
    }

    private String findMatchingDishInList(List<String> dishes, String normQuery, List<String> tokens) {
        if (dishes == null) return null;
        for (String dish : dishes) {
            if (dish != null && matchesDishQuery(normalizeVietnamese(dish), normQuery, tokens)) {
                return dish;
            }
        }
        return null;
    }

    private boolean matchesDishQuery(String normalizedText, String normQuery, List<String> tokens) {
        if (normalizedText == null || normalizedText.isBlank()) return false;
        if (normQuery.isBlank()) return true;
        if (normalizedText.contains(normQuery)) return true;
        if (tokens.isEmpty()) return false;
        for (String t : tokens) {
            if (!normalizedText.contains(t)) return false;
        }
        return true;
    }

    private List<String> tokenize(String normalized) {
        if (normalized == null || normalized.isBlank()) return Collections.emptyList();
        return Arrays.stream(normalized.split("\\s+"))
                .map(String::trim)
                .filter(s -> s.length() >= 2)
                .collect(Collectors.toList());
    }

    private String normalizeVietnamese(String input) {
        if (input == null) return "";
        String lower = input.toLowerCase(Locale.ROOT)
                .replace('đ', 'd')
                .replace('Đ', 'd');
        String decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private List<String> parseJsonList(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private record Candidate(
            Restaurant place,
            String dishId,
            String matchedDishName,
            String dishImageUrl,
            BigDecimal recordedPrice,
            BigDecimal priceMin,
            BigDecimal priceMax,
            String priceSource,
            String priceSourceLabel,
            Instant priceUpdatedAt,
            int priority
    ) {}

    private record EnrichedCandidate(
            Restaurant place,
            String dishId,
            String matchedDishName,
            String dishImageUrl,
            BigDecimal recordedPrice,
            BigDecimal priceMin,
            BigDecimal priceMax,
            String priceSource,
            String priceSourceLabel,
            Instant priceUpdatedAt,
            Double distanceKm,
            BigDecimal avgPortionRating,
            int portionReviewCount,
            BigDecimal avgTasteRating,
            BigDecimal avgPriceRating
    ) {}

    private record ValueAssessment(int score, String tier, String label, String note) {}
}
