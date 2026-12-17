package com.pandafood.repository;

import com.pandafood.entity.MenuItemContribution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuItemContributionRepository extends JpaRepository<MenuItemContribution, String> {

    List<MenuItemContribution> findByRestaurantPlaceIdOrderByCreatedAtDesc(String placeId);

    List<MenuItemContribution> findByRestaurantPlaceIdAndStatusOrderByCreatedAtDesc(String placeId, String status);

    Page<MenuItemContribution> findByStatusOrderByCreatedAtAsc(String status, Pageable pageable);

    long countByRestaurantPlaceIdAndStatus(String placeId, String status);
}
