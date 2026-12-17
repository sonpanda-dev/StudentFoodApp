package com.pandafood.repository;

import com.pandafood.entity.Restaurant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, String> {

    List<Restaurant> findByOwnerUserId(String ownerId);

    Page<Restaurant> findByActiveTrueAndVerificationStatus(String verificationStatus, Pageable pageable);

    Page<Restaurant> findByUniversityIdAndActiveTrueAndVerificationStatus(String universityId, String verificationStatus, Pageable pageable);

    Page<Restaurant> findByUniversityIdAndActiveTrue(String universityId, Pageable pageable);

    Page<Restaurant> findByActiveTrueOrderByRatingDesc(Pageable pageable);

    Page<Restaurant> findByActiveTrueAndVerificationStatusOrderByRatingDesc(String verificationStatus, Pageable pageable);

    List<Restaurant> findTop10ByActiveTrueAndVerificationStatusOrderByRatingDescTotalReviewsDesc(String verificationStatus);

    Page<Restaurant> findByPlaceIdInAndActiveTrue(Collection<String> placeIds, Pageable pageable);

    Page<Restaurant> findByPlaceIdInAndActiveTrueAndVerificationStatus(Collection<String> placeIds, String verificationStatus, Pageable pageable);

    Page<Restaurant> findBySuggestedBy_UserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

    Page<Restaurant> findBySourceOrderByCreatedAtDesc(String source, Pageable pageable);

    Page<Restaurant> findBySourceAndVerificationStatusOrderByCreatedAtDesc(String source, String verificationStatus, Pageable pageable);

    Optional<Restaurant> findBySourceAndExternalId(String source, String externalId);

    @Modifying
    @Query("UPDATE Restaurant r SET r.viewCount = r.viewCount + 1 WHERE r.placeId = :placeId")
    int incrementViewCount(@Param("placeId") String placeId);

    @Modifying
    @Query("UPDATE Restaurant r SET r.favoriteCount = CASE WHEN r.favoriteCount + :delta < 0 THEN 0 ELSE r.favoriteCount + :delta END WHERE r.placeId = :placeId")
    int adjustFavoriteCount(@Param("placeId") String placeId, @Param("delta") int delta);

    @Query("SELECT r.university.id, COUNT(r) FROM Restaurant r WHERE r.active = true AND r.verificationStatus = 'APPROVED' AND r.university IS NOT NULL GROUP BY r.university.id")
    List<Object[]> countApprovedRestaurantsByUniversity();

    @Query(value = "SELECT p.*, " +
            "(6371 * acos(cos(radians(:lat)) * cos(radians(p.latitude)) * " +
            "cos(radians(p.longitude) - radians(:lng)) + sin(radians(:lat)) * " +
            "sin(radians(p.latitude)))) AS distance " +
            "FROM places p " +
            "WHERE p.is_active = 1 AND p.verification_status = 'APPROVED' " +
            "HAVING distance <= :radiusKm " +
            "ORDER BY distance ASC", nativeQuery = true)
    List<Restaurant> findNearbyRestaurants(
            @Param("lat") BigDecimal latitude,
            @Param("lng") BigDecimal longitude,
            @Param("radiusKm") double radiusKm
    );

    @Query("SELECT r FROM Restaurant r LEFT JOIN r.university uni WHERE r.active = true AND r.verificationStatus = 'APPROVED' " +
            "AND (:keyword IS NULL OR LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(r.address) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(r.cuisine) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:type IS NULL OR r.type = :type) " +
            "AND (:minPrice IS NULL OR EXISTS (" +
            "    SELECT 1 FROM MenuItem m WHERE m.restaurant = r AND m.active = true AND m.available = true AND m.price >= :minPrice" +
            ") OR (NOT EXISTS (SELECT 1 FROM MenuItem m2 WHERE m2.restaurant = r AND m2.active = true AND m2.available = true AND m2.price > 0) AND r.maxPrice >= :minPrice)) " +
            "AND (:maxPrice IS NULL OR EXISTS (" +
            "    SELECT 1 FROM MenuItem m WHERE m.restaurant = r AND m.active = true AND m.available = true AND m.price > 0 AND m.price <= :maxPrice" +
            ") OR (NOT EXISTS (SELECT 1 FROM MenuItem m2 WHERE m2.restaurant = r AND m2.active = true AND m2.available = true AND m2.price > 0) AND r.minPrice > 0 AND r.minPrice <= :maxPrice)) " +
            "AND (:minRating IS NULL OR r.rating >= :minRating) " +
            "AND (:universityId IS NULL OR uni.id = :universityId) " +
            "AND (:amenity IS NULL OR LOWER(COALESCE(r.amenities, '')) LIKE LOWER(CONCAT('%', :amenity, '%')) OR LOWER(COALESCE(r.bestForTags, '')) LIKE LOWER(CONCAT('%', :amenity, '%')))")
    Page<Restaurant> searchRestaurants(
            @Param("keyword") String keyword,
            @Param("type") String type,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("minRating") BigDecimal minRating,
            @Param("universityId") String universityId,
            @Param("amenity") String amenity,
            Pageable pageable
    );

    default Page<Restaurant> searchRestaurants(
            String keyword,
            String type,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            BigDecimal minRating,
            Pageable pageable
    ) {
        return searchRestaurants(keyword, type, minPrice, maxPrice, minRating, null, null, pageable);
    }
}
