package com.pandafood.repository;

import com.pandafood.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, String> {

    Page<Review> findByRestaurantPlaceIdAndActiveTrue(String placeId, Pageable pageable);

    List<Review> findByRestaurantPlaceIdAndActiveTrue(String placeId);

    Page<Review> findByRestaurantPlaceIdAndActiveTrueAndRating(String placeId, BigDecimal rating, Pageable pageable);

    @Query("SELECT r FROM Review r JOIN r.user u LEFT JOIN u.university uni WHERE r.restaurant.placeId = :placeId AND r.active = true " +
            "AND (:rating IS NULL OR (r.rating >= :rating AND r.rating < (:rating + 1.0))) " +
            "AND (:verifiedOnly = false OR r.verifiedCheckin = true) " +
            "AND (:universityId IS NULL OR uni.id = :universityId) " +
            "AND (:withMedia = false OR (r.mediaUrls IS NOT NULL AND r.mediaUrls <> '' AND r.mediaUrls <> '[]')) " +
            "AND (:withPrice = false OR (r.spentAmount IS NOT NULL AND r.spentAmount > 0))")
    Page<Review> findFilteredPlaceReviews(
            @Param("placeId") String placeId,
            @Param("rating") BigDecimal rating,
            @Param("verifiedOnly") boolean verifiedOnly,
            @Param("universityId") String universityId,
            @Param("withMedia") boolean withMedia,
            @Param("withPrice") boolean withPrice,
            Pageable pageable
    );

    long countByUserUserIdAndCreatedAtAfter(String userId, java.time.Instant since);

    Optional<Review> findTopByUserUserIdOrderByCreatedAtDesc(String userId);

    List<Review> findByUserUserIdAndCreatedAtAfterAndActiveTrue(String userId, java.time.Instant since);

    @Query("SELECT AVG(r.tasteRating), AVG(r.priceRating), AVG(r.spaceRating), AVG(r.serviceRating), " +
            "AVG(r.spentAmount), SUM(CASE WHEN r.verifiedCheckin = true THEN 1 ELSE 0 END) " +
            "FROM Review r WHERE r.restaurant.placeId = :placeId AND r.active = true")
    Object[] calculateSubRatingSummary(@Param("placeId") String placeId);

    @Query("SELECT AVG(r.spentAmount) FROM Review r WHERE r.restaurant.placeId = :placeId AND r.active = true AND r.spentAmount IS NOT NULL AND r.spentAmount > 0")
    Double calculateAverageSpentAmount(@Param("placeId") String placeId);

    Optional<Review> findByReviewIdAndActiveTrue(String reviewId);

    Optional<Review> findByRestaurantPlaceIdAndUserUserIdAndActiveTrue(String placeId, String userId);

    boolean existsByRestaurantPlaceIdAndUserUserIdAndActiveTrue(String placeId, String userId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.restaurant.placeId = :placeId AND r.active = true")
    Double calculateAverageRating(@Param("placeId") String placeId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.restaurant.placeId = :placeId AND r.active = true")
    Long countActiveReviews(@Param("placeId") String placeId);

    // Compatibility methods
    Page<Review> findByActiveTrueOrderByLikeCountDesc(Pageable pageable);

    Page<Review> findByActiveTrueOrderByCreatedAtDesc(Pageable pageable);

    Page<Review> findByRestaurantPlaceIdOrderByCreatedAtDesc(String placeId, Pageable pageable);

    Page<Review> findByRestaurantPlaceIdAndActiveTrueAndOwnerReplyIsNotNull(String placeId, Pageable pageable);

    Page<Review> findByRestaurantPlaceIdAndActiveTrueAndOwnerReplyIsNull(String placeId, Pageable pageable);

    @Query("SELECT r.rating, COUNT(r) FROM Review r WHERE r.restaurant.placeId = :placeId AND r.active = true GROUP BY r.rating")
    List<Object[]> countRatingDistribution(@Param("placeId") String placeId);

    List<Review> findByUserUserIdOrderByCreatedAtDesc(String userId);

    @Query("SELECT u.university.id, COUNT(r) FROM Review r JOIN r.user u " +
            "WHERE r.active = true AND u.university IS NOT NULL AND r.createdAt >= :since " +
            "GROUP BY u.university.id")
    List<Object[]> countActiveReviewsByUniversitySince(@Param("since") java.time.Instant since);

    @Query("SELECT u.university.id, COUNT(r) FROM Review r JOIN r.user u " +
            "WHERE r.active = true AND u.university IS NOT NULL " +
            "GROUP BY u.university.id")
    List<Object[]> countActiveReviewsByUniversity();

    @Query("SELECT u.university.id, COUNT(r) FROM Review r JOIN r.user u " +
            "WHERE r.restaurant.placeId = :placeId AND r.active = true AND u.university IS NOT NULL AND r.createdAt >= :since " +
            "GROUP BY u.university.id")
    List<Object[]> countPlaceReviewsByUniversitySince(@Param("placeId") String placeId, @Param("since") java.time.Instant since);

    @Query("SELECT r.restaurant.placeId, COUNT(r) FROM Review r " +
            "WHERE r.active = true AND r.createdAt >= :since " +
            "GROUP BY r.restaurant.placeId")
    List<Object[]> countActiveReviewsByPlaceSince(@Param("since") java.time.Instant since);

    @Query("SELECT r FROM Review r JOIN FETCH r.user u LEFT JOIN FETCH u.university " +
            "WHERE r.restaurant.placeId IN :placeIds AND r.active = true " +
            "ORDER BY r.createdAt DESC")
    List<Review> findRecentActiveByPlaceIds(@Param("placeIds") java.util.Collection<String> placeIds);

    @Query("SELECT r FROM Review r JOIN FETCH r.user u LEFT JOIN FETCH u.university " +
            "WHERE r.restaurant.placeId = :placeId AND r.active = true " +
            "ORDER BY r.verifiedCheckin DESC, r.createdAt DESC")
    List<Review> findTopPreviewReviewsByPlaceId(@Param("placeId") String placeId, Pageable pageable);
}
