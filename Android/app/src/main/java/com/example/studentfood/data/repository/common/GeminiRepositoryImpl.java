package com.example.studentfood.data.repository.common;

import android.util.Log;

import com.example.studentfood.data.remote.datasource.AiBackendRemoteDataSource;
import com.example.studentfood.domain.model.place.AiPlaceRecommendation;
import com.example.studentfood.domain.model.common.AiResponse;
import com.example.studentfood.domain.model.chat.ChatMessage;
import com.example.studentfood.domain.repository.common.GeminiRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

/**
 * GeminiRepository implementation.
 * Delegating entirely to StudentFood Backend AI Controller (/api/v1/ai/chat).
 * No API keys or direct third-party AI calls on the client.
 */
@Singleton
public class GeminiRepositoryImpl implements GeminiRepository {

    private static final String TAG = "GeminiRepository";

    private final AiBackendRemoteDataSource aiBackendRemoteDataSource;

    @Inject
    public GeminiRepositoryImpl(AiBackendRemoteDataSource aiBackendRemoteDataSource) {
        this.aiBackendRemoteDataSource = aiBackendRemoteDataSource;
    }

    @Override
    public Single<AiResponse> generateResponse(List<ChatMessage> conversationHistory, String userPreferences) {
        String lastMsg = "";
        if (conversationHistory != null && !conversationHistory.isEmpty()) {
            for (int i = conversationHistory.size() - 1; i >= 0; i--) {
                ChatMessage m = conversationHistory.get(i);
                if (m != null && m.messageType == ChatMessage.MessageType.USER) {
                    lastMsg = m.content;
                    break;
                }
            }
        }

        Map<String, Object> backendReq = new HashMap<>();
        backendReq.put("message", lastMsg);
        if (userPreferences != null) {
            backendReq.put("userPreferences", userPreferences);
        }
        if (conversationHistory != null && conversationHistory.size() > 1) {
            List<Map<String, String>> history = new ArrayList<>();
            for (ChatMessage m : conversationHistory) {
                if (m == null || m.content == null) continue;
                Map<String, String> item = new HashMap<>();
                item.put("role", m.messageType == ChatMessage.MessageType.USER ? "user" : "assistant");
                item.put("content", m.content);
                history.add(item);
            }
            if (!history.isEmpty()) {
                backendReq.put("history", history);
            }
        }

        return aiBackendRemoteDataSource.askStudentAi(backendReq)
                .map(this::parseBackendAiResponse)
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<String>> getQuickPrompts() {
        return aiBackendRemoteDataSource.getQuickPrompts()
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<ChatMessage>> getChatHistory(String sessionId) {
        return aiBackendRemoteDataSource.getChatHistory(sessionId)
                .map(rows -> {
                    List<ChatMessage> history = new ArrayList<>();
                    if (rows != null) {
                        for (Map<String, Object> row : rows) {
                            if (row == null || row.get("content") == null) continue;
                            String content = String.valueOf(row.get("content"));
                            String role = row.get("role") != null ? String.valueOf(row.get("role")).trim().toUpperCase() : "ASSISTANT";
                            ChatMessage msg = "USER".equals(role)
                                    ? ChatMessage.user(content)
                                    : ChatMessage.ai(content);
                            history.add(msg);
                        }
                    }
                    return history;
                })
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable clearChatHistory() {
        return aiBackendRemoteDataSource.clearChatHistory()
                .subscribeOn(Schedulers.io());
    }

    @SuppressWarnings("unchecked")
    private AiResponse parseBackendAiResponse(Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            return AiResponse.text("Chào bạn! Mình có thể giúp gì về ẩm thực sinh viên hôm nay?");
        }
        String message = data.get("message") != null ? String.valueOf(data.get("message")) : "Gợi ý quán ăn cho bạn:";
        List<AiPlaceRecommendation> recommendations = new ArrayList<>();

        Object recsObj = data.get("recommendations");
        if (recsObj instanceof List) {
            for (Object obj : (List<?>) recsObj) {
                if (obj instanceof Map) {
                    Map<String, Object> rMap = (Map<String, Object>) obj;
                    AiPlaceRecommendation rec = new AiPlaceRecommendation();
                    rec.placeId = String.valueOf(rMap.get("placeId"));
                    rec.placeName = String.valueOf(rMap.get("placeName"));
                    if (rMap.get("shortDescription") != null) rec.shortDescription = String.valueOf(rMap.get("shortDescription"));
                    if (rMap.get("imageUrl") != null) rec.imageUrl = String.valueOf(rMap.get("imageUrl"));
                    if (rMap.get("rating") != null) {
                        try { rec.rating = Float.parseFloat(String.valueOf(rMap.get("rating"))); } catch (Exception ignored) {}
                    }
                    if (rMap.get("address") != null) rec.address = String.valueOf(rMap.get("address"));
                    if (rMap.get("reason") != null) rec.reason = String.valueOf(rMap.get("reason"));
                    if (rMap.get("totalReviews") != null) {
                        try { rec.totalReviews = Integer.parseInt(String.valueOf(rMap.get("totalReviews"))); } catch (Exception ignored) {}
                    }
                    if (rMap.get("priceRange") != null) rec.priceRange = String.valueOf(rMap.get("priceRange"));
                    if (rMap.get("cuisine") != null) rec.cuisine = String.valueOf(rMap.get("cuisine"));
                    if (rMap.get("latitude") != null) {
                        try { rec.latitude = Double.parseDouble(String.valueOf(rMap.get("latitude"))); } catch (Exception ignored) {}
                    }
                    if (rMap.get("longitude") != null) {
                        try { rec.longitude = Double.parseDouble(String.valueOf(rMap.get("longitude"))); } catch (Exception ignored) {}
                    }
                    recommendations.add(rec);
                }
            }
        }

        return recommendations.isEmpty() ? AiResponse.text(message) : AiResponse.withRecommendations(message, recommendations);
    }
}
