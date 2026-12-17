package com.pandafood.dto.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiChatRequest {

    @NotBlank(message = "Nội dung câu hỏi không được để trống.")
    @Size(max = 1000, message = "Câu hỏi vượt quá giới hạn 1000 ký tự.")
    private String message;

    private String universityId;

    private String sessionId;

    private Double budget;

    private String userPreferences;

    private List<ChatMessageItem> conversationHistory;

    // Lịch sử hội thoại theo contract app: [{role: "user"|"assistant", content}]
    private List<HistoryItem> history;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HistoryItem {
        private String role; // user | assistant
        private String content;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatMessageItem {
        private String messageType; // USER, AI
        private String content;
    }
}
