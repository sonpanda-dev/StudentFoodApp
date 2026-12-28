package com.pandafood.repository;

import com.pandafood.entity.MenuItem;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, String> {

    List<MenuItem> findByRestaurantPlaceIdAndActiveTrueOrderBySortOrderAsc(String placeId);

    List<MenuItem> findByRestaurantPlaceIdAndActiveTrueAndAvailableTrueOrderBySortOrderAsc(String placeId);

    List<MenuItem> findByRestaurantPlaceIdOrderBySortOrderAsc(String placeId);

    List<MenuItem> findByRestaurantPlaceIdAndAvailableTrue(String placeId);

    List<MenuItem> findByCategoryMenuCategoryIdAndActiveTrueOrderBySortOrderAsc(String categoryId);

    List<MenuItem> findByCategoryMenuCategoryId(String categoryId);

    Optional<MenuItem> findByItemIdAndActiveTrue(String itemId);

    @Modifying
    @Query("UPDATE MenuItem m SET m.category = null WHERE m.category.menuCategoryId = :categoryId")
    void clearCategoryFromItems(@Param("categoryId") String categoryId);

    @Query("SELECT COALESCE(MAX(m.sortOrder), 0) FROM MenuItem m WHERE m.restaurant.placeId = :placeId")
    Integer findMaxSortOrderByPlaceId(@Param("placeId") String placeId);

    long countByRestaurantPlaceIdAndActiveTrue(String placeId);

    long countByRestaurantPlaceIdAndActiveTrueAndAvailableTrue(String placeId);

    long countByRestaurantPlaceIdAndActiveTrueAndAvailableFalse(String placeId);

    @Query("SELECT m FROM MenuItem m JOIN m.restaurant r " +
            "WHERE r.active = true AND r.verificationStatus = 'APPROVED' " +
            "AND (:universityId IS NULL OR r.university.id = :universityId) " +
            "AND m.active = true AND m.available = true " +
            "ORDER BY m.recommendCount DESC, m.soldCount DESC")
    List<MenuItem> findTopTrending(@Param("universityId") String universityId, Pageable pageable);

    @Query("SELECT m FROM MenuItem m JOIN FETCH m.restaurant r " +
            "WHERE r.active = true AND r.verificationStatus = 'APPROVED' " +
            "AND m.active = true AND m.available = true AND m.price IS NOT NULL AND m.price > 0")
    List<MenuItem> findAllActiveApprovedWithRestaurant();

    @Query("SELECT m.restaurant.placeId, MIN(m.price), MAX(m.price) " +
            "FROM MenuItem m " +
            "WHERE m.restaurant.placeId IN :placeIds " +
            "AND m.active = true AND m.available = true AND m.price > 0 " +
            "GROUP BY m.restaurant.placeId")
    List<Object[]> findPriceRangeByPlaceIds(@Param("placeIds") Collection<String> placeIds);

    @Query("SELECT MIN(m.price), MAX(m.price) " +
            "FROM MenuItem m " +
            "WHERE m.restaurant.placeId = :placeId " +
            "AND m.active = true AND m.available = true AND m.price > 0")
    List<Object[]> findPriceRangeByPlaceId(@Param("placeId") String placeId);

    @Query("SELECT m FROM MenuItem m " +
            "WHERE m.restaurant.placeId IN :placeIds " +
            "AND m.active = true AND m.available = true " +
            "ORDER BY m.signature DESC, m.recommendCount DESC, m.sortOrder ASC")
    List<MenuItem> findFeaturedByPlaceIds(@Param("placeIds") Collection<String> placeIds);
}
