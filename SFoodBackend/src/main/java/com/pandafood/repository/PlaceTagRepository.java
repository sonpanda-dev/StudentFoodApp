package com.pandafood.repository;

import com.pandafood.entity.PlaceTag;
import com.pandafood.entity.PlaceTagId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlaceTagRepository extends JpaRepository<PlaceTag, PlaceTagId> {

    @Query("SELECT pt FROM PlaceTag pt JOIN FETCH pt.tag t WHERE pt.placeId = :placeId AND t.active = true ORDER BY pt.voteCount DESC, t.sortOrder ASC")
    List<PlaceTag> findActiveByPlaceIdOrderByVoteCountDesc(@Param("placeId") String placeId);

    Optional<PlaceTag> findByPlaceIdAndTagId(String placeId, String tagId);

    List<PlaceTag> findByPlaceIdIn(Collection<String> placeIds);

    void deleteByPlaceId(String placeId);

    @Query("SELECT pt.placeId FROM PlaceTag pt WHERE pt.tagId = :tagId AND pt.voteCount >= :minVotes ORDER BY pt.voteCount DESC")
    List<String> findPlaceIdsByTagId(@Param("tagId") String tagId, @Param("minVotes") int minVotes);
}
