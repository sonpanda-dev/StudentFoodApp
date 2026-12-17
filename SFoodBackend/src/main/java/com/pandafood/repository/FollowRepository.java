package com.pandafood.repository;

import com.pandafood.entity.Follow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<Follow, String> {

    boolean existsByFollowerIdAndFollowingId(String followerId, String followingId);

    Optional<Follow> findByFollowerIdAndFollowingId(String followerId, String followingId);

    void deleteByFollowerIdAndFollowingId(String followerId, String followingId);

    List<Follow> findByFollowerIdOrderByCreatedAtDesc(String followerId);

    Page<Follow> findByFollowerIdOrderByCreatedAtDesc(String followerId, Pageable pageable);

    List<Follow> findByFollowingIdOrderByCreatedAtDesc(String followingId);

    Page<Follow> findByFollowingIdOrderByCreatedAtDesc(String followingId, Pageable pageable);

    long countByFollowerId(String followerId);

    long countByFollowingId(String followingId);
}
