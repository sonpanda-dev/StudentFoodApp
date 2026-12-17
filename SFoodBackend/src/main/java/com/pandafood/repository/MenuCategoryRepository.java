package com.pandafood.repository;

import com.pandafood.entity.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuCategoryRepository extends JpaRepository<MenuCategory, String> {

    List<MenuCategory> findByRestaurantPlaceIdOrderBySortOrderAsc(String placeId);

    Optional<MenuCategory> findByRestaurantPlaceIdAndNameIgnoreCase(String placeId, String name);

    boolean existsByRestaurantPlaceIdAndNameIgnoreCase(String placeId, String name);

    @Query("SELECT COALESCE(MAX(c.sortOrder), 0) FROM MenuCategory c WHERE c.restaurant.placeId = :placeId")
    Integer findMaxSortOrderByPlaceId(@Param("placeId") String placeId);
}
