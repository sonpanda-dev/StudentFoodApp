package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.mapper.ReviewBackendMapper;
import com.example.studentfood.data.remote.api.ReviewApiService;
import com.example.studentfood.domain.model.place.Review;
import com.example.studentfood.feature.place.place_detail.review.ReviewStructuredMeta;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class ReviewRemoteDataSource {

    private final ReviewApiService reviewApiService;

    @Inject
    public ReviewRemoteDataSource(ReviewApiService reviewApiService) {
        this.reviewApiService = reviewApiService;
    }

    public Single<List<Review>> getRecentReviews(int limit) {
        return reviewApiService.getRecentReviews(limit)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return ReviewBackendMapper.toDomainList(res.getData());
                    }
                    return Collections.<Review>emptyList();
                });
    }

    public Single<List<Review>> getReviewsByTarget(String targetId, String targetType) {
        return reviewApiService.getPlaceReviews(targetId, null, "newest", 0, 50)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return ReviewBackendMapper.toDomainList(res.getData().getContent());
                    }
                    return Collections.<Review>emptyList();
                });
    }

    public Single<Review> getReviewDetail(String reviewId) {
        return reviewApiService.getReviewDetail(reviewId)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return ReviewBackendMapper.toDomain(res.getData());
                    }
                    throw new Exception("Không tìm thấy đánh giá");
                });
    }

    public Single<Map<String, Object>> createReview(Review review, List<String> images) {
        Map<String, Object> req = buildStructuredReviewPayload(review, images);
        return reviewApiService.createReview(review.targetId, req)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return res.getData();
                    }
                    String msg = res != null && res.getMessage() != null ? res.getMessage() : "Đăng đánh giá thất bại";
                    throw new Exception(msg);
                });
    }

    public Single<Map<String, Object>> createReview(String placeId, float rating, String title, String content, String tag, List<String> images) {
        Map<String, Object> req = new HashMap<>();
        req.put("rating", rating);
        if (title != null) req.put("title", title);
        if (content != null) req.put("content", content);
        if (tag != null) req.put("tags", tag);
        if (images != null) req.put("mediaUrls", images);
        return reviewApiService.createReview(placeId, req)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return res.getData();
                    }
                    String msg = res != null ? res.getMessage() : "Đăng đánh giá thất bại";
                    throw new Exception(msg);
                });
    }

    public Single<Map<String, Object>> updateReview(Review review, List<String> images) {
        Map<String, Object> req = buildStructuredReviewPayload(review, images);
        return reviewApiService.updateReview(review.reviewId, req)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return res.getData();
                    }
                    String msg = res != null && res.getMessage() != null ? res.getMessage() : "Cập nhật đánh giá thất bại";
                    throw new Exception(msg);
                });
    }

    public Single<Map<String, Object>> updateReview(String reviewId, float rating, String title, String content, String tag, List<String> images) {
        Map<String, Object> req = new HashMap<>();
        req.put("rating", rating);
        if (title != null) req.put("title", title);
        if (content != null) req.put("content", content);
        if (tag != null) req.put("tags", tag);
        if (images != null) req.put("mediaUrls", images);
        return reviewApiService.updateReview(reviewId, req)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return res.getData();
                    }
                    String msg = res != null ? res.getMessage() : "Cập nhật đánh giá thất bại";
                    throw new Exception(msg);
                });
    }

    private Map<String, Object> buildStructuredReviewPayload(Review review, List<String> images) {
        Map<String, Object> req = new HashMap<>();
        req.put("rating", review.rating);
        if (review.title != null && !review.title.trim().isEmpty()) req.put("title", review.title.trim());
        if (review.reviewText != null) req.put("content", review.reviewText.trim());
        if (review.tag != null && !review.tag.trim().isEmpty()) req.put("tags", review.tag.trim());
        if (images != null) req.put("mediaUrls", images);

        if (review.tasteRating != null) req.put("tasteRating", review.tasteRating);
        if (review.portionRating != null) req.put("portionRating", review.portionRating);
        if (review.hygieneRating != null) req.put("hygieneRating", review.hygieneRating);
        if (review.priceRating != null) req.put("priceRating", review.priceRating);
        if (review.spaceRating != null) req.put("spaceRating", review.spaceRating);
        if (review.serviceRating != null) req.put("serviceRating", review.serviceRating);
        if (review.spentAmount != null && review.spentAmount > 0) req.put("spentAmount", review.spentAmount);
        if (review.diningMode != null && !review.diningMode.trim().isEmpty()) req.put("diningMode", review.diningMode.trim());
        if (review.visitTimeSlot != null && !review.visitTimeSlot.trim().isEmpty()) req.put("visitTimeSlot", review.visitTimeSlot.trim());
        if (review.visitedAt != null && !review.visitedAt.trim().isEmpty()) req.put("visitedAt", review.visitedAt.trim());

        List<String> encodedOrderedItems = ReviewStructuredMeta.encodeOrderedItemsWithMeta(
                review.orderedItems,
                review.portionRating,
                review.hygieneRating,
                review.diningMode,
                review.visitTimeSlot,
                review.visitedAt
        );
        if (!encodedOrderedItems.isEmpty()) {
            req.put("orderedItems", encodedOrderedItems);
        }
        return req;
    }

    public Completable deleteReview(String reviewId) {
        return reviewApiService.deleteReview(reviewId);
    }

    public Single<Map<String, Object>> toggleLikeReview(String reviewId) {
        return reviewApiService.toggleLike(reviewId)
                .map(res -> res != null && res.getData() != null ? res.getData() : Collections.emptyMap());
    }

    public Single<Map<String, Object>> toggleHelpfulReview(String reviewId) {
        return reviewApiService.toggleHelpful(reviewId)
                .map(res -> res != null && res.getData() != null ? res.getData() : Collections.emptyMap());
    }

    public Single<Map<String, Object>> toggleSaveReview(String reviewId) {
        return reviewApiService.toggleSave(reviewId)
                .map(res -> res != null && res.getData() != null ? res.getData() : Collections.emptyMap());
    }

    public Single<Map<String, Object>> shareReview(String reviewId) {
        return reviewApiService.shareReview(reviewId)
                .map(res -> res != null && res.getData() != null ? res.getData() : Collections.emptyMap());
    }

    public Single<Review> replyReview(String reviewId, String reply) {
        return reviewApiService.replyReview(reviewId, Collections.singletonMap("reply", reply))
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return ReviewBackendMapper.toDomain(res.getData());
                    }
                    throw new Exception(res != null && res.getMessage() != null ? res.getMessage() : "Gửi phản hồi thất bại");
                });
    }

    public Single<List<Map<String, Object>>> getReviewComments(String reviewId) {
        return reviewApiService.getReviewComments(reviewId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null)
                        ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Map<String, Object>> createReviewComment(String reviewId, Map<String, Object> request) {
        return reviewApiService.createReviewComment(reviewId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null)
                        ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable deleteReviewComment(String commentId) {
        return reviewApiService.deleteReviewComment(commentId);
    }
}
