package com.pandafood.service;

import com.pandafood.entity.MenuItem;
import com.pandafood.entity.Restaurant;
import com.pandafood.repository.CheckInRepository;
import com.pandafood.repository.MenuItemRepository;
import com.pandafood.repository.RestaurantRepository;
import com.pandafood.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrendingService {

    private final RestaurantRepository restaurantRepository;
    private final ReviewRepository reviewRepository;
    private final CheckInRepository checkInRepository;
    private final MenuItemRepository menuItemRepository;

    private static final int CANDIDATE_POOL_SIZE = 200;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTrendingPlaces(String universityId, String period, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 20);
        Instant since = sinceForPeriod(period);

        List<Restaurant> places;
        if (StringUtils.hasText(universityId)) {
            places = restaurantRepository
                    .findByUniversityIdAndActiveTrue(universityId.trim(), PageRequest.of(0, CANDIDATE_POOL_SIZE))
                    .getContent()
                    .stream()
                    .filter(r -> "APPROVED".equalsIgnoreCase(r.getVerificationStatus()))
                    .collect(Collectors.toList());
            if (places.isEmpty()) {
                places = restaurantRepository
                        .findByActiveTrueOrderByRatingDesc(PageRequest.of(0, CANDIDATE_POOL_SIZE))
                        .getContent()
                        .stream()
                        .filter(r -> "APPROVED".equalsIgnoreCase(r.getVerificationStatus()))
                        .collect(Collectors.toList());
            }
        } else {
            places = restaurantRepository
                    .findByActiveTrueOrderByRatingDesc(PageRequest.of(0, CANDIDATE_POOL_SIZE))
                    .getContent()
                    .stream()
                    .filter(r -> "APPROVED".equalsIgnoreCase(r.getVerificationStatus()))
                    .collect(Collectors.toList());
        }

        Map<String, Long> recentReviews = toCountMap(reviewRepository.countActiveReviewsByPlaceSince(since));
        Map<String, Long> recentCheckIns = toCountMap(checkInRepository.countCheckInsByPlaceSince(since));

        record Scored(Restaurant r, double score, long rv, long ci) {}

        List<Scored> scored = places.stream()
                .map(r -> {
                    long rv = recentReviews.getOrDefault(r.getPlaceId(), 0L);
                    long ci = recentCheckIns.getOrDefault(r.getPlaceId(), 0L);
                    double score = rv * 3.0 + ci * 2.0
                            + (r.getRating() != null ? r.getRating().doubleValue() : 0) * 10.0
                            + Math.log1p(r.getTotalReviews() != null ? r.getTotalReviews() : 0);
                    return new Scored(r, score, rv, ci);
                })
                .sorted(Comparator.comparingDouble(Scored::score).reversed())
                .limit(safeLimit)
                .collect(Collectors.toList());

        List<Map<String, Object>> result = new ArrayList<>();
        for (Scored s : scored) {
            Restaurant r = s.r();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("placeId", r.getPlaceId());
            m.put("name", r.getName());
            m.put("address", r.getAddress());
            m.put("latitude", r.getLatitude());
            m.put("longitude", r.getLongitude());
            m.put("rating", r.getRating());
            m.put("totalReviews", r.getTotalReviews());
            m.put("checkInCount", r.getCheckInCount());
            m.put("cuisine", r.getCuisine());
            m.put("type", r.getType());
            m.put("priceMin", r.getMinPrice());
            m.put("priceMax", r.getMaxPrice());
            String coverUrl = StringUtils.hasText(r.getCoverUrl())
                    ? r.getCoverUrl().trim()
                    : StringUtils.hasText(r.getAvatarUrl())
                            ? r.getAvatarUrl().trim()
                            : firstPhoto(r.getPhotos());
            m.put("coverPhotoUrl", coverUrl);
            m.put("score", Math.round(s.score() * 10.0) / 10.0);
            m.put("reason", buildReason(s.rv(), s.ci(), period));
            result.add(m);
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTrendingDishes(String universityId, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 20);
        String uniId = StringUtils.hasText(universityId) ? universityId.trim() : null;

        List<MenuItem> items = menuItemRepository.findTopTrending(uniId, PageRequest.of(0, safeLimit));
        if (items.isEmpty() && uniId != null) {
            items = menuItemRepository.findTopTrending(null, PageRequest.of(0, safeLimit));
        }
        return items.stream()
                .map(this::toDishMap)
                .collect(Collectors.toList());
    }

    private Map<String, Object> toDishMap(MenuItem m) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("itemId", m.getItemId());
        map.put("name", m.getName());
        map.put("placeId", m.getPlaceId());
        map.put("placeName", m.getRestaurant() != null ? m.getRestaurant().getName() : null);
        map.put("price", m.getPrice());
        map.put("imageUrl", m.getImageUrl());
        map.put("recommendCount", m.getRecommendCount() != null ? m.getRecommendCount() : 0);
        map.put("soldCount", m.getSoldCount() != null ? m.getSoldCount() : 0);
        map.put("mentionCount", (m.getRecommendCount() != null ? m.getRecommendCount() : 0)
                + (m.getSoldCount() != null ? m.getSoldCount() : 0));
        return map;
    }

    private Map<String, Long> toCountMap(List<Object[]> rows) {
        Map<String, Long> map = new HashMap<>();
        for (Object[] row : rows) {
            if (row != null && row.length >= 2 && row[0] != null && row[1] instanceof Number n) {
                map.put(row[0].toString(), n.longValue());
            }
        }
        return map;
    }

    private Instant sinceForPeriod(String period) {
        String p = period != null ? period.trim().toLowerCase(Locale.ROOT) : "7d";
        if (p.endsWith("h")) {
            try {
                return Instant.now().minus(Duration.ofHours(Long.parseLong(p.substring(0, p.length() - 1))));
            } catch (NumberFormatException ignored) {}
        }
        if (p.endsWith("d")) {
            try {
                return Instant.now().minus(Duration.ofDays(Long.parseLong(p.substring(0, p.length() - 1))));
            } catch (NumberFormatException ignored) {}
        }
        return Instant.now().minus(Duration.ofDays(7));
    }

    private String buildReason(long recentReviews, long recentCheckIns, String period) {
        String window = period != null ? period : "7d";
        if (recentReviews > 0) {
            return String.format("%d đánh giá mới trong %s", recentReviews, window);
        }
        if (recentCheckIns > 0) {
            return String.format("%d lượt check-in mới trong %s", recentCheckIns, window);
        }
        return "Được đánh giá cao bởi cộng đồng sinh viên";
    }

    private String firstPhoto(String photosJson) {
        if (photosJson == null || photosJson.isBlank()) {
            return null;
        }
        String s = photosJson.trim();
        if (s.startsWith("[") && s.endsWith("]")) {
            s = s.substring(1, s.length() - 1).trim();
            if (s.startsWith(",")) s = s.substring(1);
        }
        int comma = s.indexOf(',');
        if (comma > 0) s = s.substring(0, comma);
        return s.replace("\"", "").replace("'", "").trim();
    }
}
