package com.pandafood.dto.owner;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OwnerReviewResponse {

    private String reviewId;
    private String userId;
    private String userName;
    private String userAvatar;
    private BigDecimal rating;
    private String content;
    private List<String> mediaUrls;
    private Instant createdAt;
    private String ownerReply;
    private Instant ownerReplyAt;
    private boolean isReplied;
}
