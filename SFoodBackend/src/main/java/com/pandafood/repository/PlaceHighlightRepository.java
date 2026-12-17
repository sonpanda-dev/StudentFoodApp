package com.pandafood.repository;

import com.pandafood.entity.PlaceHighlight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaceHighlightRepository extends JpaRepository<PlaceHighlight, String> {

    List<PlaceHighlight> findByRestaurantPlaceIdAndActiveTrueOrderBySortOrderAscCreatedAtDesc(String placeId);
}
