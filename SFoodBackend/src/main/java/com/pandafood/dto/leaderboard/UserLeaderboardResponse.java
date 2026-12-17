package com.pandafood.dto.leaderboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLeaderboardResponse {
    private int rank;
    private String userId;
    private String userName;
    private String avatarUrl;
    private String university;
    private double score;
    private int reviewCount;
    private int weeklyReviewCount;
    private float averageReviewRating;
    private int likeCount;
    private int approvedPhotoCount;
    private int checkInCount;
    private int streak;
    private String featuredReview;
    private String featuredPost;
    private String featuredPlace;
}
