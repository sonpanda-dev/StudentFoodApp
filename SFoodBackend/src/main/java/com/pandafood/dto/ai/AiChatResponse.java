package com.pandafood.dto.ai;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiChatResponse {

    private String sessionId;
    private String message;
    private List<AiPlaceRecommendation> recommendations;

    public boolean hasRecommendations() {
        return recommendations != null && !recommendations.isEmpty();
    }
}
