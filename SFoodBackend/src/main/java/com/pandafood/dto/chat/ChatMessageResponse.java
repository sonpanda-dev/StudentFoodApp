package com.pandafood.dto.chat;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageResponse {

    private String messageId;
    private String conversationId;
    private String senderId;
    private String senderName;
    private String senderAvatar;
    private String receiverId;

    private String content;
    private String type;
    private boolean isRead;
    private Instant createdAt;
}
