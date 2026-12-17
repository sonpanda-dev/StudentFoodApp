package com.pandafood.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.dto.leaderboard.*;
import com.pandafood.entity.*;
import com.pandafood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaderboardService {

    private final StudentProfileRepository studentProfileRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReviewRepository reviewRepository;
    private final PostRepository postRepository;
    private final UniversityRepository universityRepository;
    private final UserRepository userRepository;
    private final WeeklyLeaderboardRepository weeklyLeaderboardRepository;
    private final CheckInRepository checkInRepository;
    private final FavoriteRepository favoriteRepository;
    private final CommentRepository commentRepository;
    private final PlaceContributionRepository placeContributionRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<UserLeaderboardResponse> getUserLeaderboard(int limit) {
        Page<StudentProfile> profiles = studentProfileRepository.findAllByOrderByRewardPointsDescTotalReviewsDesc(
                PageRequest.of(0, Math.min(limit, 50))
        );

        List<UserLeaderboardResponse> list = new ArrayList<>();
        int rank = 1;
        for (StudentProfile sp : profiles.getContent()) {
            User u = sp.getUser();
            String userName = u != null ? u.getFullName() : "Sinh viên PandaFood";
            String avatarUrl = u != null ? u.getAvatarUrl() : null;
            String uniName = (u != null && u.getUniversity() != null) ? u.getUniversity().getName() : "Đại học";

            int reviews = sp.getTotalReviews() != null ? sp.getTotalReviews() : 0;
            int points = sp.getRewardPoints() != null ? sp.getRewardPoints() : 0;
            int checkIns = checkInRepository.findByUserIdOrderByCreatedAtDesc(sp.getUserId()).size();
            double score = points > 0 ? points : (reviews * 20.0 + checkIns * 5.0 + 40.0);

            list.add(UserLeaderboardResponse.builder()
                    .rank(rank++)
                    .userId(sp.getUserId())
                    .userName(userName)
                    .avatarUrl(avatarUrl)
                    .university(uniName)
                    .score(score)
                    .reviewCount(reviews)
                    .weeklyReviewCount(Math.max(1, reviews / 3))
                    .averageReviewRating(4.8f)
                    .likeCount(reviews * 5)
                    .approvedPhotoCount(reviews * 2)
                    .checkInCount(checkIns)
                    .streak(Math.min(Math.max(reviews, checkIns), 7))
                    .featuredReview("Đánh giá nổi bật về ẩm thực sinh viên")
                    .featuredPost("Bài viết chia sẻ ẩm thực")
                    .featuredPlace("Quán ăn yêu thích quanh trường")
                    .build());
        }
        return list;
    }

    @Transactional(readOnly = true)
    public List<PlaceLeaderboardResponse> getPlaceLeaderboard(int limit, String universityId) {
        Page<Restaurant> restaurants = restaurantRepository.findByActiveTrueAndVerificationStatusOrderByRatingDesc(
                "APPROVED", PageRequest.of(0, Math.min(limit, 50))
        );

        List<PlaceLeaderboardResponse> list = new ArrayList<>();
        int rank = 1;
        for (Restaurant r : restaurants.getContent()) {
            if (universityId != null && !universityId.isBlank() && r.getUniversity() != null) {
                if (!r.getUniversity().getId().equalsIgnoreCase(universityId)) {
                    continue;
                }
            }
            double rating = r.getRating() != null ? r.getRating().doubleValue() : 5.0;
            int totalReviews = r.getTotalReviews() != null ? r.getTotalReviews() : 0;
            int favoriteCount = (int) favoriteRepository.countByTargetIdAndTargetType(r.getPlaceId(), "PLACE");
            int checkIns = r.getCheckInCount() != null ? r.getCheckInCount() : (int) checkInRepository.countByPlaceId(r.getPlaceId());
            int weeklyReviews = Math.max(1, totalReviews / 4);
            double score = (rating * 20.0) + (totalReviews * 5.0) + (favoriteCount * 2.0) + checkIns;

            String uniName = r.getUniversity() != null ? ("Gần trường " + r.getUniversity().getName()) : "Gần trường đại học";
            String imageUrl = extractFirstPhoto(r.getPhotos());

            list.add(PlaceLeaderboardResponse.builder()
                    .rank(rank++)
                    .restaurantId(r.getPlaceId())
                    .restaurantName(r.getName())
                    .imageUrl(imageUrl)
                    .score(score)
                    .averageRating(rating)
                    .reviewCount(totalReviews)
                    .weeklyReviewCount(weeklyReviews)
                    .favoriteCount(favoriteCount)
                    .viewCount(Math.max(totalReviews * 10, checkIns * 5))
                    .universityNearby(uniName)
                    .distanceDisplay("Quanh khu vực")
                    .universityId(r.getUniversity() != null ? r.getUniversity().getId() : null)
                    .address(r.getAddress())
                    .build());
        }
        return list;
    }

    @Transactional(readOnly = true)
    public List<ReviewLeaderboardResponse> getReviewLeaderboard(int limit) {
        Page<Review> reviews = reviewRepository.findByActiveTrueOrderByLikeCountDesc(
                PageRequest.of(0, Math.min(limit, 50))
        );

        List<ReviewLeaderboardResponse> list = new ArrayList<>();
        int rank = 1;
        for (Review r : reviews.getContent()) {
            double rating = r.getRating() != null ? r.getRating().doubleValue() : 5.0;
            int likes = r.getLikeCount() != null ? r.getLikeCount() : 0;
            Long activeCommentLong = r.getCommentCount() != null
                    ? r.getCommentCount().longValue()
                    : commentRepository.countByTargetIdAndTargetTypeAndDeletedFalse(r.getReviewId(), "REVIEW");
            int commentCount = activeCommentLong != null ? activeCommentLong.intValue() : 0;
            double score = (likes * 10.0) + (commentCount * 5.0) + (rating * 5.0);

            list.add(ReviewLeaderboardResponse.builder()
                    .rank(rank++)
                    .reviewId(r.getReviewId())
                    .restaurantId(r.getRestaurant() != null ? r.getRestaurant().getPlaceId() : null)
                    .restaurantName(r.getRestaurant() != null ? r.getRestaurant().getName() : "Quán ăn")
                    .userId(r.getUser() != null ? r.getUser().getUserId() : null)
                    .userName(r.getUser() != null ? r.getUser().getFullName() : "Sinh viên")
                    .userAvatar(r.getUser() != null ? r.getUser().getAvatarUrl() : null)
                    .score(score)
                    .rating(rating)
                    .content(r.getContent())
                    .likeCount(likes)
                    .commentCount(commentCount)
                    .createdAt(r.getCreatedAt())
                    .build());
        }
        return list;
    }

    @Transactional(readOnly = true)
    public List<PostLeaderboardResponse> getPostLeaderboard(int limit) {
        Page<Post> posts = postRepository.findTrendingPosts(
                PageRequest.of(0, Math.min(limit, 50))
        );

        List<PostLeaderboardResponse> list = new ArrayList<>();
        int rank = 1;
        for (Post p : posts.getContent()) {
            int likes = p.getLikeCount() != null ? p.getLikeCount() : 0;
            int comments = p.getCommentCount() != null ? p.getCommentCount() : 0;
            double score = (likes * 2.0) + (comments * 3.0);

            list.add(PostLeaderboardResponse.builder()
                    .rank(rank++)
                    .postId(p.getPostId())
                    .userId(p.getUser() != null ? p.getUser().getUserId() : null)
                    .userName(p.getUser() != null ? p.getUser().getFullName() : "Sinh viên")
                    .userAvatar(p.getUser() != null ? p.getUser().getAvatarUrl() : null)
                    .title(p.getTitle())
                    .content(p.getContent())
                    .score(score)
                    .likeCount(likes)
                    .commentCount(comments)
                    .createdAt(p.getCreatedAt())
                    .build());
        }
        return list;
    }

    @Transactional(readOnly = true)
    public List<UniversityLeaderboardResponse> getUniversityLeaderboard(int limit) {
        return getUniversityLeaderboard(limit, "TOTAL");
    }

    @Transactional(readOnly = true)
    public List<UniversityLeaderboardResponse> getUniversityLeaderboard(int limit, String mode) {
        boolean perCapitaMode = "PER_CAPITA".equalsIgnoreCase(mode);
        String resolvedMode = perCapitaMode ? "PER_CAPITA" : "TOTAL";
        List<University> universities = universityRepository.findByActiveTrue();
        if (universities.isEmpty()) {
            return Collections.emptyList();
        }

        Instant weekStart = Instant.now().minus(java.time.Duration.ofDays(7));

        Map<String, Integer> studentCounts = toCountMap(userRepository.countUsersGroupedByUniversity());
        Map<String, Integer> placeCounts = toCountMap(restaurantRepository.countApprovedRestaurantsByUniversity());

        Map<String, Integer> weeklyReviews = toCountMap(reviewRepository.countActiveReviewsByUniversitySince(weekStart));
        Map<String, Integer> weeklyCheckIns = toCountMap(checkInRepository.countCheckInsByUniversitySince(weekStart));
        Map<String, Integer> weeklyPosts = toCountMap(postRepository.countActivePostsByUniversitySince(weekStart));
        Map<String, Integer> weeklyContribs = toCountMap(placeContributionRepository.countApprovedContributionsByUniversitySince(weekStart));

        // Nếu đầu tuần chưa có dữ liệu 7 ngày gần nhất thì dùng tổng tích lũy để bảng xếp hạng không bị trống
        boolean hasWeeklyActivity = !weeklyReviews.isEmpty() || !weeklyCheckIns.isEmpty()
                || !weeklyPosts.isEmpty() || !weeklyContribs.isEmpty();
        if (!hasWeeklyActivity) {
            weeklyReviews = toCountMap(reviewRepository.countActiveReviewsByUniversity());
            weeklyCheckIns = toCountMap(checkInRepository.countCheckInsByUniversity());
            weeklyPosts = toCountMap(postRepository.countActivePostsByUniversity());
            weeklyContribs = toCountMap(placeContributionRepository.countApprovedContributionsByUniversity());
        }

        Map<String, String> mvpByUniversity = new HashMap<>();
        for (Object[] row : studentProfileRepository.findTopStudentsPerUniversity()) {
            if (row != null && row.length >= 2 && row[0] != null) {
                String uniId = String.valueOf(row[0]);
                String fullName = row[1] != null ? String.valueOf(row[1]) : null;
                if (fullName != null && !fullName.isBlank()) {
                    mvpByUniversity.putIfAbsent(uniId, fullName);
                }
            }
        }

        List<UniversityLeaderboardResponse> list = new ArrayList<>();
        for (University u : universities) {
            String uniId = u.getId();
            int students = studentCounts.getOrDefault(uniId, 0);
            int places = placeCounts.getOrDefault(uniId, 0);
            int reviews = weeklyReviews.getOrDefault(uniId, 0);
            int checkIns = weeklyCheckIns.getOrDefault(uniId, 0);
            int posts = weeklyPosts.getOrDefault(uniId, 0);
            int contribs = weeklyContribs.getOrDefault(uniId, 0);

            // Công thức đua top trường: Review (+15), Check-in (+5), Bài viết (+10), Đóng góp được duyệt (+25), Thành viên (+2)
            double weeklyScore = (reviews * 15.0)
                    + (checkIns * 5.0)
                    + (posts * 10.0)
                    + (contribs * 25.0)
                    + (students * 2.0);
            double perCapita = students > 0
                    ? Math.round((weeklyScore / students) * 10.0) / 10.0
                    : weeklyScore;
            double rankingScore = perCapitaMode ? perCapita : weeklyScore;

            list.add(UniversityLeaderboardResponse.builder()
                    .universityId(uniId)
                    .name(u.getName())
                    .shortName(u.getShortName())
                    .logoUrl(u.getLogoUrl())
                    .score(rankingScore)
                    .weeklyScore(weeklyScore)
                    .perCapitaScore(perCapita)
                    .studentCount(students)
                    .placeCount(places)
                    .weeklyReviewCount(reviews)
                    .weeklyCheckInCount(checkIns)
                    .weeklyPostCount(posts)
                    .approvedContributionCount(contribs)
                    .mvpUserName(mvpByUniversity.get(uniId))
                    .rankingMode(resolvedMode)
                    .build());
        }

        list.sort(Comparator
                .comparingDouble(UniversityLeaderboardResponse::getScore).reversed()
                .thenComparingInt(UniversityLeaderboardResponse::getWeeklyReviewCount).reversed()
                .thenComparingInt(UniversityLeaderboardResponse::getStudentCount).reversed());

        int maxItems = Math.min(Math.max(limit, 1), list.size());
        List<UniversityLeaderboardResponse> result = new ArrayList<>(list.subList(0, maxItems));
        for (int i = 0; i < result.size(); i++) {
            UniversityLeaderboardResponse item = result.get(i);
            item.setRank(i + 1);
            double gap = 0.0;
            if (i > 0) {
                double prevScore = result.get(i - 1).getScore();
                gap = Math.max(0.0, Math.round((prevScore - item.getScore()) * 10.0) / 10.0);
            }
            item.setGapToNextRank(gap);

            String mvpPart = item.getMvpUserName() != null ? (" • MVP: " + item.getMvpUserName()) : "";
            if (i == 0) {
                item.setDescription("Đang dẫn đầu tuần • " + item.getWeeklyReviewCount() + " review, "
                        + item.getWeeklyCheckInCount() + " check-in" + mvpPart);
            } else {
                String gapStr = (gap == Math.floor(gap)) ? String.valueOf((long) gap) : String.valueOf(gap);
                item.setDescription("Cách hạng #" + i + " đúng " + gapStr + " điểm • "
                        + item.getWeeklyReviewCount() + " review, " + item.getWeeklyCheckInCount() + " check-in" + mvpPart);
            }
        }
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

    @Transactional(readOnly = true)
    public LeaderboardOverviewResponse getOverviewLeaderboard(int limit) {
        return LeaderboardOverviewResponse.builder()
                .users(getUserLeaderboard(limit))
                .places(getPlaceLeaderboard(limit, null))
                .reviews(getReviewLeaderboard(limit))
                .posts(getPostLeaderboard(limit))
                .universities(getUniversityLeaderboard(limit))
                .build();
    }

    @Transactional
    public Map<String, Object> refreshWeeklySnapshot(String weekKey, int limit) {
        String resolvedWeek = (weekKey != null && !weekKey.isBlank()) ? weekKey.trim() : currentWeekKey();
        weeklyLeaderboardRepository.deleteByWeekKey(resolvedWeek);

        List<WeeklyLeaderboard> batch = new ArrayList<>();
        LeaderboardOverviewResponse overview = getOverviewLeaderboard(limit);

        if (overview.getUsers() != null) {
            for (UserLeaderboardResponse item : overview.getUsers()) {
                batch.add(snapshotRow(resolvedWeek, "USER", item.getUserId(), item.getScore(), item.getRank(), item));
            }
        }
        if (overview.getPlaces() != null) {
            for (PlaceLeaderboardResponse item : overview.getPlaces()) {
                batch.add(snapshotRow(resolvedWeek, "PLACE", item.getRestaurantId(), item.getScore(), item.getRank(), item));
            }
        }
        if (overview.getReviews() != null) {
            for (ReviewLeaderboardResponse item : overview.getReviews()) {
                batch.add(snapshotRow(resolvedWeek, "REVIEW", item.getReviewId(), item.getScore(), item.getRank(), item));
            }
        }
        if (overview.getPosts() != null) {
            for (PostLeaderboardResponse item : overview.getPosts()) {
                batch.add(snapshotRow(resolvedWeek, "POST", item.getPostId(), item.getScore(), item.getRank(), item));
            }
        }
        if (overview.getUniversities() != null) {
            for (UniversityLeaderboardResponse item : overview.getUniversities()) {
                batch.add(snapshotRow(resolvedWeek, "UNIVERSITY", item.getUniversityId(), item.getScore(), item.getRank(), item));
            }
        }

        weeklyLeaderboardRepository.saveAll(batch);
        return Map.of("weekKey", resolvedWeek, "savedRows", batch.size());
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getWeeklySnapshot(String weekKey, String boardType) {
        String resolvedWeek = (weekKey != null && !weekKey.isBlank()) ? weekKey.trim() : currentWeekKey();
        String resolvedBoard = (boardType != null && !boardType.isBlank()) ? boardType.trim().toUpperCase() : "PLACE";
        return weeklyLeaderboardRepository.findByWeekKeyAndBoardTypeOrderByRankPositionAsc(resolvedWeek, resolvedBoard)
                .stream()
                .map(s -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("snapshotId", s.getSnapshotId());
                    m.put("weekKey", s.getWeekKey());
                    m.put("boardType", s.getBoardType());
                    m.put("targetId", s.getTargetId());
                    m.put("score", s.getScore());
                    m.put("rankPosition", s.getRankPosition());
                    m.put("metadata", s.getMetadata());
                    m.put("createdAt", s.getCreatedAt());
                    return m;
                }).toList();
    }

    private WeeklyLeaderboard snapshotRow(String weekKey, String boardType, String targetId, Double score, int rank, Object metaObj) {
        String json = null;
        try {
            json = objectMapper.writeValueAsString(metaObj);
        } catch (Exception ignored) {}
        return WeeklyLeaderboard.builder()
                .weekKey(weekKey)
                .boardType(boardType)
                .targetId(targetId)
                .score(score != null ? BigDecimal.valueOf(score) : BigDecimal.ZERO)
                .rankPosition(rank)
                .metadata(json)
                .createdAt(Instant.now())
                .build();
    }

    private String currentWeekKey() {
        LocalDate now = LocalDate.now();
        int week = now.get(WeekFields.ISO.weekOfWeekBasedYear());
        int year = now.get(WeekFields.ISO.weekBasedYear());
        return String.format("%d-W%02d", year, week);
    }

    private String extractFirstPhoto(String photosJson) {
        if (photosJson == null || photosJson.isBlank()) return null;
        String trimmed = photosJson.trim();
        if (trimmed.startsWith("[")) {
            try {
                List<String> list = objectMapper.readValue(trimmed, new TypeReference<List<String>>() {});
                if (!list.isEmpty()) return list.get(0);
            } catch (Exception ignored) {}
        }
        return trimmed;
    }
}
