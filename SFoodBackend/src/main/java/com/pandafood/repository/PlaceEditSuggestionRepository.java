package com.pandafood.repository;

import com.pandafood.entity.PlaceEditSuggestion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlaceEditSuggestionRepository extends JpaRepository<PlaceEditSuggestion, Long> {

    Page<PlaceEditSuggestion> findBySuggestedByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

    Page<PlaceEditSuggestion> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);

    Page<PlaceEditSuggestion> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
