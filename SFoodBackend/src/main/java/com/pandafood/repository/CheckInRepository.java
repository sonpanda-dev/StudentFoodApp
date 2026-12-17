package com.pandafood.repository;

import com.pandafood.entity.CheckIn;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CheckInRepository extends JpaRepository<CheckIn, String> {

    List<CheckIn> findByPlaceIdOrderByCreatedAtDesc(String placeId);

    Page<CheckIn> findByPlaceIdOrderByCreatedAtDesc(String placeId, Pageable pageable);

    List<CheckIn> findByUserIdOrderByCreatedAtDesc(String userId);

    java.util.Optional<CheckIn> findFirstByUserIdAndPlaceIdOrderByCreatedAtDesc(String userId, String placeId);

    Page<CheckIn> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

    long countByPlaceId(String placeId);

    long countByUserIdAndPlaceId(String userId, String placeId);

    long countByUserId(String userId);

    @org.springframework.data.jpa.repository.Query(
            "SELECT u.university.id, COUNT(c) FROM CheckIn c, com.pandafood.entity.User u " +
            "WHERE c.userId = u.userId AND u.university IS NOT NULL AND c.createdAt >= :since " +
            "GROUP BY u.university.id")
    List<Object[]> countCheckInsByUniversitySince(@org.springframework.data.repository.query.Param("since") java.time.Instant since);

    @org.springframework.data.jpa.repository.Query(
            "SELECT u.university.id, COUNT(c) FROM CheckIn c, com.pandafood.entity.User u " +
            "WHERE c.userId = u.userId AND u.university IS NOT NULL " +
            "GROUP BY u.university.id")
    List<Object[]> countCheckInsByUniversity();

    @org.springframework.data.jpa.repository.Query(
            "SELECT u.university.id, COUNT(c) FROM CheckIn c, com.pandafood.entity.User u " +
            "WHERE c.placeId = :placeId AND c.userId = u.userId AND u.university IS NOT NULL AND c.createdAt >= :since " +
            "GROUP BY u.university.id")
    List<Object[]> countPlaceCheckInsByUniversitySince(
            @org.springframework.data.repository.query.Param("placeId") String placeId,
            @org.springframework.data.repository.query.Param("since") java.time.Instant since
    );

    @org.springframework.data.jpa.repository.Query(
            "SELECT c.placeId, COUNT(c) FROM CheckIn c WHERE c.createdAt >= :since GROUP BY c.placeId")
    List<Object[]> countCheckInsByPlaceSince(@org.springframework.data.repository.query.Param("since") java.time.Instant since);
}
