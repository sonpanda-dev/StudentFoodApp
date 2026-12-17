package com.pandafood.repository;

import com.pandafood.entity.Interaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InteractionRepository extends JpaRepository<Interaction, String> {

    boolean existsByUserUserIdAndRefIdAndRefTypeAndInteractionType(String userId, String refId, String refType, String interactionType);

    Optional<Interaction> findByUserUserIdAndRefIdAndRefTypeAndInteractionType(String userId, String refId, String refType, String interactionType);

    void deleteByUserUserIdAndRefIdAndRefTypeAndInteractionType(String userId, String refId, String refType, String interactionType);

    Page<Interaction> findByUserUserIdAndRefTypeAndInteractionTypeOrderByCreatedAtDesc(String userId, String refType, String interactionType, Pageable pageable);

    long countByRefIdAndRefTypeAndInteractionType(String refId, String refType, String interactionType);
}
