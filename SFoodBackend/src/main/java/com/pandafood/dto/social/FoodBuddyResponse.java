package com.pandafood.dto.social;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodBuddyResponse {

    private String requestId;
    private String userId;
    private String userName;
    private String userAvatar;

    private String universityId;
    private String universityName;
    private String universityShortName;

    private String mealType;
    private String message;
    private String location;
    private String placeId;
    private String status;

    private int interestedCount;
    private boolean isInterested;
    private String myInterestStatus; // PENDING, ACCEPTED, DECLINED, or null
    private int pendingCount;
    private int acceptedCount;
    private String tempConversationId;
    private boolean canAccessGroupChat;
    private List<String> interestedUserIds;

    private Instant createdAt;
}
