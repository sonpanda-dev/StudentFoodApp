package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.dto.PageResponse;
import com.example.studentfood.data.remote.api.OwnerApiService;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class OwnerRemoteDataSource {

    private final OwnerApiService ownerApiService;

    @Inject
    public OwnerRemoteDataSource(OwnerApiService ownerApiService) {
        this.ownerApiService = ownerApiService;
    }

    public Single<Map<String, Object>> getOwnerProfile() {
        return ownerApiService.getOwnerProfile()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> updateOwnerProfile(Map<String, Object> request) {
        return ownerApiService.updateOwnerProfile(request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> getOwnerPlace() {
        return ownerApiService.getOwnerPlace()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> updateOwnerPlace(Map<String, Object> request) {
        return ownerApiService.updateOwnerPlace(request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> getOwnerMenu() {
        return ownerApiService.getOwnerMenu()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<List<Map<String, Object>>> getOwnerPromotions() {
        return ownerApiService.getOwnerPromotions()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Map<String, Object>> getOwnerStats() {
        return ownerApiService.getOwnerStats()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    // ================== CLAIMS ==================

    public Single<Map<String, Object>> submitPlaceClaim(Map<String, Object> request) {
        return ownerApiService.submitPlaceClaim(request)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return res.getData();
                    }
                    String msg = (res != null && res.getMessage() != null) ? res.getMessage() : "Không thể nộp hồ sơ claim";
                    throw new RuntimeException(msg);
                });
    }

    public Single<Map<String, Object>> getMyLatestClaim() {
        return ownerApiService.getMyLatestClaim()
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return res.getData();
                    }
                    return Collections.<String, Object>emptyMap(); // empty placeholder if none
                });
    }

    public Completable cancelClaim(int claimId) {
        return ownerApiService.cancelClaim(claimId)
                .ignoreElement();
    }

    // ================== PLACE DELETE REQUEST ==================

    public Completable requestDeletePlace(String reason) {
        return ownerApiService.requestDeletePlace(Collections.singletonMap("reason", reason))
                .ignoreElement();
    }

    public Completable cancelDeletePlaceRequest() {
        return ownerApiService.cancelDeletePlaceRequest()
                .ignoreElement();
    }

    // ================== LOCATION CHANGE REQUEST ==================

    public Single<Map<String, Object>> getLatestLocationChangeRequest() {
        return ownerApiService.getLatestLocationChangeRequest()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null)
                        ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> submitLocationChangeRequest(Map<String, Object> request) {
        return ownerApiService.submitLocationChangeRequest(request)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return res.getData();
                    }
                    String msg = (res != null && res.getMessage() != null)
                            ? res.getMessage() : "Không thể gửi yêu cầu đổi địa chỉ";
                    throw new RuntimeException(msg);
                });
    }

    public Completable cancelLocationChangeRequest() {
        return ownerApiService.cancelLocationChangeRequest()
                .ignoreElement();
    }

    // ================== REVIEWS ==================

    public Single<List<Map<String, Object>>> getOwnerClaims() {
        return ownerApiService.getOwnerClaims()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Map<String, Object>> getDashboardOverview() {
        return ownerApiService.getDashboardOverview()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<PageResponse<Map<String, Object>>> getOwnerReviews(Boolean replied, int page, int size) {
        return ownerApiService.getOwnerReviews(replied, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> replyReview(String reviewId, Map<String, Object> request) {
        return ownerApiService.replyReview(reviewId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }
}
