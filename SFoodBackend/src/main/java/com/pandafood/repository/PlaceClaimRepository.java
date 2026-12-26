package com.pandafood.repository;

import com.pandafood.entity.PlaceClaim;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlaceClaimRepository extends JpaRepository<PlaceClaim, Integer> {

    List<PlaceClaim> findByOwnerUserId(String ownerId);

    Page<PlaceClaim> findByOwnerUserIdOrderByCreatedAtDesc(String ownerId, Pageable pageable);

    Optional<PlaceClaim> findFirstByOwnerUserIdOrderByCreatedAtDesc(String ownerId);

    List<PlaceClaim> findByRestaurantPlaceId(String placeId);

    Optional<PlaceClaim> findFirstByRestaurantPlaceIdOrderByCreatedAtDesc(String placeId);

    Optional<PlaceClaim> findFirstByRestaurantPlaceIdAndProofImageOrderByCreatedAtDesc(String placeId, String proofImage);

    Optional<PlaceClaim> findFirstByRestaurantPlaceIdAndProofImageAndStatusOrderByCreatedAtDesc(String placeId, String proofImage, String status);

    List<PlaceClaim> findByStatus(String status);

    Page<PlaceClaim> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);

    boolean existsByOwnerUserIdAndStatus(String ownerId, String status);

    boolean existsByRestaurantPlaceIdAndStatusIn(String placeId, Collection<String> statuses);

    boolean existsByOwnerUserIdAndRestaurantPlaceIdAndStatus(String ownerId, String placeId, String status);
}
