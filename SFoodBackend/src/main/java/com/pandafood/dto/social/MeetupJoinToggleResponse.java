package com.pandafood.dto.social;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetupJoinToggleResponse {

    private boolean isJoined;
    private int currentParticipants;
    private int targetMembers;
    private String status;
}
