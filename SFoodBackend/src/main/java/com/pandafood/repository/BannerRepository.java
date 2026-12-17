package com.pandafood.repository;

import com.pandafood.entity.Banner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface BannerRepository extends JpaRepository<Banner, String> {

    @Query("SELECT b FROM Banner b WHERE b.active = true " +
            "AND (b.startDate IS NULL OR b.startDate <= :now) " +
            "AND (b.endDate IS NULL OR b.endDate >= :now) " +
            "AND (:categoryId IS NULL OR b.categoryId IS NULL OR b.categoryId = :categoryId) " +
            "ORDER BY b.sortOrder ASC, b.createdAt DESC")
    List<Banner> findValidBanners(@Param("now") Instant now, @Param("categoryId") String categoryId);
}
