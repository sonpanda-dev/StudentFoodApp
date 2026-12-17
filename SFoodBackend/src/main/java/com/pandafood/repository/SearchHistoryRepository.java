package com.pandafood.repository;

import com.pandafood.entity.SearchHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    List<SearchHistory> findByUserUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

    void deleteByUserUserId(String userId);
}
