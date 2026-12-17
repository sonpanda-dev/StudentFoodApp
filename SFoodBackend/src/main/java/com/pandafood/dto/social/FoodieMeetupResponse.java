package com.pandafood.dto.social;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodieMeetupResponse {

    private String meetupId;
    private String squadId;
    private String squadName;
    private String title;

    private String creatorId;
    private String creatorName;
    private String creatorAvatar;

    private String placeId;
    private String placeName;
    private String placeAddress;

    private String dateTime;
    private int targetMembers;
    private int currentParticipants;
    private boolean isJoined;
    private String status;

    private List<SquadMemberResponse> participants;

    private Instant createdAt;
}
