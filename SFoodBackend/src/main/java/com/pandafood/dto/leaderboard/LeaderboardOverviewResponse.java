package com.pandafood.dto.leaderboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaderboardOverviewResponse {
    private List<UserLeaderboardResponse> users;
    private List<PlaceLeaderboardResponse> places;
    private List<ReviewLeaderboardResponse> reviews;
    private List<PostLeaderboardResponse> posts;
    private List<UniversityLeaderboardResponse> universities;
}
