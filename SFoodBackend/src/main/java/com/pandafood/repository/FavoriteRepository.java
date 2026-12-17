package com.pandafood.repository;

import com.pandafood.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, String> {

    Optional<Favorite> findByUserUserIdAndTargetIdAndTargetType(String userId, String targetId, String targetType);

    boolean existsByUserUserIdAndTargetIdAndTargetType(String userId, String targetId, String targetType);

    Page<Favorite> findByUserUserIdAndTargetTypeOrderByCreatedAtDesc(String userId, String targetType, Pageable pageable);

    long countByTargetIdAndTargetType(String targetId, String targetType);

    void deleteByUserUserIdAndTargetIdAndTargetType(String userId, String targetId, String targetType);
}
