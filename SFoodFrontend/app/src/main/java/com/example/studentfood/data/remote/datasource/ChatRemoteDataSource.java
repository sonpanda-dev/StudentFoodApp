package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.dto.PageResponse;
import com.example.studentfood.data.remote.api.ChatApiService;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class ChatRemoteDataSource {

    private final ChatApiService chatApiService;

    @Inject
    public ChatRemoteDataSource(ChatApiService chatApiService) {
        this.chatApiService = chatApiService;
    }

    public Single<List<Map<String, Object>>> getConversations() {
        return chatApiService.getConversations()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Map<String, Object>> createOrGetConversation(Map<String, Object> request) {
        return chatApiService.createOrGetConversation(request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> getConversationDetail(String conversationId) {
        return chatApiService.getConversationDetail(conversationId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<PageResponse<Map<String, Object>>> getMessages(String conversationId, int page, int size) {
        return chatApiService.getMessages(conversationId, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> sendMessage(String conversationId, Map<String, Object> request) {
        return chatApiService.sendMessage(conversationId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable markAsRead(String conversationId) {
        return chatApiService.markAsRead(conversationId);
    }

    public Completable deleteConversation(String conversationId) {
        return chatApiService.deleteConversation(conversationId);
    }

    public Single<PageResponse<Map<String, Object>>> getSquadMessages(String squadId, int page, int size) {
        return chatApiService.getSquadMessages(squadId, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> sendSquadMessage(String squadId, Map<String, Object> request) {
        return chatApiService.sendSquadMessage(squadId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }
}
