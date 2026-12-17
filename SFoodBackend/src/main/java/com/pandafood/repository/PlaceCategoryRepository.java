package com.pandafood.repository;

import com.pandafood.entity.PlaceCategory;
import com.pandafood.entity.PlaceCategoryId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface PlaceCategoryRepository extends JpaRepository<PlaceCategory, PlaceCategoryId> {
    List<PlaceCategory> findByPlaceId(String placeId);
    List<PlaceCategory> findByPlaceIdIn(Collection<String> placeIds);
    List<PlaceCategory> findByCategoryId(String categoryId);
    long countByCategoryId(String categoryId);
    void deleteByPlaceId(String placeId);
}
