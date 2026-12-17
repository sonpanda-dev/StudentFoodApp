package com.pandafood.repository;

import com.pandafood.entity.FoodieMeetup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FoodieMeetupRepository extends JpaRepository<FoodieMeetup, String> {

    Optional<FoodieMeetup> findByMeetupId(String meetupId);

    List<FoodieMeetup> findBySquadSquadIdOrderByCreatedAtDesc(String squadId);

    List<FoodieMeetup> findBySquadSquadIdAndStatusOrderByCreatedAtDesc(String squadId, String status);

    List<FoodieMeetup> findByRestaurantPlaceId(String placeId);

    List<FoodieMeetup> findByStatus(String status);
}
