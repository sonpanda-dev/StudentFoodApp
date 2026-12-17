package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.remote.api.AiBackendApiService;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class AiBackendRemoteDataSource {

    private final AiBackendApiService aiBackendApiService;

    @Inject
    public AiBackendRemoteDataSource(AiBackendApiService aiBackendApiService) {
        this.aiBackendApiService = aiBackendApiService;
    }

    public Single<Map<String, Object>> askStudentAi(Map<String, Object> request) {
        return aiBackendApiService.askStudentAi(request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<List<Map<String, Object>>> getChatHistory(String sessionId) {
        return aiBackendApiService.getChatHistory(sessionId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<List<String>> getQuickPrompts() {
        return aiBackendApiService.getQuickPrompts()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String>emptyList());
    }

    public Single<List<Map<String, Object>>> getTopRecommendations() {
        return aiBackendApiService.getTopRecommendations()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Completable clearChatHistory() {
        return aiBackendApiService.clearChatHistory();
    }
}
