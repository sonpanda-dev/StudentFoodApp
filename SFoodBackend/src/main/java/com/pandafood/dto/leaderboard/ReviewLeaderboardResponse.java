package com.pandafood.dto.leaderboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewLeaderboardResponse {
    private int rank;
    private String reviewId;
    private String restaurantId;
    private String restaurantName;
    private String userId;
    private String userName;
    private String userAvatar;
    private double score;
    private Double rating;
    private String content;
    private int likeCount;
    private int commentCount;
    private Instant createdAt;
}
