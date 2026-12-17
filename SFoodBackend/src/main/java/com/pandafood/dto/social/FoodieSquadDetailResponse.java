package com.pandafood.dto.social;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodieSquadDetailResponse {

    private String squadId;
    private String name;
    private String emoji;
    private String description;
    private String category;
    private String location;
    private String rules;

    private String universityId;
    private String universityShortName;

    private int memberCount;
    private int maxMembers;
    private boolean isJoined;

    private String creatorId;
    private String creatorName;

    private List<SquadMemberResponse> members;
    private List<FoodieMeetupResponse> recentMeetups;

    private Instant createdAt;
}
