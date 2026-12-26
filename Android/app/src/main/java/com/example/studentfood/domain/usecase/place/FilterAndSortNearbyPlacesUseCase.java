package com.example.studentfood.domain.usecase.place;

import com.example.studentfood.core.location.LocationUtils;
import com.example.studentfood.domain.model.place.Place;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.inject.Inject;

import io.reactivex.rxjava3.core.Single;

/**
 * UseCase: Xử lý logic nghiệp vụ lọc và sắp xếp danh sách quán ăn xung quanh.
 * - Bán kính tìm kiếm tối đa: 1.0 km (1000m)
 * - Quán gần đây: Sắp xếp nghiêm ngặt từ gần -> xa
 * - Được đánh giá cao: Sắp xếp theo công thức Bayesian Weighted Rating (IMDB standard)
 * - Top nổi bật: Sắp xếp theo công thức đa tiêu chí (Rating + Popularity + Partner + Proximity)
 */
public class FilterAndSortNearbyPlacesUseCase {

    public static final double MAX_SEARCH_DISTANCE_KM = 1.0; // Bán kính tìm kiếm 1km (1000m) đồng bộ Overpass API
    private static final int MAX_NEARBY_PLACES = 30;
    private static final int MAX_TOP_RATED_PLACES = 20;
    private static final int MAX_FEATURED_PLACES = 15;

    @Inject
    public FilterAndSortNearbyPlacesUseCase() {
    }

    public static class PlaceResult {
        public final List<Place> allPlaces;
        public final List<Place> nearbyPlaces;
        public final List<Place> topRatedPlaces;
        public final List<Place> featuredPlaces;

        public PlaceResult(List<Place> allPlaces,
                           List<Place> nearbyPlaces,
                           List<Place> topRatedPlaces,
                           List<Place> featuredPlaces) {
            this.allPlaces = allPlaces;
            this.nearbyPlaces = nearbyPlaces;
            this.topRatedPlaces = topRatedPlaces;
            this.featuredPlaces = featuredPlaces;
        }
    }

    /**
     * Overload tiện ích: xử lý khi không truyền tọa độ (mặc định 0, 0)
     */
    public Single<PlaceResult> execute(List<Place> places) {
        return execute(places, 0.0, 0.0);
    }

    /**
     * Xử lý danh sách địa điểm: Lọc quán hợp lệ trong bán kính 1km,
     * sort khoảng cách gần nhất (gần -> xa), sort đánh giá cao nhất theo Bayesian,
     * và sort top nổi bật theo công thức Trending.
     */
    public Single<PlaceResult> execute(List<Place> places, double userLat, double userLon) {
        return Single.fromCallable(() -> processPlaces(places, userLat, userLon));
    }

