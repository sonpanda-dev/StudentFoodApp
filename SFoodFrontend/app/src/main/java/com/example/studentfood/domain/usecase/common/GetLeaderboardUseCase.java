package com.example.studentfood.domain.usecase.common;

import android.text.TextUtils;

import com.example.studentfood.core.utils.TimeUtils;
import com.example.studentfood.domain.model.place.Place;
import com.example.studentfood.domain.model.place.PlaceLeaderboard;
import com.example.studentfood.domain.model.community.Post;
import com.example.studentfood.domain.model.community.PostLeaderboard;
import com.example.studentfood.domain.model.place.Review;
import com.example.studentfood.domain.model.place.ReviewLeaderboard;
import com.example.studentfood.domain.model.user.University;
import com.example.studentfood.domain.model.user.UniversityLeaderboard;
import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.model.user.UserLeaderboard;
import com.example.studentfood.domain.repository.place.PlaceRepository;
import com.example.studentfood.domain.repository.community.PostRepository;
import com.example.studentfood.domain.repository.review.ReviewRepository;
import com.example.studentfood.domain.repository.common.UniversityRepository;
import com.example.studentfood.domain.repository.user.UserRepository;
import com.example.studentfood.feature.home.leaderboard.LeaderboardUiModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Single;

/**
 * UseCase tổng hợp bảng xếp hạng tuần theo dữ liệu thật (không dùng dữ liệu mẫu).
 * Chu kỳ tuần kết thúc và chốt dữ liệu cập nhật vào 23:59 Chủ Nhật hàng tuần.
 * Nếu chưa có dữ liệu trong tuần -> Trả về danh sách rỗng để UI hiển thị Empty State.
 */
@Singleton
public class GetLeaderboardUseCase {

    private final ReviewRepository reviewRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;
    private final UniversityRepository universityRepository;
    private final com.example.studentfood.data.remote.datasource.LeaderboardRemoteDataSource leaderboardRemoteDataSource;

    @Inject
    public GetLeaderboardUseCase(
            ReviewRepository reviewRepository,
            PostRepository postRepository,
            UserRepository userRepository,
            PlaceRepository placeRepository,
            UniversityRepository universityRepository,
            com.example.studentfood.data.remote.datasource.LeaderboardRemoteDataSource leaderboardRemoteDataSource
    ) {
        this.reviewRepository = reviewRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.placeRepository = placeRepository;
        this.universityRepository = universityRepository;
        this.leaderboardRemoteDataSource = leaderboardRemoteDataSource;
    }

    public Single<LeaderboardUiModel> getLeaderboard() {
        return leaderboardRemoteDataSource.getOverviewLeaderboard()
                .map(this::parseBackendOverview)
                .onErrorResumeNext(err -> Single.zip(
                        getReviewLeaderboard(),
                        getPostLeaderboard(),
                        getUserLeaderboard(),
                        getPlaceLeaderboard(),
                        getUniversityLeaderboard(),
                        LeaderboardUiModel::new
                ));
    }

