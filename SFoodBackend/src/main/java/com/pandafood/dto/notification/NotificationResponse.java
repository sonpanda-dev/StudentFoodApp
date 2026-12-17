package com.pandafood.dto.notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private String notificationId;
    private String userId;
    private String senderId;
    private String title;
    private String content;
    private String type;
    private String refId;
    private String refType;
    private String actionType;
    private boolean read;
    private Instant sendDate;
    private Instant createdAt;
    private String avatarUrl;
}
