package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.remote.api.InteractionApiService;

import java.util.HashMap;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class InteractionRemoteDataSource {

    private final InteractionApiService apiService;

    @Inject
    public InteractionRemoteDataSource(InteractionApiService apiService) {
        this.apiService = apiService;
    }

    public Completable recordInteraction(String userId, String refId, String refType, String interactionType) {
        Map<String, Object> body = new HashMap<>();
        body.put("userId", userId);
        body.put("refId", refId);
        body.put("refType", refType);
        body.put("interactionType", interactionType);
        return apiService.recordInteraction(body).ignoreElement();
    }

    public Completable removeInteraction(String refId, String refType, String interactionType) {
        return apiService.removeInteraction(refId, refType, interactionType);
    }

    public Single<Boolean> checkStatus(String refId, String refType, String interactionType, String userId) {
        return apiService.checkStatus(refId, refType, interactionType, userId)
                .map(res -> res != null && res.isSuccess() && Boolean.TRUE.equals(res.getData()));
    }

    public Single<Long> getCount(String refId, String refType, String interactionType) {
        return apiService.getCount(refId, refType, interactionType)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : 0L);
    }
}
