package com.pandafood.repository;

import com.pandafood.entity.MeetupParticipant;
import com.pandafood.entity.MeetupParticipantId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MeetupParticipantRepository extends JpaRepository<MeetupParticipant, MeetupParticipantId> {

    List<MeetupParticipant> findByMeetupId(String meetupId);

    boolean existsByMeetupIdAndUserId(String meetupId, String userId);

    Optional<MeetupParticipant> findByMeetupIdAndUserId(String meetupId, String userId);

    void deleteByMeetupIdAndUserId(String meetupId, String userId);

    int countByMeetupId(String meetupId);

    List<MeetupParticipant> findByUserId(String userId);
}
