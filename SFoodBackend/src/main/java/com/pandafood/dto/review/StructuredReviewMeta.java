package com.pandafood.dto.review;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

/**
 * Helper lưu trữ & trích xuất dữ liệu review sinh viên có cấu trúc mở rộng
 * (khẩu phần, vệ sinh, hình thức trải nghiệm, thời điểm trải nghiệm, ngày đi ăn)
 * vào cột JSON `ordered_items` hiện hữu để tương thích 100% với `ddl-auto: validate`
 * trên production MySQL mà không gây downtime schema.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class StructuredReviewMeta {

    public static final String META_PREFIX = "__sf_meta__:";

    public static final Set<String> VALID_DINING_MODES = Set.of("DINE_IN", "TAKEAWAY", "DELIVERY");
    public static final Set<String> VALID_TIME_SLOTS = Set.of("MORNING", "NOON", "EVENING", "LATE_NIGHT");

    private BigDecimal portionRating;
    private BigDecimal hygieneRating;
    private String diningMode;     // DINE_IN | TAKEAWAY | DELIVERY
    private String visitTimeSlot;  // MORNING | NOON | EVENING | LATE_NIGHT
    private String visitedAt;      // ISO yyyy-MM-dd

    public boolean isEmpty() {
        return portionRating == null
                && hygieneRating == null
                && (diningMode == null || diningMode.isBlank())
                && (visitTimeSlot == null || visitTimeSlot.isBlank())
                && (visitedAt == null || visitedAt.isBlank());
    }

    public static String normalizeDiningMode(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String upper = raw.trim().toUpperCase(Locale.ROOT);
        return VALID_DINING_MODES.contains(upper) ? upper : null;
    }

    public static String normalizeVisitTimeSlot(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String upper = raw.trim().toUpperCase(Locale.ROOT);
        return VALID_TIME_SLOTS.contains(upper) ? upper : null;
    }

    public static String normalizeVisitedAt(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String trimmed = raw.trim();
        try {
            LocalDate parsed = LocalDate.parse(trimmed.length() >= 10 ? trimmed.substring(0, 10) : trimmed);
            LocalDate today = LocalDate.now();
            if (parsed.isAfter(today)) {
                return today.toString();
            }
            if (parsed.isBefore(today.minusYears(2))) {
                return today.minusYears(2).toString();
            }
            return parsed.toString();
        } catch (Exception e) {
            return null;
        }
    }

    public static BigDecimal normalizeHalfStep(BigDecimal value) {
        if (value == null) return null;
        double doubled = Math.round(value.doubleValue() * 2.0) / 2.0;
        double clamped = Math.max(1.0, Math.min(5.0, doubled));
        return BigDecimal.valueOf(clamped).setScale(1, RoundingMode.HALF_UP);
    }

    @Getter
    @AllArgsConstructor
    public static class ParsedOrderedItems {
        private final List<String> dishes;
        private final StructuredReviewMeta meta;
    }

    public static ParsedOrderedItems extractFromOrderedItems(List<String> rawItems, ObjectMapper objectMapper) {
        List<String> cleanDishes = new ArrayList<>();
        StructuredReviewMeta extractedMeta = new StructuredReviewMeta();

        if (rawItems != null) {
            for (String item : rawItems) {
                if (item == null || item.isBlank()) continue;
                String trimmed = item.trim();
                if (trimmed.startsWith(META_PREFIX)) {
                    String json = trimmed.substring(META_PREFIX.length()).trim();
                    try {
                        StructuredReviewMeta parsed = objectMapper.readValue(json, StructuredReviewMeta.class);
                        if (parsed != null) {
                            if (parsed.getPortionRating() != null) {
                                extractedMeta.setPortionRating(normalizeHalfStep(parsed.getPortionRating()));
                            }
                            if (parsed.getHygieneRating() != null) {
                                extractedMeta.setHygieneRating(normalizeHalfStep(parsed.getHygieneRating()));
                            }
                            if (parsed.getDiningMode() != null) {
                                extractedMeta.setDiningMode(normalizeDiningMode(parsed.getDiningMode()));
                            }
                            if (parsed.getVisitTimeSlot() != null) {
                                extractedMeta.setVisitTimeSlot(normalizeVisitTimeSlot(parsed.getVisitTimeSlot()));
                            }
                            if (parsed.getVisitedAt() != null) {
                                extractedMeta.setVisitedAt(normalizeVisitedAt(parsed.getVisitedAt()));
                            }
                        }
                    } catch (Exception ignored) {
                        // Ignore malformed meta token
                    }
                } else {
                    String cleanedDish = trimmed.length() > 80 ? trimmed.substring(0, 80) : trimmed;
                    if (!cleanDishes.contains(cleanedDish) && cleanDishes.size() < 8) {
                        cleanDishes.add(cleanedDish);
                    }
                }
            }
        }
        return new ParsedOrderedItems(cleanDishes, extractedMeta);
    }

    public static List<String> encodeIntoOrderedItems(
            List<String> dishes,
            StructuredReviewMeta meta,
            ObjectMapper objectMapper
    ) {
        List<String> result = new ArrayList<>();
        if (dishes != null) {
            for (String dish : dishes) {
                if (dish == null || dish.isBlank()) continue;
                String trimmed = dish.trim();
                if (trimmed.startsWith(META_PREFIX)) continue;
                String cleaned = trimmed.length() > 80 ? trimmed.substring(0, 80) : trimmed;
                if (!result.contains(cleaned) && result.size() < 8) {
                    result.add(cleaned);
                }
            }
        }
        if (meta != null && !meta.isEmpty()) {
            try {
                String json = objectMapper.writeValueAsString(meta);
                result.add(META_PREFIX + json);
            } catch (Exception ignored) {
                // Keep dishes only if serialization fails
            }
        }
        return result;
    }

    @Getter
    @AllArgsConstructor
    public static class TrustAssessment {
        private final int score;
        private final String level; // HIGH | MEDIUM | STANDARD
        private final List<String> badges;
    }

    public static TrustAssessment evaluateTrust(
            boolean isVerifiedCheckin,
            List<String> mediaUrls,
            BigDecimal spentAmount,
            List<String> cleanDishes,
            BigDecimal tasteRating,
            BigDecimal portionRating,
            BigDecimal hygieneRating,
            BigDecimal serviceRating,
            BigDecimal spaceRating,
            BigDecimal priceRating,
            String diningMode,
            String visitTimeSlot,
            String content,
            boolean hasUniversity
    ) {
        int score = 15; // Base score for authenticated student account
        List<String> badges = new ArrayList<>();

        boolean hasPhoto = mediaUrls != null && !mediaUrls.isEmpty();
        boolean hasPrice = spentAmount != null && spentAmount.compareTo(new BigDecimal("5000")) >= 0;
        boolean hasDish = cleanDishes != null && !cleanDishes.isEmpty();

        int criteriaCount = 0;
        if (tasteRating != null) criteriaCount++;
        if (portionRating != null) criteriaCount++;
        if (hygieneRating != null) criteriaCount++;
        if (serviceRating != null) criteriaCount++;
        if (spaceRating != null) criteriaCount++;
        if (priceRating != null) criteriaCount++;

        if (isVerifiedCheckin) {
            score += 25;
            badges.add("VERIFIED_CHECKIN");
        }
        if (hasPhoto) {
            score += 22;
            badges.add("REAL_PHOTO");
        }
        if (hasPrice) {
            score += 12;
            badges.add("VERIFIED_PRICE");
        }
        if (hasDish) {
            score += 4;
        }
        if (criteriaCount >= 4) {
            score += 10;
            badges.add("DETAILED_CRITERIA");
        }
        if (diningMode != null || visitTimeSlot != null) {
            score += 4;
        }
        if (content != null && content.trim().length() >= 50) {
            score += 5;
        }
        if (hasUniversity) {
            score += 3;
        }

        int finalScore = Math.min(100, score);
        boolean verifiedExperience = isVerifiedCheckin || (hasPhoto && hasPrice && criteriaCount >= 4);
        if (verifiedExperience && !badges.contains("VERIFIED_EXPERIENCE")) {
            badges.add(0, "VERIFIED_EXPERIENCE");
        }

        String level = finalScore >= 75 ? "HIGH" : (finalScore >= 45 ? "MEDIUM" : "STANDARD");
        return new TrustAssessment(finalScore, level, badges);
    }
}
