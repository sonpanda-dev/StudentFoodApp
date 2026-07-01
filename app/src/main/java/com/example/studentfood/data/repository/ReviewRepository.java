package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.ReviewDao;
import com.example.studentfood.data.local.entity.ReviewEntity;
import com.example.studentfood.data.local.mapper.ReviewMapper;
import com.example.studentfood.domain.model.Review;

import java.util.ArrayList;
import java.util.List;

public class ReviewRepository {

    private static volatile ReviewRepository INSTANCE;
    private final ReviewDao dao;

    public ReviewRepository(ReviewDao dao) {
        this.dao = dao;
    }

    public static ReviewRepository getInstance(android.content.Context context) {
        if (INSTANCE == null) {
            synchronized (ReviewRepository.class) {
                if (INSTANCE == null) {
                    com.example.studentfood.data.local.db.AppDatabase db = 
                        com.example.studentfood.data.local.db.AppDatabase.getInstance(context);
                    INSTANCE = new ReviewRepository(db.reviewDao());
                }
            }
        }
        return INSTANCE;
    }

    // ================= CREATE =================
    public void insert(Review review) {
        dao.insert(ReviewMapper.toEntity(review));
    }

    public void insertAll(List<Review> reviews) {
        List<ReviewEntity> list = new ArrayList<>();
        for (Review r : reviews) {
            list.add(ReviewMapper.toEntity(r));
        }
        dao.insertAll(list);
    }

    // ================= READ =================
    public List<Review> getByTarget(String targetId, String type) {
        List<Review> result = new ArrayList<>();
        for (ReviewEntity e : dao.getByTarget(targetId, type)) {
            result.add(ReviewMapper.toDomain(e));
        }
        return result;
    }

    public Review getById(String id) {
        return ReviewMapper.toDomain(dao.getById(id));
    }

    public List<Review> getByUser(String userId) {
        List<Review> result = new ArrayList<>();
        for (ReviewEntity e : dao.getByUser(userId)) {
            result.add(ReviewMapper.toDomain(e));
        }
        return result;
    }

    public List<Review> getNewest() {
        List<Review> result = new ArrayList<>();
        for (ReviewEntity e : dao.getNewest()) {
            result.add(ReviewMapper.toDomain(e));
        }
        return result;
    }

    public List<Review> getTopRated() {
        List<Review> result = new ArrayList<>();
        for (ReviewEntity e : dao.getTopRated()) {
            result.add(ReviewMapper.toDomain(e));
        }
        return result;
    }

    public int countReviewsByPlace(String placeId) {
        return dao.countReviewsByPlace(placeId);
    }

    public float getAverageRatingByPlace(String placeId) {
        return dao.getAverageRatingByPlace(placeId);
    }

    // ================= UPDATE =================
    public void update(Review review) {
        dao.update(ReviewMapper.toEntity(review));
    }

    public void like(String reviewId) {
        dao.increaseLike(reviewId);
    }

    public void dislike(String reviewId) {
        dao.increaseDislike(reviewId);
    }

    public void delete(String id) {
        dao.softDelete(id);
    }

    // ================= LEGACY COMPATIBILITY =================
    public static class ReviewDataPackage {
        public List<Review> reviews;
        public int totalCount;
        public float averageRating;
        public int[] starCounts = new int[6]; // 1-5 stars

        public ReviewDataPackage(List<Review> reviews, int totalCount, float averageRating) {
            this.reviews = reviews;
            this.totalCount = totalCount;
            this.averageRating = averageRating;
        }
    }

    public ReviewDataPackage getReviewData(String placeId, int starFilter, int sortType) {
        // Simple implementation for now to satisfy compilation
        List<Review> reviews = getByTarget(placeId, "PLACE");
        float avg = getAverageRatingByPlace(placeId);
        int total = countReviewsByPlace(placeId);
        
        ReviewDataPackage pkg = new ReviewDataPackage(reviews, total, avg);
        // Fill star counts (placeholder logic)
        for (Review r : reviews) {
            int star = Math.round(r.getRating());
            if (star >= 1 && star <= 5) pkg.starCounts[star]++;
        }
        return pkg;
    }

    public boolean addReview(Review review) {
        try {
            insert(review);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}