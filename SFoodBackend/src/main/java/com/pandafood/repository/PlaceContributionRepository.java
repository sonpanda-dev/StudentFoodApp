package com.pandafood.repository;

import com.pandafood.entity.PlaceContribution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaceContributionRepository extends JpaRepository<PlaceContribution, String> {

    List<PlaceContribution> findByRestaurantPlaceIdAndStatusOrderByCreatedAtDesc(String placeId, String status);

    List<PlaceContribution> findByRestaurantPlaceId(String placeId);

    Page<PlaceContribution> findByStatusOrderByCreatedAtAsc(String status, Pageable pageable);

    // Compatibility methods
    List<PlaceContribution> findByRestaurantPlaceIdAndStatus(String placeId, String status);

    List<PlaceContribution> findByUserUserId(String userId);

    List<PlaceContribution> findByStatus(String status);

    @org.springframework.data.jpa.repository.Query(
            "SELECT u.university.id, COUNT(pc) FROM PlaceContribution pc JOIN pc.user u " +
            "WHERE pc.status = 'APPROVED' AND u.university IS NOT NULL AND pc.createdAt >= :since " +
            "GROUP BY u.university.id")
    List<Object[]> countApprovedContributionsByUniversitySince(@org.springframework.data.repository.query.Param("since") java.time.Instant since);

    @org.springframework.data.jpa.repository.Query(
            "SELECT u.university.id, COUNT(pc) FROM PlaceContribution pc JOIN pc.user u " +
            "WHERE pc.status = 'APPROVED' AND u.university IS NOT NULL " +
            "GROUP BY u.university.id")
    List<Object[]> countApprovedContributionsByUniversity();
}