    @SuppressWarnings("unchecked")
    private LeaderboardUiModel parseBackendOverview(Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            return new LeaderboardUiModel(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        }
        List<ReviewLeaderboard> reviews = new ArrayList<>();
        List<PostLeaderboard> posts = new ArrayList<>();
        List<UserLeaderboard> users = new ArrayList<>();
        List<PlaceLeaderboard> places = new ArrayList<>();
        List<UniversityLeaderboard> unis = new ArrayList<>();

        Object uObj = data.get("users");
        if (uObj instanceof List) {
            int rank = 1;
            for (Object o : (List<?>) uObj) {
                if (o instanceof Map) {
                    Map<String, Object> m = (Map<String, Object>) o;
                    UserLeaderboard ul = new UserLeaderboard();
                    ul.setRank(intVal(m.get("rank"), rank++));
                    if (m.get("userId") != null) ul.userId = String.valueOf(m.get("userId"));
                    Object uName = m.get("userName") != null ? m.get("userName") : m.get("fullName");
                    if (uName != null) ul.setUserName(String.valueOf(uName));
                    if (m.get("avatarUrl") != null) ul.setAvatarUrl(String.valueOf(m.get("avatarUrl")));
                    Object uni = m.get("university") != null ? m.get("university") : m.get("universityName");
                    if (uni != null) ul.university = String.valueOf(uni);
                    ul.setScore(doubleVal(m.get("score"), 0.0));
                    ul.reviewCount = intVal(m.get("reviewCount"), 0);
                    ul.weeklyReviewCount = intVal(m.get("weeklyReviewCount"), 0);
                    ul.averageReviewRating = (float) doubleVal(m.get("averageReviewRating"), 4.8);
                    ul.likeCount = intVal(m.get("likeCount"), 0);
                    ul.approvedPhotoCount = intVal(m.get("approvedPhotoCount"), 0);
                    ul.checkInCount = intVal(m.get("checkInCount"), 0);
                    ul.streak = intVal(m.get("streak"), 0);
                    if (m.get("featuredReview") != null) ul.featuredReview = String.valueOf(m.get("featuredReview"));
                    if (m.get("featuredPost") != null) ul.featuredPost = String.valueOf(m.get("featuredPost"));
                    if (m.get("featuredPlace") != null) ul.featuredPlace = String.valueOf(m.get("featuredPlace"));
                    users.add(ul);
                }
            }
        }

        Object pObj = data.get("places");
        if (pObj instanceof List) {
            int rank = 1;
            for (Object o : (List<?>) pObj) {
                if (o instanceof Map) {
                    Map<String, Object> m = (Map<String, Object>) o;
                    PlaceLeaderboard pl = new PlaceLeaderboard();
                    pl.setRank(intVal(m.get("rank"), rank++));
                    Object pId = m.get("restaurantId") != null ? m.get("restaurantId") : m.get("placeId");
                    if (pId != null) pl.restaurantId = String.valueOf(pId);
                    Object pName = m.get("restaurantName") != null ? m.get("restaurantName") : m.get("name");
                    if (pName != null) pl.setRestaurantName(String.valueOf(pName));
                    if (m.get("address") != null) pl.address = String.valueOf(m.get("address"));
                    Object img = m.get("imageUrl") != null ? m.get("imageUrl") : m.get("coverImage");
                    if (img != null) pl.setImageUrl(String.valueOf(img));
                    Object ratingObj = m.get("averageRating") != null ? m.get("averageRating") : m.get("rating");
                    pl.averageRating = doubleVal(ratingObj, 0.0);
                    pl.setScore(doubleVal(m.get("score"), 0.0));
                    pl.reviewCount = intVal(m.get("reviewCount"), 0);
                    pl.weeklyReviewCount = intVal(m.get("weeklyReviewCount"), 0);
                    pl.favoriteCount = intVal(m.get("favoriteCount"), 0);
                    pl.viewCount = intVal(m.get("viewCount"), 0);
                    if (m.get("universityNearby") != null) pl.universityNearby = String.valueOf(m.get("universityNearby"));
                    if (m.get("distanceDisplay") != null) pl.distanceDisplay = String.valueOf(m.get("distanceDisplay"));
                    places.add(pl);
                }
            }
        }

        Object rObj = data.get("reviews");
        if (rObj instanceof List) {
            int rank = 1;
            for (Object o : (List<?>) rObj) {
                if (o instanceof Map) {
                    Map<String, Object> m = (Map<String, Object>) o;
                    ReviewLeaderboard rl = new ReviewLeaderboard();
                    rl.setRank(intVal(m.get("rank"), rank++));
                    if (m.get("reviewId") != null) rl.reviewId = String.valueOf(m.get("reviewId"));
                    if (m.get("userId") != null) rl.reviewerId = String.valueOf(m.get("userId"));
                    if (m.get("userName") != null) rl.setReviewerName(String.valueOf(m.get("userName")));
                    if (m.get("userAvatar") != null) rl.setReviewerAvatar(String.valueOf(m.get("userAvatar")));
                    if (m.get("restaurantName") != null) rl.targetPlaceName = String.valueOf(m.get("restaurantName"));
                    if (m.get("content") != null) rl.reviewContent = String.valueOf(m.get("content"));
                    rl.rating = (float) doubleVal(m.get("rating"), 5.0);
                    rl.setLikeCount(intVal(m.get("likeCount"), 0));
                    rl.setCommentCount(intVal(m.get("commentCount"), 0));
                    rl.setScore(doubleVal(m.get("score"), 0.0));
                    reviews.add(rl);
                }
            }
        }

        Object poObj = data.get("posts");
        if (poObj instanceof List) {
            int rank = 1;
            for (Object o : (List<?>) poObj) {
                if (o instanceof Map) {
                    Map<String, Object> m = (Map<String, Object>) o;
                    PostLeaderboard pol = new PostLeaderboard();
                    pol.setRank(intVal(m.get("rank"), rank++));
                    if (m.get("postId") != null) pol.postId = String.valueOf(m.get("postId"));
                    if (m.get("userId") != null) pol.authorId = String.valueOf(m.get("userId"));
                    if (m.get("userName") != null) pol.authorName = String.valueOf(m.get("userName"));
                    if (m.get("userAvatar") != null) pol.setAuthorAvatar(String.valueOf(m.get("userAvatar")));
                    if (m.get("title") != null) pol.postTitle = String.valueOf(m.get("title"));
                    if (m.get("content") != null) pol.contentSnippet = String.valueOf(m.get("content"));
                    pol.setLikeCount(intVal(m.get("likeCount"), 0));
                    pol.setCommentCount(intVal(m.get("commentCount"), 0));
                    pol.setScore(doubleVal(m.get("score"), 0.0));
                    posts.add(pol);
                }
            }
        }

        Object uniObj = data.get("universities");
        if (uniObj instanceof List) {
            int rank = 1;
            for (Object o : (List<?>) uniObj) {
                if (o instanceof Map) {
                    Map<String, Object> m = (Map<String, Object>) o;
                    UniversityLeaderboard ul = new UniversityLeaderboard();
                    ul.setRank(intVal(m.get("rank"), rank++));
                    if (m.get("universityId") != null) ul.universityId = String.valueOf(m.get("universityId"));
                    Object n = m.get("name") != null ? m.get("name") : m.get("universityName");
                    if (n != null) ul.universityName = String.valueOf(n);
                    if (m.get("shortName") != null) ul.shortName = String.valueOf(m.get("shortName"));
                    if (m.get("logoUrl") != null) ul.setLogoUrl(String.valueOf(m.get("logoUrl")));
                    ul.activeStudentCount = intVal(m.get("studentCount"), 0);
                    ul.weeklyActiveStudents = intVal(m.get("studentCount"), 0);
                    ul.placeCount = intVal(m.get("placeCount"), 0);
                    ul.weeklyReviewCount = intVal(m.get("weeklyReviewCount"), 0);
                    ul.weeklyCheckInCount = intVal(m.get("weeklyCheckInCount"), 0);
                    ul.setPostCount(intVal(m.get("weeklyPostCount"), 0));
                    if (m.get("mvpUserName") != null) ul.mvpUserName = String.valueOf(m.get("mvpUserName"));
                    if (m.get("description") != null) ul.highlightSummary = String.valueOf(m.get("description"));
                    double s = doubleVal(m.get("score"), 0.0);
                    ul.setScore(s);
                    ul.weeklyScore = doubleVal(m.get("weeklyScore"), s);
                    ul.perCapitaScore = doubleVal(m.get("perCapitaScore"),
                            ul.activeStudentCount > 0 ? Math.round((ul.weeklyScore / ul.activeStudentCount) * 10.0) / 10.0 : ul.weeklyScore);
                    ul.gapToNextRank = doubleVal(m.get("gapToNextRank"), 0.0);
                    unis.add(ul);
                }
            }
        }

        return (users.isEmpty() && places.isEmpty() && reviews.isEmpty() && posts.isEmpty() && unis.isEmpty())
                ? null
                : new LeaderboardUiModel(reviews, posts, users, places, unis);
    }

