package com.pandafood.dto.admin;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminContentStatsResponse {

    private int totalReviews;
    private int totalPosts;
    private int totalComments;
    private int activeUsers;
}
