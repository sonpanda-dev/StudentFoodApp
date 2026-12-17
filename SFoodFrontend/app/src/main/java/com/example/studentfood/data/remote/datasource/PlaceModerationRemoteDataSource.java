package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.dto.PageResponse;
import com.example.studentfood.data.remote.api.PlaceClaimApiService;
import com.example.studentfood.data.remote.api.PlaceContributionApiService;
import com.example.studentfood.data.remote.api.PlaceSuggestionApiService;
import com.example.studentfood.data.remote.api.ReportApiService;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class PlaceModerationRemoteDataSource {

    private final PlaceClaimApiService claimApiService;
    private final PlaceContributionApiService contributionApiService;
    private final PlaceSuggestionApiService suggestionApiService;
    private final ReportApiService reportApiService;

    @Inject
    public PlaceModerationRemoteDataSource(
            PlaceClaimApiService claimApiService,
            PlaceContributionApiService contributionApiService,
            PlaceSuggestionApiService suggestionApiService,
            ReportApiService reportApiService
    ) {
        this.claimApiService = claimApiService;
        this.contributionApiService = contributionApiService;
        this.suggestionApiService = suggestionApiService;
        this.reportApiService = reportApiService;
    }

    // --- Claims ---
    public Single<Map<String, Object>> submitPlaceClaim(Map<String, Object> request) {
        return claimApiService.submitPlaceClaim(request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> getMyLatestClaim() {
        return claimApiService.getMyLatestClaim()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<List<Map<String, Object>>> getMyClaims() {
        return claimApiService.getMyClaims()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Map<String, Object>> getClaimDetail(String claimId) {
        return claimApiService.getClaimDetail(claimId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable cancelClaim(String claimId) {
        return claimApiService.cancelClaim(claimId);
    }

    public Single<Map<String, Object>> resubmitClaim(String claimId, Map<String, Object> request) {
        return claimApiService.resubmitClaim(claimId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    // --- Photo Contributions ---
    public Single<List<Map<String, Object>>> getApprovedContributions(String placeId) {
        return contributionApiService.getApprovedContributions(placeId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Map<String, Object>> createContribution(String placeId, Map<String, Object> request) {
        return contributionApiService.createContribution(placeId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<List<Map<String, Object>>> getPendingContributions() {
        return getPendingContributions(0, 50)
                .map(page -> page != null && page.getContent() != null ? page.getContent() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<PageResponse<Map<String, Object>>> getPendingContributions(int page, int size) {
        return contributionApiService.getPendingContributions(page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> updateContributionStatus(String contributionId, String status) {
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("status", status);
        return contributionApiService.updateContributionStatus(contributionId, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    // --- Suggestions ---
    public Single<Map<String, Object>> submitSuggestion(Map<String, Object> request) {
        return suggestionApiService.submitSuggestion(request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<PageResponse<Map<String, Object>>> getMySuggestions(int page, int size) {
        return suggestionApiService.getMySuggestions(page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<PageResponse<Map<String, Object>>> getAllSuggestions(String status, int page, int size) {
        return suggestionApiService.getAllSuggestions(status, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> reviewSuggestion(String placeId, String status) {
        return reviewSuggestion(placeId, status, null);
    }

    public Single<Map<String, Object>> reviewSuggestion(String placeId, String status, String reviewNote) {
        java.util.Map<String, String> body = new java.util.HashMap<>();
        body.put("status", status != null ? status : "APPROVED");
        if (reviewNote != null && !reviewNote.trim().isEmpty()) {
            body.put("reviewNote", reviewNote.trim());
        }
        return suggestionApiService.reviewSuggestion(placeId, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    // --- Reports ---
    public Single<Map<String, Object>> createReport(Map<String, Object> request) {
        return reportApiService.createReport(request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<PageResponse<Map<String, Object>>> getMyReports(int page, int size) {
        return reportApiService.getMyReports(page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }
}
