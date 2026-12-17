package com.pandafood.dto.admin;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminRecentActivityResponse {

    private String id;
    private String type; // CLAIM_APPROVED, CLAIM_REJECTED, REPORT_RESOLVED, USER_BANNED, PLACE_VERIFIED
    private String title;
    private String description;
    private Instant timestamp;
    private String targetId;
    private String actorName;
}
