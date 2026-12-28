package com.example.studentfood.data.repository.review;

import com.example.studentfood.data.dto.DtoMapUtils;

import android.util.Log;

import com.example.studentfood.data.remote.datasource.ReviewRemoteDataSource;
import com.example.studentfood.domain.model.place.Place;
import com.example.studentfood.domain.model.place.Review;
import com.example.studentfood.domain.repository.place.PlaceRepository;
import com.example.studentfood.domain.repository.review.ReviewRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

@Singleton
public class ReviewRepositoryImpl implements ReviewRepository {

    private static final String TAG = "ReviewRepoImpl";

    private final ReviewRemoteDataSource reviewRemoteDataSource;
    private final PlaceRepository placeRepository;

    @Inject
    public ReviewRepositoryImpl(
            ReviewRemoteDataSource reviewRemoteDataSource,
            PlaceRepository placeRepository
    ) {
        this.reviewRemoteDataSource = reviewRemoteDataSource;
        this.placeRepository = placeRepository;
    }

    @Override
    public Completable insert(Review review) {
        return Completable.complete();
    }

    @Override
    public Completable insertAll(List<Review> reviews) {
        return Completable.complete();
    }

    @Override
    public Single<List<Review>> getByTarget(String targetId, String type) {
        return reviewRemoteDataSource.getReviewsByTarget(targetId, type)
                .doOnError(error -> Log.w(TAG, "Lỗi lấy review remote: " + error.getMessage()))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Observable<List<Review>> observeByTarget(String targetId, String type) {
        return getByTarget(targetId, type).toObservable();
    }

    @Override
    public Single<Review> getById(String id) {
        return reviewRemoteDataSource.getReviewDetail(id)
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Review>> getByUser(String userId) {
        return Single.just(Collections.emptyList());
    }

    @Override
    public Single<List<Review>> getNewest() {
        return reviewRemoteDataSource.getRecentReviews(20)
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Review>> getTopRated() {
        return reviewRemoteDataSource.getRecentReviews(20)
                .map(reviews -> {
                    List<Review> sorted = reviews != null ? new ArrayList<>(reviews) : new ArrayList<>();
                    sorted.sort((a, b) -> Float.compare(b != null ? b.rating : 0f, a != null ? a.rating : 0f));
                    return sorted;
                })
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Integer> countReviewsByPlace(String placeId) {
        return getByTarget(placeId, "PLACE")
                .map(List::size)
                .onErrorReturnItem(0);
    }

    @Override
    public Single<Float> getAverageRatingByPlace(String placeId) {
        return getByTarget(placeId, "PLACE")
                .map(this::computeAverageRating)
                .onErrorReturnItem(0f);
    }

    @Override
    public Completable update(Review review) {
        return Completable.complete();
    }

    @Override
    public Completable like(String reviewId) {
        return reviewRemoteDataSource.toggleLikeReview(reviewId)
                .ignoreElement()
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable toggleLike(String reviewId, boolean isLiked) {
        return reviewRemoteDataSource.toggleLikeReview(reviewId)
                .doOnError(err -> Log.w(TAG, "Lỗi toggleLike review remote: " + err.getMessage()))
                .ignoreElement()
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable toggleHelpful(String reviewId) {
        return reviewRemoteDataSource.toggleHelpfulReview(reviewId)
                .doOnError(err -> Log.w(TAG, "Lỗi toggleHelpful review remote: " + err.getMessage()))
                .ignoreElement()
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable toggleSave(String reviewId, boolean isSaved) {
        return reviewRemoteDataSource.toggleSaveReview(reviewId)
                .doOnError(err -> Log.w(TAG, "Lỗi toggleSave review remote: " + err.getMessage()))
                .ignoreElement()
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable increaseShare(String reviewId) {
        return reviewRemoteDataSource.shareReview(reviewId)
                .doOnError(err -> Log.w(TAG, "Lỗi share review remote: " + err.getMessage()))
                .ignoreElement()
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable updateCounts(String reviewId, int likeCount, int saveCount, int shareCount) {
        return Completable.complete();
    }

    @Override
    public Completable dislike(String reviewId) {
        return Completable.complete();
    }

    @Override
    public Completable delete(String id) {
        return reviewRemoteDataSource.deleteReview(id)
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Boolean> addReview(Review review) {
        if (review == null) return Single.just(false);

        List<String> imgUrls = new ArrayList<>();
        if (review.images != null) {
            for (var img : review.images) {
                if (img != null && img.getImageValue() != null) {
                    imgUrls.add(img.getImageValue());
                }
            }
        }

        return reviewRemoteDataSource.createReview(review, imgUrls).flatMap(dto -> {
            // Cập nhật lại review với dữ liệu chính thức do Backend sinh ra
            String newReviewId = DtoMapUtils.str(dto, "reviewId");
            if (newReviewId != null) {
                review.reviewId = newReviewId;
            }
            String createdAtStr = DtoMapUtils.str(dto, "createdAt");
            if (createdAtStr != null) {
                try {
                    long ts = java.time.Instant.parse(createdAtStr).toEpochMilli();
                    review.setTimestamp(ts);
                    review.timestamp = ts;
                } catch (Exception ignored) {}
            }

            // Cập nhật rating của quán từ giá trị do Server tính toán
            Double newRating = DtoMapUtils.dblObj(dto, "newPlaceRating");
            Integer newTotal = DtoMapUtils.intObj(dto, "newTotalReviews");
            if (Review.TargetType.PLACE == review.targetType && newRating != null && newTotal != null) {
                return placeRepository.updateRating(review.targetId, newRating.floatValue(), newTotal)
                        .onErrorComplete()
                        .toSingleDefault(true);
            }
            return Single.just(true);
        }).onErrorResumeNext(err -> {
            Log.e(TAG, "Lỗi đăng review lên Backend: " + err.getMessage(), err);
            return Single.error(err);
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Boolean> updateReview(Review review) {
        if (review == null) return Single.just(false);

        List<String> imgUrls = new ArrayList<>();
        if (review.images != null) {
            for (var img : review.images) {
                if (img != null && img.getImageValue() != null) {
                    imgUrls.add(img.getImageValue());
                }
            }
        }

        return reviewRemoteDataSource.updateReview(review, imgUrls).flatMap(dto -> {
            review.setEdited(true);
            review.updatedAt = System.currentTimeMillis();

            // Cập nhật rating quán từ giá trị do Server tính toán
            Double newRating = DtoMapUtils.dblObj(dto, "newPlaceRating");
            Integer newTotal = DtoMapUtils.intObj(dto, "newTotalReviews");
            if (Review.TargetType.PLACE == review.targetType && newRating != null && newTotal != null) {
                return placeRepository.updateRating(review.targetId, newRating.floatValue(), newTotal)
                        .onErrorComplete()
                        .toSingleDefault(true);
            }
            return Single.just(true);
        }).onErrorResumeNext(err -> {
            Log.e(TAG, "Lỗi cập nhật review lên Backend: " + err.getMessage(), err);
            return Single.error(err);
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Review> getUserReviewForTarget(String userId, String targetId) {
        return getByTarget(targetId, "PLACE")
                .map(reviews -> {
                    if (reviews != null && userId != null) {
                        for (Review r : reviews) {
                            if (r != null && userId.equals(r.userId)) {
                                return r;
                            }
                        }
                    }
                    throw new NoSuchElementException("Không tìm thấy review của user cho target: " + targetId);
                });
    }

    @Override
    public Completable syncAllReviews() {
        return Completable.complete();
    }

    @Override
    public Single<ReviewDataPackage> getReviewData(String targetId, int selectedStar, int selectedTab) {
        Single<List<Review>> reviewsSingle = getByTarget(targetId, "PLACE")
                .subscribeOn(Schedulers.io());

        Single<Place> placeSingle = placeRepository.getById(targetId)
                .subscribeOn(Schedulers.io())
                .onErrorReturnItem(new Place());

        return Single.zip(reviewsSingle, placeSingle, (reviews, place) -> {
            List<Review> allReviews = reviews != null ? reviews : new ArrayList<>();
            int total = (place != null && place.totalReviews > 0)
                    ? place.totalReviews
                    : allReviews.size();
            float avg = (place != null && place.rating > 0)
                    ? place.rating
                    : computeAverageRating(allReviews);

            // Lọc theo selectedStar và selectedTab
            // Tab 0: Tất cả | Tab 1: Có ảnh thật | Tab 2: Đã trải nghiệm | Tab 3: Hữu ích nhất
            List<Review> filtered = new ArrayList<>();
            for (Review r : allReviews) {
                if (r == null) continue;
                boolean matchesStar = (selectedStar == 0 || Math.round(r.rating) == selectedStar);
                boolean matchesTab = true;
                if (selectedTab == 1) { // Có hình ảnh thực tế
                    matchesTab = (r.images != null && !r.images.isEmpty());
                } else if (selectedTab == 2) { // Đã trải nghiệm / Tin cậy cao
                    boolean hasVerifiedBadge = r.trustBadges != null && r.trustBadges.contains("VERIFIED_EXPERIENCE");
                    matchesTab = r.isVerifiedCheckin || hasVerifiedBadge || r.trustScore >= 75;
                }
                if (matchesStar && matchesTab) {
                    filtered.add(r);
                }
            }
            if (selectedTab == 3) { // Hữu ích & Tin cậy nhất
                filtered.sort((a, b) -> {
                    int helpfulCmp = Integer.compare(
                            (b.helpfulCount * 2 + b.likeCount + b.commentCount),
                            (a.helpfulCount * 2 + a.likeCount + a.commentCount)
                    );
                    if (helpfulCmp != 0) return helpfulCmp;
                    return Integer.compare(b.trustScore, a.trustScore);
                });
            }

            ReviewDataPackage pkg = new ReviewDataPackage(filtered, total, avg);
            float tasteSum = 0f, portionSum = 0f, hygieneSum = 0f, priceSum = 0f, serviceSum = 0f, spaceSum = 0f;
            int tasteCnt = 0, portionCnt = 0, hygieneCnt = 0, priceCnt = 0, serviceCnt = 0, spaceCnt = 0;
            long spentSum = 0L;
            int spentCnt = 0;
            for (Review r : allReviews) {
                if (r == null) continue;
                int star = Math.round(r.rating);
                if (star >= 1 && star <= 5) pkg.starCounts[star]++;

                if (r.tasteRating != null && r.tasteRating > 0f) { tasteSum += r.tasteRating; tasteCnt++; }
                if (r.portionRating != null && r.portionRating > 0f) { portionSum += r.portionRating; portionCnt++; }
                if (r.hygieneRating != null && r.hygieneRating > 0f) { hygieneSum += r.hygieneRating; hygieneCnt++; }
                if (r.priceRating != null && r.priceRating > 0f) { priceSum += r.priceRating; priceCnt++; }
                if (r.serviceRating != null && r.serviceRating > 0f) { serviceSum += r.serviceRating; serviceCnt++; }
                if (r.spaceRating != null && r.spaceRating > 0f) { spaceSum += r.spaceRating; spaceCnt++; }
                if (r.spentAmount != null && r.spentAmount >= 5000L) { spentSum += r.spentAmount; spentCnt++; }
                if (r.images != null && !r.images.isEmpty()) pkg.withPhotoCount++;
                boolean hasVerifiedBadge = r.trustBadges != null && r.trustBadges.contains("VERIFIED_EXPERIENCE");
                if (r.isVerifiedCheckin || hasVerifiedBadge || r.trustScore >= 75) pkg.verifiedCount++;
            }
            if (tasteCnt > 0) pkg.avgTaste = tasteSum / tasteCnt;
            if (portionCnt > 0) pkg.avgPortion = portionSum / portionCnt;
            if (hygieneCnt > 0) pkg.avgHygiene = hygieneSum / hygieneCnt;
            if (priceCnt > 0) pkg.avgPrice = priceSum / priceCnt;
            if (serviceCnt > 0) pkg.avgService = serviceSum / serviceCnt;
            if (spaceCnt > 0) pkg.avgSpace = spaceSum / spaceCnt;
            if (spentCnt > 0) pkg.avgSpentAmount = spentSum / spentCnt;
            return pkg;
        }).subscribeOn(Schedulers.io());
    }

    private float computeAverageRating(List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) return 0f;
        float sum = 0f;
        int count = 0;
        for (Review r : reviews) {
            if (r != null) {
                sum += r.rating;
                count++;
            }
        }
        return count > 0 ? (sum / count) : 0f;
    }
}
