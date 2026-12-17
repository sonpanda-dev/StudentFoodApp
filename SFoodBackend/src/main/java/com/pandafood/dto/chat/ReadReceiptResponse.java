package com.pandafood.dto.chat;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadReceiptResponse {

    private String conversationId;
    private String readByUserId;
    private Instant readAt;
    private int updatedCount;
}
