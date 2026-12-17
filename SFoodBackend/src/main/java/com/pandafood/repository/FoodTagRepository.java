package com.pandafood.repository;

import com.pandafood.entity.FoodTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodTagRepository extends JpaRepository<FoodTag, String> {

    List<FoodTag> findByActiveTrueOrderBySortOrderAscNameAsc();

    List<FoodTag> findByActiveTrueAndTypeIgnoreCaseOrderBySortOrderAscNameAsc(String type);

    List<FoodTag> findByActiveTrueAndGroupTypeIgnoreCaseOrderBySortOrderAscNameAsc(String groupType);

    java.util.Optional<FoodTag> findByCodeIgnoreCase(String code);

    boolean existsByNameIgnoreCaseAndTypeIgnoreCase(String name, String type);
}