    private static int intVal(Object o, int fallback) {
        if (o instanceof Number) return ((Number) o).intValue();
        try { return o != null ? Integer.parseInt(String.valueOf(o)) : fallback; } catch (Exception e) { return fallback; }
    }

    private static double doubleVal(Object o, double fallback) {
        if (o instanceof Number) return ((Number) o).doubleValue();
        try { return o != null ? Double.parseDouble(String.valueOf(o)) : fallback; } catch (Exception e) { return fallback; }
    }

    // 1. Review nổi bật: Lượng Like, Share, Comment, Save trong tuần
    public Single<List<ReviewLeaderboard>> getReviewLeaderboard() {
        long startOfWeek = TimeUtils.getStartOfWeekTimestamp();
        long endOfWeek = TimeUtils.getEndOfWeekTimestamp();

        return Single.zip(
                reviewRepository.getTopRated().onErrorResumeNext(e -> reviewRepository.getNewest()).onErrorReturnItem(new ArrayList<>()),
                userRepository.getAll().onErrorReturnItem(new ArrayList<>()),
                placeRepository.getAll().onErrorReturnItem(new ArrayList<>()),
                (reviews, users, places) -> {
                    Map<String, User> userMap = new HashMap<>();
                    if (users != null) {
                        for (User u : users) {
                            if (u != null && u.userId != null) {
                                userMap.put(u.userId, u);
                            }
                        }
                    }

                    Map<String, Place> placeMap = new HashMap<>();
                    if (places != null) {
                        for (Place p : places) {
                            if (p != null && p.placeId != null) {
                                placeMap.put(p.placeId, p);
                            }
                        }
                    }

                    List<ReviewLeaderboard> result = new ArrayList<>();
                    if (reviews != null && !reviews.isEmpty()) {
                        for (Review r : reviews) {
                            long created = r.timestamp;
                            if (created >= startOfWeek && created <= endOfWeek) {
                                User author = userMap.get(r.userId);
                                String university = "";
                                if (author != null) {
                                    if (!TextUtils.isEmpty(author.universityName)) {
                                        university = author.universityName;
                                    } else if (!TextUtils.isEmpty(author.universityShortName)) {
                                        university = author.universityShortName;
                                    }
                                }
                                if (TextUtils.isEmpty(university)) {
                                    university = "ĐH Giao thông Vận tải (UTC)";
                                }

                                String address = "";
                                if (!TextUtils.isEmpty(r.targetId)) {
                                    Place p = placeMap.get(r.targetId);
                                    if (p != null) {
                                        String pName = p.name;
                                        String pAddr = p.address;
                                        if (!TextUtils.isEmpty(pName) && !TextUtils.isEmpty(pAddr)) {
                                            address = pName + " - " + pAddr;
                                        } else if (!TextUtils.isEmpty(pAddr)) {
                                            address = pAddr;
                                        } else {
                                            address = pName;
                                        }
                                    }
                                }

                                ReviewLeaderboard item = new ReviewLeaderboard(
                                        r.reviewId,
                                        0,
                                        !TextUtils.isEmpty(r.getAuthorName()) ? r.getAuthorName() : (author != null && !TextUtils.isEmpty(author.fullName) ? author.fullName : "Sinh viên"),
                                        r.getAuthorAvatar(),
                                        university,
                                        r.getDisplayTitle(),
                                        r.rating,
                                        r.reviewText,
                                        r.likeCount,
                                        r.commentCount,
                                        r.shareCount,
                                        r.saveCount
                                );
                                item.isLiked = r.isLiked();
                                item.isSaved = r.isSaved();
                                item.isShared = r.isShared();
                                item.reviewerId = r.userId;
                                item.reviewTitle = r.getDisplayTitle();
                                item.setAddress(address);
                                item.setImageUrls(r.getImageUrls());
                                result.add(item);
                            }
                        }
                        Collections.sort(result, (a, b) -> Double.compare(b.getScore(), a.getScore()));
                        for (int i = 0; i < result.size(); i++) {
                            result.get(i).setRank(i + 1);
                        }
                    }
                    return result; // Không chèn dữ liệu mẫu
                }
        ).onErrorReturnItem(new ArrayList<>());
    }

