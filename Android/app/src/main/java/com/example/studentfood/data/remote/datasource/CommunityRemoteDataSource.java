package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.dto.PageResponse;
import com.example.studentfood.data.remote.api.CommunityApiService;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class CommunityRemoteDataSource {

    private final CommunityApiService communityApiService;

    @Inject
    public CommunityRemoteDataSource(CommunityApiService communityApiService) {
        this.communityApiService = communityApiService;
    }

    public Single<PageResponse<Map<String, Object>>> getPosts(int page, int size, String universityId, String placeId, String sortBy) {
        return communityApiService.getPosts(page, size, universityId, placeId, sortBy)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> getPostDetail(String postId) {
        return communityApiService.getPostDetail(postId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> createPost(Map<String, Object> request) {
        return communityApiService.createPost(request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> updatePost(String postId, Map<String, Object> request) {
        return communityApiService.updatePost(postId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable deletePost(String postId) {
        return communityApiService.deletePost(postId);
    }

    public Single<PageResponse<Map<String, Object>>> getVideos(int page, int size) {
        return communityApiService.getVideos(page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> createVideo(Map<String, Object> request) {
        return communityApiService.createVideo(request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> likePost(String postId) {
        return communityApiService.likePost(postId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> savePost(String postId) {
        return communityApiService.savePost(postId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> sharePost(String postId) {
        return communityApiService.sharePost(postId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<List<Map<String, Object>>> getComments(String postId) {
        return communityApiService.getComments(postId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Map<String, Object>> createComment(String postId, Map<String, Object> request) {
        return communityApiService.createComment(postId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<PageResponse<Map<String, Object>>> getUserPosts(String userId, int page, int size) {
        return communityApiService.getUserPosts(userId, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<PageResponse<Map<String, Object>>> getSavedPosts(int page, int size) {
        return communityApiService.getSavedPosts(page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }
}
