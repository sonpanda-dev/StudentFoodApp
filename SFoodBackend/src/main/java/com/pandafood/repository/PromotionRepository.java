package com.pandafood.repository;

import com.pandafood.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, String> {

    List<Promotion> findByRestaurantPlaceIdAndActiveTrueOrderByCreatedAtDesc(String placeId);

    List<Promotion> findByRestaurantPlaceIdAndActiveTrue(String placeId);

    @Query("SELECT p FROM Promotion p WHERE p.restaurant.placeId = :placeId AND p.active = true " +
            "AND (p.approvalStatus IS NULL OR p.approvalStatus = 'APPROVED') " +
            "AND (p.startDate IS NULL OR p.startDate <= :now) " +
            "AND (p.endDate IS NULL OR p.endDate >= :now) " +
            "ORDER BY p.confirmCount DESC, p.createdAt DESC")
    List<Promotion> findValidPromotionsByPlaceId(@Param("placeId") String placeId, @Param("now") Instant now);

    @Query("SELECT COUNT(p) FROM Promotion p WHERE p.restaurant.placeId = :placeId AND p.active = true " +
            "AND (p.approvalStatus IS NULL OR p.approvalStatus = 'APPROVED') " +
            "AND (p.startDate IS NULL OR p.startDate <= :now) " +
            "AND (p.endDate IS NULL OR p.endDate >= :now)")
    long countValidPromotions(@Param("placeId") String placeId, @Param("now") Instant now);

    @Query("SELECT p FROM Promotion p WHERE p.restaurant.placeId IN :placeIds AND p.active = true " +
            "AND (p.approvalStatus IS NULL OR p.approvalStatus = 'APPROVED') " +
            "AND (p.startDate IS NULL OR p.startDate <= :now) " +
            "AND (p.endDate IS NULL OR p.endDate >= :now) " +
            "ORDER BY p.confirmCount DESC, p.createdAt DESC")
    List<Promotion> findValidPromotionsByPlaceIds(@Param("placeIds") Collection<String> placeIds, @Param("now") Instant now);

    @Query("SELECT p FROM Promotion p WHERE p.restaurant.university.id = :universityId AND p.active = true " +
            "AND (p.approvalStatus IS NULL OR p.approvalStatus = 'APPROVED') " +
            "AND (p.startDate IS NULL OR p.startDate <= :now) " +
            "AND (p.endDate IS NULL OR p.endDate >= :now) " +
            "ORDER BY p.confirmCount DESC, p.createdAt DESC")
    List<Promotion> findValidPromotionsByUniversityId(@Param("universityId") String universityId, @Param("now") Instant now);

    @Query("SELECT p FROM Promotion p WHERE p.active = true " +
            "AND (p.approvalStatus IS NULL OR p.approvalStatus = 'APPROVED') " +
            "AND (p.startDate IS NULL OR p.startDate <= :now) " +
            "AND (p.endDate IS NULL OR p.endDate >= :now) " +
            "ORDER BY p.confirmCount DESC, p.createdAt DESC")
    List<Promotion> findAllValidPromotions(@Param("now") Instant now);

    List<Promotion> findByRestaurantPlaceIdOrderByCreatedAtDesc(String placeId);

    Optional<Promotion> findByRestaurantPlaceIdAndPromoCodeIgnoreCase(String placeId, String promoCode);

    Optional<Promotion> findByRestaurantPlaceIdAndPromoCodeIgnoreCaseAndActiveTrue(String placeId, String promoCode);

    boolean existsByRestaurantPlaceIdAndPromoCodeIgnoreCaseAndActiveTrue(String placeId, String promoCode);
}
