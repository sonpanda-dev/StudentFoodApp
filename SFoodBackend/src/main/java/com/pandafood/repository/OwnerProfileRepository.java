package com.pandafood.repository;

import com.pandafood.entity.OwnerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OwnerProfileRepository extends JpaRepository<OwnerProfile, String> {

    Optional<OwnerProfile> findByPlaceId(String placeId);

    boolean existsByPlaceId(String placeId);
}
