// domain/repository/GeminiRepository.java
package com.example.studentfood.domain.repository.common;

import com.example.studentfood.domain.model.common.AiResponse;
import com.example.studentfood.domain.model.chat.ChatMessage;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

/** Contract ở tầng domain. Chỉ dùng domain model, không lộ GeminiRequest/GeminiResponse. */
public interface GeminiRepository {
    Single<AiResponse> generateResponse(List<ChatMessage> conversationHistory, String userPreferences);
    Single<List<ChatMessage>> getChatHistory(String sessionId);
    Single<List<String>> getQuickPrompts();
    Completable clearChatHistory();
}