    private PlaceResult processPlaces(List<Place> places, double userLat, double userLon) {
        if (places == null || places.isEmpty()) {
            return new PlaceResult(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        }

        // 1. Lọc các địa điểm ẩm thực hợp lệ & nằm trong bán kính 1km (nếu có tọa độ người dùng)
        List<Place> filteredPlaces = filterPlaces(places, userLat, userLon);
        if (filteredPlaces.isEmpty()) {
            return new PlaceResult(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        }

        // 2. Sắp xếp theo khoảng cách (Gần nhất đứng trước: gần -> xa)
        if (userLat != 0.0 && userLon != 0.0) {
            filteredPlaces.sort((p1, p2) -> {
                double dist1 = LocationUtils.calculateDistance(userLat, userLon, p1.lat, p1.lon);
                double dist2 = LocationUtils.calculateDistance(userLat, userLon, p2.lat, p2.lon);
                int comp = Double.compare(dist1, dist2);
                if (comp != 0) return comp;
                String n1 = p1.name != null ? p1.name : "";
                String n2 = p2.name != null ? p2.name : "";
                return n1.compareToIgnoreCase(n2);
            });
        }

        int nearbyCount = Math.min(MAX_NEARBY_PLACES, filteredPlaces.size());
        List<Place> nearby = new ArrayList<>(filteredPlaces.subList(0, nearbyCount));

        // 3. Sắp xếp theo đánh giá (Weighted Rating - Bayesian Average)
        List<Place> topRatedPlaces = new ArrayList<>(filteredPlaces);
        topRatedPlaces.sort(new RatingComparator(filteredPlaces, userLat, userLon));

        int topRatedCount = Math.min(MAX_TOP_RATED_PLACES, topRatedPlaces.size());
        List<Place> topRated = new ArrayList<>(topRatedPlaces.subList(0, topRatedCount));

        // 4. Sắp xếp theo độ nổi bật (Trending / Featured Composite Score)
        List<Place> featuredList = new ArrayList<>(filteredPlaces);
        featuredList.sort(new FeaturedComparator(filteredPlaces, userLat, userLon));
        List<Place> featured = new ArrayList<>(featuredList.subList(0, Math.min(MAX_FEATURED_PLACES, featuredList.size())));

        return new PlaceResult(filteredPlaces, nearby, topRated, featured);
    }

    private List<Place> filterPlaces(List<Place> places, double userLat, double userLon) {
        List<Place> result = new ArrayList<>();
        boolean hasLocation = (userLat != 0.0 && userLon != 0.0);

        for (Place place : places) {
            if (place == null) continue;

            String name = place.name;
            if (name == null || name.trim().length() < 2) {
                continue;
            }

            if (place.lat == null || place.lon == null || (place.lat == 0.0 && place.lon == 0.0)) {
                continue;
            }

            if (!isFoodPlace(place)) {
                continue;
            }

            // Bán kính giới hạn 1km (1000m)
            if (hasLocation) {
                double distKm = LocationUtils.calculateDistance(userLat, userLon, place.lat, place.lon);
                if (distKm > MAX_SEARCH_DISTANCE_KM) {
                    continue; // Bỏ qua các quán vượt quá bán kính 1km
                }
            }

            result.add(place);
        }
        return result;
    }

    private boolean isFoodPlace(Place place) {
        Place.PlaceType type = place.type;
        if (type == null || type == Place.PlaceType.UNKNOWN) {
            return false;
        }

        return type == Place.PlaceType.RESTAURANT
                || type == Place.PlaceType.CAFE
                || type == Place.PlaceType.STREET_FOOD
                || type == Place.PlaceType.CANTEEN
                || type == Place.PlaceType.FAST_FOOD
                || type == Place.PlaceType.BAKERY
                || type == Place.PlaceType.MARKET
                || type == Place.PlaceType.SUPERMARKET
                || type == Place.PlaceType.CONVENIENCE;
    }

    /**
     * Sắp xếp "Được đánh giá cao" theo công thức Bayesian Average (IMDB Weighted Rating):
     * W = (v * R + m * C) / (v + m)
     * - v: Số lượng đánh giá của quán
     * - R: Điểm đánh giá trung bình của quán (1.0 - 5.0)
     * - m: Ngưỡng số lượng đánh giá tối thiểu (m = 3)
     * - C: Điểm đánh giá trung bình của các quán đã có review trong khu vực (mặc định 3.5)
     */
    public static class RatingComparator implements Comparator<Place> {
        private final float meanVote; // C
        private final float minVotes; // m: Ngưỡng tối thiểu
        private final double userLat;
        private final double userLon;

        public RatingComparator(List<Place> places, double userLat, double userLon) {
            this.minVotes = 3.0f; // m: Ngưỡng tối thiểu 3 lượt đánh giá
            this.meanVote = calculateMeanVote(places); // C: Trung bình toàn hệ thống
            this.userLat = userLat;
            this.userLon = userLon;
        }

        private float calculateMeanVote(List<Place> places) {
            if (places == null || places.isEmpty()) return 3.5f;
            float sum = 0;
            int count = 0;
            for (Place p : places) {
                if (p.totalReviews > 0 && p.rating > 0) {
                    sum += p.rating;
                    count++;
                }
            }
            return count > 0 ? (sum / count) : 3.5f;
        }

        public float calculateWeightedRating(Place p) {
            if (p == null) return 0.0f;
            float v = p.totalReviews;
            float R = p.rating;
            if (v <= 0 || R <= 0.0f) {
                return 0.0f; // Chưa có đánh giá thì không xếp vào nhóm đánh giá cao
            }
            return (v * R + minVotes * meanVote) / (v + minVotes);
        }

        @Override
        public int compare(Place p1, Place p2) {
            float w1 = calculateWeightedRating(p1);
            float w2 = calculateWeightedRating(p2);
            int comp = Float.compare(w2, w1); // Giảm dần theo W
            if (comp != 0) return comp;

            // Tie-break 1: Quán nào có nhiều review hơn thì đứng trước
            int reviewComp = Integer.compare(p2.totalReviews, p1.totalReviews);
            if (reviewComp != 0) return reviewComp;

            // Tie-break 2: Quán gần hơn đứng trước
            if (userLat != 0.0 && userLon != 0.0) {
                double dist1 = LocationUtils.calculateDistance(userLat, userLon, p1.lat, p1.lon);
                double dist2 = LocationUtils.calculateDistance(userLat, userLon, p2.lat, p2.lon);
                return Double.compare(dist1, dist2);
            }
            return 0;
        }
    }

    /**
     * Sắp xếp "Top nổi bật" (Trending / Featured) theo công thức kết hợp đa tiêu chí:
     * Score = S_rating (max 4.0) + S_popularity (max 3.0) + S_partner (2.0) + S_proximity (max 1.0)
     * Thang điểm tối đa: 10.0
     */
    public static class FeaturedComparator implements Comparator<Place> {
        private final RatingComparator ratingComparator;
        private final double userLat;
        private final double userLon;

        public FeaturedComparator(List<Place> all, double userLat, double userLon) {
            this.ratingComparator = new RatingComparator(all, userLat, userLon);
            this.userLat = userLat;
            this.userLon = userLon;
        }

        public float calculateFeaturedScore(Place p) {
            if (p == null) return 0.0f;

            // 1. Điểm uy tín đánh giá (Bayesian Weighted Rating, max 4.0 điểm)
            float weightedRating = ratingComparator.calculateWeightedRating(p);
            float scoreRating = (weightedRating / 5.0f) * 4.0f;

            // 2. Điểm tương tác & độ hot (Dựa trên số lượt review, max 3.0 điểm khi đạt 30 reviews)
            float reviewCount = Math.max(0, p.totalReviews);
            float scorePopularity = Math.min(1.0f, reviewCount / 30.0f) * 3.0f;

            // 3. Điểm đối tác StudentFood Partner (Ưu tiên hiển thị quán đối tác, 2.0 điểm)
            float scorePartner = p.isPartner ? 2.0f : 0.0f;

            // 4. Điểm khoảng cách (Gần người dùng hơn thì điểm cao hơn, max 1.0 điểm trong bán kính 1km)
            float scoreProximity = 0.5f; // Mặc định nếu chưa có tọa độ
            if (userLat != 0.0 && userLon != 0.0 && p.lat != null && p.lon != null) {
                double distKm = LocationUtils.calculateDistance(userLat, userLon, p.lat, p.lon);
                scoreProximity = (float) Math.max(0.0, 1.0 - distKm) * 1.0f;
            }

            return scoreRating + scorePopularity + scorePartner + scoreProximity;
        }

        @Override
        public int compare(Place p1, Place p2) {
            float s1 = calculateFeaturedScore(p1);
            float s2 = calculateFeaturedScore(p2);
            int comp = Float.compare(s2, s1); // Giảm dần theo điểm nổi bật
            if (comp != 0) return comp;

            // Tie-break 1: Quán có nhiều review hơn đứng trước
            int reviewComp = Integer.compare(p2.totalReviews, p1.totalReviews);
            if (reviewComp != 0) return reviewComp;

            // Tie-break 2: Quán gần hơn đứng trước
            if (userLat != 0.0 && userLon != 0.0) {
                double dist1 = LocationUtils.calculateDistance(userLat, userLon, p1.lat, p1.lon);
                double dist2 = LocationUtils.calculateDistance(userLat, userLon, p2.lat, p2.lon);
                return Double.compare(dist1, dist2);
            }
            return 0;
        }
    }
}
