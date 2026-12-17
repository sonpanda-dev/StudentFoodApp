package com.pandafood.repository;

import com.pandafood.entity.FoodieSquad;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FoodieSquadRepository extends JpaRepository<FoodieSquad, String> {

    Optional<FoodieSquad> findBySquadIdAndIsActiveTrue(String squadId);

    Page<FoodieSquad> findByIsActiveTrue(Pageable pageable);

    Page<FoodieSquad> findByIsActiveTrueAndUniversityId(String universityId, Pageable pageable);

    Page<FoodieSquad> findByNameContainingIgnoreCaseAndIsActiveTrue(String keyword, Pageable pageable);

    boolean existsByNameIgnoreCase(String name);

    List<FoodieSquad> findByUniversityId(String universityId);

    List<FoodieSquad> findByCreatorUserId(String creatorId);
}
