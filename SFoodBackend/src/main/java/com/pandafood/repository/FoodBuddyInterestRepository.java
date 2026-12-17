package com.pandafood.repository;

import com.pandafood.entity.FoodBuddyInterest;
import com.pandafood.entity.FoodBuddyInterestId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FoodBuddyInterestRepository extends JpaRepository<FoodBuddyInterest, FoodBuddyInterestId> {

    List<FoodBuddyInterest> findByRequestIdOrderByCreatedAtAsc(String requestId);

    Optional<FoodBuddyInterest> findByRequestIdAndUserId(String requestId, String userId);

    boolean existsByRequestIdAndUserId(String requestId, String userId);

    long countByRequestId(String requestId);

    void deleteByRequestIdAndUserId(String requestId, String userId);
}
