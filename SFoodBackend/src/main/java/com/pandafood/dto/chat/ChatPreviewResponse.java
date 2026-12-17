package com.pandafood.dto.chat;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatPreviewResponse {

    private String conversationId;
    private String partnerId;
    private String partnerName;
    private String partnerAvatar;
    private String partnerUniversity;

    private String lastMessage;
    private Long lastMessageTimestamp;
    private int unreadCount;
}
