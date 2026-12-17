package com.pandafood.dto.review;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponse {
    private String commentId;
    private String targetId;
    private AuthorSummary author;
    private String content;
    private Integer depth;
    private String replyToUserId;
    private String replyToUserName;
    private Integer likeCount;
    private Instant createdAt;
    private List<CommentResponse> replies;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthorSummary {
        private String userId;
        private String fullName;
        private String avatarUrl;
    }
}
