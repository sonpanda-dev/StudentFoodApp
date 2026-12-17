package com.pandafood.repository;

import com.pandafood.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UniversityRepository extends JpaRepository<University, String> {
    Optional<University> findByShortNameIgnoreCase(String shortName);
    List<University> findByProvinceIgnoreCase(String province);
    List<University> findByProvinceIgnoreCaseAndActiveTrue(String province);
    List<University> findByActiveTrue();
}
