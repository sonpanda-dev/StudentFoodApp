package com.pandafood.repository;

import com.pandafood.entity.PointTitle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PointTitleRepository extends JpaRepository<PointTitle, String> {
    List<PointTitle> findByActiveTrueOrderByMinPointsAscSortOrderAsc();
    List<PointTitle> findAllByOrderByMinPointsAscSortOrderAsc();
    Optional<PointTitle> findByCodeIgnoreCase(String code);
}