    // 2. Bài viết nổi bật: Lượng Like, Share, Comment, Save trong tuần
    public Single<List<PostLeaderboard>> getPostLeaderboard() {
        long startOfWeek = TimeUtils.getStartOfWeekTimestamp();
        long endOfWeek = TimeUtils.getEndOfWeekTimestamp();

        return postRepository.getPostsSortedByLikes()
                .onErrorResumeNext(e -> postRepository.getTrending(20))
                .map(posts -> {
                    List<PostLeaderboard> result = new ArrayList<>();
                    if (posts != null && !posts.isEmpty()) {
                        for (Post p : posts) {
                            long created = p.createdAt;
                            if (created >= startOfWeek && created <= endOfWeek) {
                                PostLeaderboard item = new PostLeaderboard(
                                        p.id,
                                        0,
                                        !TextUtils.isEmpty(p.getAuthorName()) ? p.getAuthorName() : "Sinh viên",
                                        p.getAuthorAvatar(),
                                        !TextUtils.isEmpty(p.universityName) ? p.universityName : "Sinh viên ẩm thực",
                                        p.getDisplayTitle(),
                                        p.content,
                                        !TextUtils.isEmpty(p.location) ? p.location : "",
                                        p.likeCount,
                                        p.commentCount,
                                        p.shareCount,
                                        p.saveCount
                                );
                                item.isLiked = p.isLiked;
                                item.isSaved = p.isSaved;
                                item.isShared = p.isShared;
                                item.authorId = p.userId;
                                item.setImageUrls(p.getImageUrls());
                                result.add(item);
                            }
                        }
                        Collections.sort(result, (a, b) -> Double.compare(b.getScore(), a.getScore()));
                        for (int i = 0; i < result.size(); i++) {
                            result.get(i).setRank(i + 1);
                        }
                    }
                    return result; // Không chèn dữ liệu mẫu
                })
                .onErrorReturnItem(new ArrayList<>());
    }

