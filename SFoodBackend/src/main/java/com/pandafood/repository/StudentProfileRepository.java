package com.pandafood.repository;

import com.pandafood.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentProfileRepository extends JpaRepository<StudentProfile, String> {

    Optional<StudentProfile> findByUserId(String userId);

    Optional<StudentProfile> findByUserUserId(String userId);

    org.springframework.data.domain.Page<StudentProfile> findAllByOrderByRewardPointsDescTotalReviewsDesc(org.springframework.data.domain.Pageable pageable);

    @org.springframework.data.jpa.repository.Query(
            "SELECT u.university.id, u.fullName, sp.rewardPoints FROM StudentProfile sp JOIN sp.user u " +
            "WHERE u.university IS NOT NULL ORDER BY sp.rewardPoints DESC, sp.totalReviews DESC")
    java.util.List<Object[]> findTopStudentsPerUniversity();
}
