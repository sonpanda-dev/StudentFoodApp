package com.pandafood.dto.social;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SquadMemberResponse {

    private String userId;
    private String fullName;
    private String avatarUrl;
    private String universityName;
    private String role; // LEADER, MEMBER
    private Instant joinedAt;
}
