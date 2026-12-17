package com.pandafood.dto.leaderboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UniversityLeaderboardResponse {
    private int rank;
    private String universityId;
    private String name;
    private String shortName;
    private String logoUrl;
    private double score;
    private double weeklyScore;
    private double perCapitaScore;
    private int studentCount;
    private int placeCount;
    private int weeklyReviewCount;
    private int weeklyCheckInCount;
    private int weeklyPostCount;
    private int approvedContributionCount;
    private String mvpUserName;
    private double gapToNextRank;
    private String rankingMode;
    private String description;
}
