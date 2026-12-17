package com.pandafood.repository;

import com.pandafood.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, String> {

    Optional<Post> findByPostIdAndIsActiveTrue(String postId);

    Page<Post> findByIsActiveTrue(Pageable pageable);

    Page<Post> findByIsActiveTrueAndUniversityIsNull(Pageable pageable);

    Page<Post> findByIsActiveTrueAndUniversityId(String universityId, Pageable pageable);

    Page<Post> findByIsActiveTrueAndRestaurantPlaceId(String placeId, Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.isActive = true AND p.mediaUrls IS NOT NULL")
    Page<Post> findByIsActiveTrueAndVideoUrlIsNotNull(Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.isActive = true AND p.mediaUrls IS NOT NULL AND p.university.id = :universityId")
    Page<Post> findByIsActiveTrueAndVideoUrlIsNotNullAndUniversityId(@Param("universityId") String universityId, Pageable pageable);

    Page<Post> findByUserUserIdAndIsActiveTrue(String userId, Pageable pageable);

    Page<Post> findByPostIdInAndIsActiveTrue(Collection<String> postIds, Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.isActive = true AND p.university IS NULL ORDER BY (p.likeCount * 2 + p.commentCount * 3 + p.shareCount * 4) DESC")
    Page<Post> findTrendingPosts(Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.isActive = true AND p.university.id = :universityId ORDER BY (p.likeCount * 2 + p.commentCount * 3 + p.shareCount * 4) DESC")
    Page<Post> findTrendingPostsByUniversity(@Param("universityId") String universityId, Pageable pageable);

    // Legacy compatibility methods
    Page<Post> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    List<Post> findByUserUserIdOrderByCreatedAtDesc(String userId);
    List<Post> findByRestaurantPlaceId(String placeId);

    @Query("SELECT u.university.id, COUNT(p) FROM Post p JOIN p.user u " +
            "WHERE p.isActive = true AND u.university IS NOT NULL AND p.createdAt >= :since " +
            "GROUP BY u.university.id")
    List<Object[]> countActivePostsByUniversitySince(@Param("since") java.time.Instant since);

    @Query("SELECT u.university.id, COUNT(p) FROM Post p JOIN p.user u " +
            "WHERE p.isActive = true AND u.university IS NOT NULL " +
            "GROUP BY u.university.id")
    List<Object[]> countActivePostsByUniversity();
}
