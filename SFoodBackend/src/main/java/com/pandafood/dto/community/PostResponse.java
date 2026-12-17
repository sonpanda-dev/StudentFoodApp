package com.pandafood.dto.community;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostResponse {

    private String postId;
    private String userId;
    private String authorName;
    private String authorAvatar;
    private String userBadge;

    private String title;
    private String content;
    private List<String> images;
    private String videoUrl;
    private String thumbnailUrl;

    private String placeId;
    private String locationName;

    private String universityId;
    private String universityName;
    private String universityShortName;

    private Integer likeCount;
    private Integer commentCount;
    private Integer shareCount;
    private Integer saveCount;

    private Boolean isLiked;
    private Boolean isSaved;

    private Instant createdAt;
    private Instant updatedAt;
}