    // 3. Người dùng nổi bật: Điểm review trong tuần (Số review tuần x 20 + Rating trung bình x 10)
    public Single<List<UserLeaderboard>> getUserLeaderboard() {
        long startOfWeek = TimeUtils.getStartOfWeekTimestamp();
        long endOfWeek = TimeUtils.getEndOfWeekTimestamp();

        return Single.zip(
                userRepository.getAll().onErrorReturnItem(new ArrayList<>()),
                reviewRepository.getTopRated().onErrorResumeNext(e -> reviewRepository.getNewest()).onErrorReturnItem(new ArrayList<>()),
                (users, reviews) -> {
                    Map<String, Integer> weeklyReviewCountByUser = new HashMap<>();
                    Map<String, Float> ratingSumByUser = new HashMap<>();

                    if (reviews != null) {
                        for (Review r : reviews) {
                            long created = r.timestamp;
                            if (created >= startOfWeek && created <= endOfWeek && !TextUtils.isEmpty(r.userId)) {
                                weeklyReviewCountByUser.put(r.userId, weeklyReviewCountByUser.getOrDefault(r.userId, 0) + 1);
                                ratingSumByUser.put(r.userId, ratingSumByUser.getOrDefault(r.userId, 0f) + r.rating);
                            }
                        }
                    }

                    List<UserLeaderboard> result = new ArrayList<>();
                    if (users != null && !weeklyReviewCountByUser.isEmpty()) {
                        for (User u : users) {
                            int weeklyReviews = weeklyReviewCountByUser.getOrDefault(u.userId, 0);
                            if (weeklyReviews > 0) {
                                float avgRating = ratingSumByUser.getOrDefault(u.userId, 5.0f) / weeklyReviews;
                                String uni = !TextUtils.isEmpty(u.universityName) ? u.universityName : "Sinh viên";
                                String name = !TextUtils.isEmpty(u.fullName) ? u.fullName : (!TextUtils.isEmpty(u.username) ? u.username : "Sinh viên");

                                UserLeaderboard item = new UserLeaderboard(
                                        u.userId,
                                        name,
                                        uni,
                                        u.avatarUrl,
                                        0,
                                        (u.studentProfile != null && u.studentProfile.totalReviews > 0 ? u.studentProfile.totalReviews : weeklyReviews),
                                        weeklyReviews,
                                        avgRating,
                                        0, 0, 0, 0,
                                        "", "", ""
                                );
                                result.add(item);
                            }
                        }
                        Collections.sort(result, (a, b) -> Double.compare(b.getScore(), a.getScore()));
                        for (int i = 0; i < result.size(); i++) {
                            result.get(i).setRank(i + 1);
                        }
                    }
                    return result; // Không chèn dữ liệu mẫu
                }
        ).onErrorReturnItem(new ArrayList<>());
    }

