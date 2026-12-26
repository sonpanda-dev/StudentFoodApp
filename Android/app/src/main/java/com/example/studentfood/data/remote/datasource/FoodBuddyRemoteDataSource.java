package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.dto.PageResponse;
import com.example.studentfood.data.remote.api.FoodBuddyApiService;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class FoodBuddyRemoteDataSource {

    private final FoodBuddyApiService foodBuddyApiService;

    @Inject
    public FoodBuddyRemoteDataSource(FoodBuddyApiService foodBuddyApiService) {
        this.foodBuddyApiService = foodBuddyApiService;
    }

    public Single<PageResponse<Map<String, Object>>> getFoodBuddyRequests(int page, int size, String universityId, String mealType) {
        return foodBuddyApiService.getFoodBuddyRequests(page, size, universityId, mealType)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> getFoodBuddyDetail(String requestId) {
        return foodBuddyApiService.getFoodBuddyDetail(requestId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> createFoodBuddyRequest(Map<String, Object> request) {
        return foodBuddyApiService.createFoodBuddyRequest(request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> expressInterest(String requestId, Map<String, Object> request) {
        return foodBuddyApiService.expressInterest(requestId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<List<Map<String, Object>>> getInterests(String requestId) {
        return foodBuddyApiService.getInterests(requestId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Map<String, Object>> respondToInterest(String requestId, String userId, String status) {
        return foodBuddyApiService.respondToInterest(requestId, userId, status)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> updateFoodBuddyStatus(String requestId, String status) {
        return foodBuddyApiService.updateFoodBuddyStatus(requestId, Collections.singletonMap("status", status))
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> getTempChatInfo(String requestId) {
        return foodBuddyApiService.getTempChatInfo(requestId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<PageResponse<Map<String, Object>>> getTempChatMessages(String requestId, int page, int size) {
        return foodBuddyApiService.getTempChatMessages(requestId, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> sendTempChatMessage(String requestId, String content) {
        return foodBuddyApiService.sendTempChatMessage(requestId, Collections.<String, Object>singletonMap("content", content))
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable deleteFoodBuddyRequest(String requestId) {
        return foodBuddyApiService.deleteFoodBuddyRequest(requestId);
    }

    public Single<PageResponse<Map<String, Object>>> getSquads(int page, int size, String universityId, String keyword) {
        return foodBuddyApiService.getSquads(page, size, universityId, keyword)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> getSquadDetail(String squadId) {
        return foodBuddyApiService.getSquadDetail(squadId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> createSquad(Map<String, Object> request) {
        return foodBuddyApiService.createSquad(request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> joinSquad(String squadId) {
        return foodBuddyApiService.joinSquad(squadId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<List<Map<String, Object>>> getSquadMembers(String squadId) {
        return foodBuddyApiService.getSquadMembers(squadId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<List<Map<String, Object>>> getSquadMeetups(String squadId) {
        return foodBuddyApiService.getSquadMeetups(squadId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Map<String, Object>> createSquadMeetup(String squadId, Map<String, Object> request) {
        return foodBuddyApiService.createSquadMeetup(squadId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> joinMeetup(String meetupId) {
        return foodBuddyApiService.joinMeetup(meetupId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }
}
