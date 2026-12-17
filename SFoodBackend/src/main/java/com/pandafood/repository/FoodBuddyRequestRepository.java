package com.pandafood.repository;

import com.pandafood.entity.FoodBuddyRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FoodBuddyRequestRepository extends JpaRepository<FoodBuddyRequest, String> {

    Optional<FoodBuddyRequest> findByRequestId(String requestId);

    Page<FoodBuddyRequest> findByStatus(String status, Pageable pageable);

    Page<FoodBuddyRequest> findByStatusAndUniversityId(String status, String universityId, Pageable pageable);

    Page<FoodBuddyRequest> findByStatusAndMealType(String status, String mealType, Pageable pageable);

    Page<FoodBuddyRequest> findByStatusAndUniversityIdAndMealType(String status, String universityId, String mealType, Pageable pageable);

    Page<FoodBuddyRequest> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);

    Page<FoodBuddyRequest> findByStatusInOrderByCreatedAtDesc(List<String> statuses, Pageable pageable);

    List<FoodBuddyRequest> findByUserUserId(String userId);

    List<FoodBuddyRequest> findByUserUserIdAndStatus(String userId, String status);
}
