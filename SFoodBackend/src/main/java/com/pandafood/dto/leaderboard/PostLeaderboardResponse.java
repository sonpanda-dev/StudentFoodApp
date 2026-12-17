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
public class PostLeaderboardResponse {
    private int rank;
    private String postId;
    private String userId;
    private String userName;
    private String userAvatar;
    private String title;
    private String content;
    private double score;
    private int likeCount;
    private int commentCount;
    private Instant createdAt;
}
