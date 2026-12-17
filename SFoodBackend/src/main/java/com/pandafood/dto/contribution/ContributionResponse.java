package com.pandafood.dto.contribution;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContributionResponse {
    private String contributionId;
    private String placeId;
    private String imageUrl;
    private String caption;
    private Boolean isCover;
    private String status;
    private String contributorId;
    private String contributorName;
    private Integer rewardPointsAdded;
    private Instant createdAt;
    private Instant reviewedAt;
}
