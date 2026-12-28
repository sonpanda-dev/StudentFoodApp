package com.pandafood.repository;

import com.pandafood.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    Page<Report> findByStatus(String status, Pageable pageable);

    Page<Report> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);

    Page<Report> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<Report> findByTargetTypeAndStatusOrderByCreatedAtDesc(String targetType, String status, Pageable pageable);

    Page<Report> findByTargetTypeOrderByCreatedAtDesc(String targetType, Pageable pageable);

    Page<Report> findByReporterUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

    List<Report> findByTargetTypeAndTargetId(String targetType, String targetId);

    boolean existsByReporterUserIdAndTargetTypeAndTargetIdAndStatus(String userId, String targetType, String targetId, String status);

    boolean existsByReporterUserIdAndTargetTypeAndTargetId(String userId, String targetType, String targetId);

    @Query("SELECT COUNT(DISTINCT r.reporter.userId) FROM Report r WHERE r.targetType = :targetType AND r.targetId = :targetId AND r.status = :status")
    long countDistinctReportersByTargetAndStatus(
            @Param("targetType") String targetType,
            @Param("targetId") String targetId,
            @Param("status") String status
    );

    long countByStatus(String status);

    long countByStatusAndTargetTypeIn(String status, java.util.Collection<String> targetTypes);

    long countByTargetTypeAndTargetId(String targetType, String targetId);

    Page<Report> findByTargetTypeInOrderByCreatedAtDesc(java.util.Collection<String> targetTypes, Pageable pageable);

    Page<Report> findByStatusAndTargetTypeInOrderByCreatedAtDesc(String status, java.util.Collection<String> targetTypes, Pageable pageable);
}