    // 4. Địa điểm nổi bật: Lượng review tuần và Điểm Rate (Rate x 20 + Review tuần x 5)
    public Single<List<PlaceLeaderboard>> getPlaceLeaderboard() {
        long startOfWeek = TimeUtils.getStartOfWeekTimestamp();
        long endOfWeek = TimeUtils.getEndOfWeekTimestamp();

        return Single.zip(
                placeRepository.getAll().onErrorResumeNext(e -> placeRepository.getActive()).onErrorReturnItem(new ArrayList<>()),
                reviewRepository.getTopRated().onErrorResumeNext(e -> reviewRepository.getNewest()).onErrorReturnItem(new ArrayList<>()),
                (places, reviews) -> {
                    Map<String, Integer> weeklyReviewCountByPlace = new HashMap<>();
                    if (reviews != null) {
                        for (Review r : reviews) {
                            long created = r.timestamp;
                            if (created >= startOfWeek && created <= endOfWeek && !TextUtils.isEmpty(r.targetId)) {
                                weeklyReviewCountByPlace.put(r.targetId, weeklyReviewCountByPlace.getOrDefault(r.targetId, 0) + 1);
                            }
                        }
                    }

                    List<PlaceLeaderboard> result = new ArrayList<>();
                    if (places != null && !places.isEmpty()) {
                        for (Place p : places) {
                            int weeklyReviewCount = weeklyReviewCountByPlace.getOrDefault(p.placeId, 0);
                            if (weeklyReviewCount > 0) {
                                String imgUrl = p.getPrimaryImageUrl();
                                if (TextUtils.isEmpty(imgUrl) && p.getImageUrls() != null && !p.getImageUrls().isEmpty()) {
                                    imgUrl = p.getImageUrls().get(0);
                                }
                                PlaceLeaderboard item = new PlaceLeaderboard(
                                        p.placeId,
                                        p.name,
                                        imgUrl,
                                        0,
                                        p.rating > 0 ? p.rating : 5.0,
                                        Math.max(weeklyReviewCount, p.totalReviews),
                                        weeklyReviewCount,
                                        0,
                                        0,
                                        !TextUtils.isEmpty(p.cuisine) ? p.cuisine : "Gần trường đại học",
                                        "Cách 350m",
                                        p.locationId != null ? p.locationId : "ALL",
                                        p.address != null ? p.address : ""
                                );
                                result.add(item);
                            }
                        }
                        Collections.sort(result, (a, b) -> Double.compare(b.getScore(), a.getScore()));
                        for (int i = 0; i < result.size(); i++) {
                            result.get(i).setRank(i + 1);
                        }
                    }
                    return result; // Không chèn dữ liệu mẫu
                }
        ).onErrorReturnItem(new ArrayList<>());
    }

    // 5. Trường nổi bật: Số lượng sinh viên tham gia app trong tuần
    public Single<List<UniversityLeaderboard>> getUniversityLeaderboard() {
        long startOfWeek = TimeUtils.getStartOfWeekTimestamp();
        long endOfWeek = TimeUtils.getEndOfWeekTimestamp();

        return Single.zip(
                universityRepository.getAllActiveUniversities().onErrorResumeNext(e -> universityRepository.getCachedUniversities()).onErrorReturnItem(new ArrayList<>()),
                userRepository.getAll().onErrorReturnItem(new ArrayList<>()),
                (universities, users) -> {
                    Map<String, Integer> activeStudentsByUni = new HashMap<>();
                    if (users != null) {
                        for (User u : users) {
                            long lastAccess = u.lastAccessAt;
                            long created = u.createdAt;
                            if ((lastAccess >= startOfWeek && lastAccess <= endOfWeek) || (created >= startOfWeek && created <= endOfWeek)) {
                                String uniId = u.getUniversityId();
                                String uniName = u.universityName;
                                if (!TextUtils.isEmpty(uniId)) {
                                    activeStudentsByUni.put(uniId, activeStudentsByUni.getOrDefault(uniId, 0) + 1);
                                } else if (!TextUtils.isEmpty(uniName)) {
                                    activeStudentsByUni.put(uniName, activeStudentsByUni.getOrDefault(uniName, 0) + 1);
                                }
                            }
                        }
                    }

                    List<UniversityLeaderboard> result = new ArrayList<>();
                    if (universities != null && !universities.isEmpty() && !activeStudentsByUni.isEmpty()) {
                        for (University u : universities) {
                            int weeklyStudents = activeStudentsByUni.getOrDefault(u.id, activeStudentsByUni.getOrDefault(u.name, 0));
                            if (weeklyStudents > 0) {
                                UniversityLeaderboard item = new UniversityLeaderboard(
                                        u.id,
                                        0,
                                        u.name,
                                        u.shortName,
                                        u.logoUrl,
                                        0,
                                        weeklyStudents,
                                        weeklyStudents,
                                        weeklyStudents,
                                        "Ẩm thực sinh viên quanh trường " + u.name
                                );
                                result.add(item);
                            }
                        }
                        Collections.sort(result, (a, b) -> Double.compare(b.getScore(), a.getScore()));
                        for (int i = 0; i < result.size(); i++) {
                            result.get(i).setRank(i + 1);
                        }
                    }
                    return result; // Không chèn dữ liệu mẫu
                }
        ).onErrorReturnItem(new ArrayList<>());
    }
}
