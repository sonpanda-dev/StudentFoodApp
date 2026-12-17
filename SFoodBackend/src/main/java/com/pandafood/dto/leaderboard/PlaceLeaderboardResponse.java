package com.pandafood.dto.leaderboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceLeaderboardResponse {
    private int rank;
    private String restaurantId;
    private String restaurantName;
    private String imageUrl;
    private double score;
    private double averageRating;
    private int reviewCount;
    private int weeklyReviewCount;
    private int favoriteCount;
    private int viewCount;
    private String universityNearby;
    private String distanceDisplay;
    private String universityId;
    private String address;
}
