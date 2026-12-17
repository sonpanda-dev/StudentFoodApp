package com.pandafood.dto.social;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodieSquadResponse {

    private String squadId;
    private String name;
    private String emoji;
    private String description;
    private String category;
    private String location;

    private String universityId;
    private String universityShortName;

    private int memberCount;
    private int maxMembers;
    private boolean isJoined;

    private String creatorId;
    private String creatorName;

    private Instant createdAt;
}
