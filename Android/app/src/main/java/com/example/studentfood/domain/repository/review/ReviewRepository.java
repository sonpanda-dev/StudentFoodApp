package com.example.studentfood.domain.repository.review;

import com.example.studentfood.domain.model.place.Review;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public interface ReviewRepository {

    Completable insert(Review review);

    Completable insertAll(List<Review> reviews);

    Single<List<Review>> getByTarget(String targetId, String type);

    Observable<List<Review>> observeByTarget(String targetId, String type);

    Single<Review> getById(String id);

    Single<List<Review>> getByUser(String userId);

    Single<List<Review>> getNewest();

    Single<List<Review>> getTopRated();

    Single<Integer> countReviewsByPlace(String placeId);

    Single<Float> getAverageRatingByPlace(String placeId);

    Completable update(Review review);

    Completable like(String reviewId);

    Completable toggleLike(String reviewId, boolean isLiked);

    Completable toggleHelpful(String reviewId);

    Completable toggleSave(String reviewId, boolean isSaved);

    Completable increaseShare(String reviewId);

    Completable updateCounts(String reviewId, int likeCount, int saveCount, int shareCount);

    Completable dislike(String reviewId);

    Completable delete(String id);

    /**
     * Lấy bài đánh giá hiện có của user đối với 1 target cụ thể (nếu có).
     */
    Single<Review> getUserReviewForTarget(String userId, String targetId);

    /**
     * Thêm đánh giá mới: lưu Local (Room) + Remote (Firestore) và cập nhật Rating của Place.
     */
    Single<Boolean> addReview(Review review);

    /**
     * Cập nhật đánh giá đã có: lưu Local + Remote và tính lại Rating của Place.
     */
    Single<Boolean> updateReview(Review review);

    /**
     * Đồng bộ toàn bộ đánh giá từ Firestore về Room và cập nhật lại Rating của các địa điểm.
     */
    Completable syncAllReviews();

    class ReviewDataPackage {
        public List<Review> reviews;
        public int totalCount;
        public float averageRating;
        public int[] starCounts = new int[6];
        public float avgTaste;
        public float avgPortion;
        public float avgHygiene;
        public float avgPrice;
        public float avgService;
        public float avgSpace;
        public long avgSpentAmount;
        public int verifiedCount;
        public int withPhotoCount;

        public ReviewDataPackage(List<Review> reviews, int totalCount, float averageRating) {
            this.reviews = reviews;
            this.totalCount = totalCount;
            this.averageRating = averageRating;
        }
    }

    Single<ReviewDataPackage> getReviewData(String targetId, int selectedStar, int selectedTab);
}
