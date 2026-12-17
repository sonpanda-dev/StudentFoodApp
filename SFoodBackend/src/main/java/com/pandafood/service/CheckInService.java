package com.pandafood.service;

import com.pandafood.entity.CheckIn;
import com.pandafood.entity.Restaurant;
import com.pandafood.entity.University;
import com.pandafood.entity.User;
import com.pandafood.repository.CheckInRepository;
import com.pandafood.repository.RestaurantRepository;
import com.pandafood.repository.ReviewRepository;
import com.pandafood.repository.UniversityRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CheckInService {

    private final CheckInRepository checkInRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReviewRepository reviewRepository;
    private final UniversityRepository universityRepository;
    private final StudentProfileService studentProfileService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Transactional
    public CheckIn checkIn(String userId, String placeId, Map<String, Object> request) {
        if (userId != null && !userId.isBlank() && !"anonymous".equalsIgnoreCase(userId)) {
            Optional<CheckIn> latestCheckIn = checkInRepository.findFirstByUserIdAndPlaceIdOrderByCreatedAtDesc(userId, placeId);
            if (latestCheckIn.isPresent() && latestCheckIn.get().getCreatedAt() != null) {
                long minutesSince = java.time.Duration.between(latestCheckIn.get().getCreatedAt(), Instant.now()).toMinutes();
                if (minutesSince < 120) {
                    throw new com.pandafood.common.AppException(com.pandafood.common.ErrorCode.CHECKIN_TOO_FREQUENT);
                }
            }
        }

        String note = request.get("note") != null ? String.valueOf(request.get("note")) : "";
        String photoUrl = request.get("photoUrl") != null ? String.valueOf(request.get("photoUrl")) : "";
        String placeName = request.get("placeName") != null ? String.valueOf(request.get("placeName")) : "";

        String userName = "Sinh viên";
        String userAvatar = null;
        if (userId != null && !userId.isBlank() && !"anonymous".equalsIgnoreCase(userId)) {
            Optional<User> uOpt = userRepository.findById(userId);
            if (uOpt.isPresent()) {
                userName = uOpt.get().getFullName() != null ? uOpt.get().getFullName() : uOpt.get().getUsername();
                userAvatar = uOpt.get().getAvatarUrl();
            }
        }

        Double userLat = parseDouble(request.get("latitude"));
        Double userLng = parseDouble(request.get("longitude"));

        Optional<Restaurant> restOpt = restaurantRepository.findById(placeId);
        if (restOpt.isPresent()) {
            Restaurant r = restOpt.get();
            // Chống spam check-in từ xa khi client gửi kèm tọa độ GPS
            if (userLat != null && userLng != null && r.getLatitude() != null && r.getLongitude() != null) {
                double distanceMeters = haversineMeters(
                        userLat, userLng,
                        r.getLatitude().doubleValue(), r.getLongitude().doubleValue()
                );
                if (distanceMeters > 1000.0) {
                    throw new com.pandafood.common.AppException(com.pandafood.common.ErrorCode.CHECKIN_TOO_FAR);
                }
            }
            if (placeName == null || placeName.isBlank()) {
                placeName = r.getName();
            }
            r.setCheckInCount((r.getCheckInCount() != null ? r.getCheckInCount() : 0) + 1);
            restaurantRepository.save(r);
            try {
                redisTemplate.delete("places:detail:" + placeId);
            } catch (Exception e) {
                log.warn("Could not evict place detail cache for {}: {}", placeId, e.getMessage());
            }
        }

        CheckIn checkIn = CheckIn.builder()
                .checkinId(UUID.randomUUID().toString())
                .placeId(placeId)
                .userId(userId != null && !userId.isBlank() ? userId : "anonymous")
                .userName(userName)
                .userAvatar(userAvatar)
                .placeName(placeName)
                .note(note)
                .photoUrl(photoUrl)
                .latitude(userLat != null ? java.math.BigDecimal.valueOf(userLat) : null)
                .longitude(userLng != null ? java.math.BigDecimal.valueOf(userLng) : null)
                .createdAt(Instant.now())
                .build();

        CheckIn saved = checkInRepository.save(checkIn);

        if (userId != null && !userId.isBlank() && !"anonymous".equalsIgnoreCase(userId)) {
            studentProfileService.awardPoints(
                    userId,
                    5,
                    "CHECK_IN",
                    "Check-in tại " + (placeName != null && !placeName.isBlank() ? placeName : placeId),
                    saved.getCheckinId()
            );
        }

        return saved;
    }

    @Transactional(readOnly = true)
    public List<CheckIn> getCheckInsByPlace(String placeId) {
        return checkInRepository.findByPlaceIdOrderByCreatedAtDesc(placeId);
    }

    @Transactional(readOnly = true)
    public List<CheckIn> getCheckInsByUser(String userId) {
        return checkInRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getPlaceCheckInStats(String placeId, String userId) {
        Map<String, Object> stats = new HashMap<>();
        long totalPlace = checkInRepository.countByPlaceId(placeId);
        stats.put("totalCheckIns", totalPlace);
        if (userId != null && !userId.isEmpty()) {
            long userPlace = checkInRepository.countByUserIdAndPlaceId(userId, placeId);
            stats.put("userCheckIns", userPlace);
        } else {
            stats.put("userCheckIns", 0);
        }
        Map<String, Object> territory = getPlaceCampusTerritory(placeId);
        stats.put("dominantUniversity", territory.get("dominantUniversity"));
        stats.put("campusBreakdown", territory.get("campusBreakdown"));
        return stats;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getPlaceCampusTerritory(String placeId) {
        Instant since = Instant.now().minus(java.time.Duration.ofDays(30));

        Map<String, Integer> checkInMap = toCountMap(checkInRepository.countPlaceCheckInsByUniversitySince(placeId, since));
        Map<String, Integer> reviewMap = toCountMap(reviewRepository.countPlaceReviewsByUniversitySince(placeId, since));

        Set<String> uniIds = new HashSet<>();
        uniIds.addAll(checkInMap.keySet());
        uniIds.addAll(reviewMap.keySet());

        Map<String, University> uniEntityMap = new HashMap<>();
        if (!uniIds.isEmpty()) {
            for (University u : universityRepository.findAllById(uniIds)) {
                uniEntityMap.put(u.getId(), u);
            }
        }

        List<Map<String, Object>> breakdown = new ArrayList<>();
        for (String uniId : uniIds) {
            int checkIns = checkInMap.getOrDefault(uniId, 0);
            int reviews = reviewMap.getOrDefault(uniId, 0);
            int score = checkIns * 5 + reviews * 15;
            if (score <= 0) continue;

            University u = uniEntityMap.get(uniId);
            Map<String, Object> entry = new HashMap<>();
            entry.put("universityId", uniId);
            entry.put("name", u != null ? u.getName() : uniId);
            entry.put("shortName", (u != null && u.getShortName() != null && !u.getShortName().isBlank()) ? u.getShortName() : (u != null ? u.getName() : uniId));
            entry.put("logoUrl", u != null ? u.getLogoUrl() : null);
            entry.put("checkInCount", checkIns);
            entry.put("reviewCount", reviews);
            entry.put("activityScore", score);
            breakdown.add(entry);
        }

        breakdown.sort((a, b) -> Integer.compare((Integer) b.get("activityScore"), (Integer) a.get("activityScore")));
        List<Map<String, Object>> topBreakdown = breakdown.size() > 3 ? new ArrayList<>(breakdown.subList(0, 3)) : breakdown;

        Map<String, Object> dominant = null;
        if (!topBreakdown.isEmpty()) {
            dominant = new HashMap<>(topBreakdown.get(0));
            if (topBreakdown.size() > 1) {
                Map<String, Object> runnerUp = topBreakdown.get(1);
                int lead = (Integer) dominant.get("activityScore") - (Integer) runnerUp.get("activityScore");
                dominant.put("runnerUpShortName", runnerUp.get("shortName"));
                dominant.put("pointsToFlip", lead + 1);
            } else {
                dominant.put("runnerUpShortName", null);
                dominant.put("pointsToFlip", (Integer) dominant.get("activityScore") + 1);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("placeId", placeId);
        result.put("windowDays", 30);
        result.put("dominantUniversity", dominant);
        result.put("campusBreakdown", topBreakdown);
        return result;
    }

    private Map<String, Integer> toCountMap(List<Object[]> rows) {
        Map<String, Integer> map = new HashMap<>();
        if (rows == null) return map;
        for (Object[] row : rows) {
            if (row != null && row.length >= 2 && row[0] != null && row[1] instanceof Number) {
                map.put(String.valueOf(row[0]), ((Number) row[1]).intValue());
            }
        }
        return map;
    }

    private Double parseDouble(Object value) {
        if (value instanceof Number) return ((Number) value).doubleValue();
        if (value == null) return null;
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private double haversineMeters(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
