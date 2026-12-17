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

        return reviewRemoteDataSource.createReview(
                review.targetId,
                review.rating,
                review.title,
                review.reviewText,
                review.tag,
                imgUrls
        ).flatMap(dto -> {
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

        return reviewRemoteDataSource.updateReview(
                review.reviewId,
                review.rating,
                review.title,
                review.reviewText,
                review.tag,
                imgUrls
        ).flatMap(dto -> {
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
            List<Review> filtered = new ArrayList<>();
            for (Review r : allReviews) {
                if (r == null) continue;
                boolean matchesStar = (selectedStar == 0 || Math.round(r.rating) == selectedStar);
                boolean matchesTab = true;
                if (selectedTab == 1) { // Có hình ảnh
                    matchesTab = (r.images != null && !r.images.isEmpty());
                }
                if (matchesStar && matchesTab) {
                    filtered.add(r);
                }
            }
            if (selectedTab == 2) { // Nhiều tương tác
                filtered.sort((a, b) -> Integer.compare(
                        (b.likeCount + b.commentCount),
                        (a.likeCount + a.commentCount)
                ));
            }

            ReviewDataPackage pkg = new ReviewDataPackage(filtered, total, avg);
            for (Review r : allReviews) {
                if (r != null) {
                    int star = Math.round(r.rating);
                    if (star >= 1 && star <= 5) pkg.starCounts[star]++;
                }
            }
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
