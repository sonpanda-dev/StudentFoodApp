package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.dto.PageResponse;
import com.example.studentfood.data.remote.api.AdminApiService;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class AdminRemoteDataSource {

    private final AdminApiService adminApiService;

    @Inject
    public AdminRemoteDataSource(AdminApiService adminApiService) {
        this.adminApiService = adminApiService;
    }

    public Single<Map<String, Object>> getDashboardOverview() {
        return adminApiService.getDashboardOverview()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> getContentStats() {
        return adminApiService.getContentStats()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<List<Map<String, Object>>> getRecentActivities() {
        return getRecentActivities(10);
    }

    public Single<List<Map<String, Object>>> getRecentActivities(int limit) {
        return adminApiService.getRecentActivities(limit)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<List<Float>> getChartData() {
        return getChartData(7);
    }

    public Single<List<Float>> getChartData(int days) {
        return adminApiService.getChartData(days)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Float>emptyList());
    }

    public Single<PageResponse<Map<String, Object>>> getClaims(String status, int page, int size) {
        return adminApiService.getClaims(status, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> getClaimDetail(String claimId) {
        return adminApiService.getClaimDetail(claimId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable approveClaim(String claimId) {
        return adminApiService.approveClaim(claimId);
    }

    public Completable rejectClaim(String claimId, Map<String, Object> request) {
        return adminApiService.rejectClaim(claimId, request);
    }

    public Single<PageResponse<Map<String, Object>>> getReports(String status, String targetType, int page, int size) {
        return adminApiService.getReports(status, targetType, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> getReportDetail(String reportId) {
        return adminApiService.getReportDetail(reportId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable resolveReport(String reportId, Map<String, Object> request) {
        return adminApiService.resolveReport(reportId, request);
    }

    public Single<PageResponse<Map<String, Object>>> getUsers(String search, String role, String status, int page, int size) {
        return adminApiService.getUsers(search, role, status, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Completable updateUserStatus(String userId, String status) {
        return updateUserStatus(userId, status, null);
    }

    public Completable updateUserStatus(String userId, String status, String reason) {
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("status", status);
        if (reason != null && !reason.trim().isEmpty()) {
            body.put("reason", reason.trim());
        }
        return adminApiService.updateUserStatus(userId, body);
    }

    public Single<Map<String, Object>> getAdminProfile(String userId) {
        return adminApiService.getAdminProfile(userId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> updateAdminProfile(String userId, Map<String, Object> request) {
        return adminApiService.updateAdminProfile(userId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    // =========================================================================
    // ADMIN COMMUNITY MANAGEMENT
    // =========================================================================

    public Single<Map<String, Object>> getCommunityOverview() {
        return adminApiService.getCommunityOverview()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<PageResponse<Map<String, Object>>> getCommunityPosts(
            String search, String status, String mediaType, int page, int size
    ) {
        return adminApiService.getCommunityPosts(search, status, mediaType, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> updateCommunityPostStatus(String postId, boolean active, String reason) {
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("active", active);
        if (reason != null && !reason.trim().isEmpty()) {
            body.put("reason", reason.trim());
        }
        return adminApiService.updateCommunityPostStatus(postId, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable deleteCommunityPost(String postId) {
        return adminApiService.deleteCommunityPost(postId);
    }

    public Single<PageResponse<Map<String, Object>>> getCommunityComments(
            String search, String status, String targetType, int page, int size
    ) {
        return adminApiService.getCommunityComments(search, status, targetType, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> updateCommunityCommentStatus(String commentId, boolean deleted, String reason) {
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("deleted", deleted);
        if (reason != null && !reason.trim().isEmpty()) {
            body.put("reason", reason.trim());
        }
        return adminApiService.updateCommunityCommentStatus(commentId, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<PageResponse<Map<String, Object>>> getCommunitySquads(
            String search, String status, int page, int size
    ) {
        return adminApiService.getCommunitySquads(search, status, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> updateCommunitySquadStatus(String squadId, boolean active, String reason) {
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("active", active);
        if (reason != null && !reason.trim().isEmpty()) {
            body.put("reason", reason.trim());
        }
        return adminApiService.updateCommunitySquadStatus(squadId, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<PageResponse<Map<String, Object>>> getCommunityFoodBuddies(
            String search, String status, int page, int size
    ) {
        return adminApiService.getCommunityFoodBuddies(search, status, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> updateCommunityFoodBuddyStatus(String requestId, String status, String reason) {
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("status", status);
        if (reason != null && !reason.trim().isEmpty()) {
            body.put("reason", reason.trim());
        }
        return adminApiService.updateCommunityFoodBuddyStatus(requestId, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable deleteCommunityFoodBuddy(String requestId) {
        return adminApiService.deleteCommunityFoodBuddy(requestId);
    }

    public Single<PageResponse<Map<String, Object>>> getCommunityReports(
            String status, String targetType, int page, int size
    ) {
        return adminApiService.getCommunityReports(status, targetType, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    // =========================================================================
    // LAYER 1 ADMIN MANAGEMENT
    // =========================================================================

    public Single<PageResponse<Map<String, Object>>> getAdminPromotions(String status, String search, int page, int size) {
        return adminApiService.getAdminPromotions(status, search, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> approvePromotion(String promoId) {
        return adminApiService.approvePromotion(promoId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> rejectPromotion(String promoId, String reason) {
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        if (reason != null && !reason.trim().isEmpty()) body.put("reason", reason.trim());
        return adminApiService.rejectPromotion(promoId, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> updatePromotionActive(String promoId, boolean active) {
        return adminApiService.updatePromotionActive(promoId, Collections.singletonMap("active", active))
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable deleteAdminPromotion(String promoId) {
        return adminApiService.deleteAdminPromotion(promoId);
    }

    public Single<PageResponse<Map<String, Object>>> getAdminMenuContributions(String status, int page, int size) {
        return adminApiService.getAdminMenuContributions(status, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> reviewAdminMenuContribution(String contributionId, String status, String rejectionReason) {
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("status", status);
        if (rejectionReason != null && !rejectionReason.trim().isEmpty()) {
            body.put("rejectionReason", rejectionReason.trim());
        }
        return adminApiService.reviewAdminMenuContribution(contributionId, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<List<Map<String, Object>>> getAdminUniversities(String search, String status) {
        return adminApiService.getAdminUniversities(search, status)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Map<String, Object>> createAdminUniversity(Map<String, Object> body) {
        return adminApiService.createAdminUniversity(body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> updateAdminUniversity(String id, Map<String, Object> body) {
        return adminApiService.updateAdminUniversity(id, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> updateAdminUniversityStatus(String id, boolean active) {
        return adminApiService.updateAdminUniversityStatus(id, Collections.singletonMap("active", active))
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable deleteAdminUniversity(String id) {
        return adminApiService.deleteAdminUniversity(id);
    }

    public Single<List<Map<String, Object>>> reorderAdminUniversities(List<String> orderedIds) {
        return adminApiService.reorderAdminUniversities(Collections.singletonMap("orderedIds", orderedIds))
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<List<Map<String, Object>>> getAdminTags(String search, String groupType, String status) {
        return adminApiService.getAdminTags(search, groupType, status)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Map<String, Object>> createAdminTag(Map<String, Object> body) {
        return adminApiService.createAdminTag(body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> updateAdminTag(String tagId, Map<String, Object> body) {
        return adminApiService.updateAdminTag(tagId, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> updateAdminTagStatus(String tagId, boolean active) {
        return adminApiService.updateAdminTagStatus(tagId, Collections.singletonMap("active", active))
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable deleteAdminTag(String tagId) {
        return adminApiService.deleteAdminTag(tagId);
    }

    public Single<List<Map<String, Object>>> reorderAdminTags(List<String> orderedIds) {
        return adminApiService.reorderAdminTags(Collections.singletonMap("orderedIds", orderedIds))
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<PageResponse<Map<String, Object>>> getAdminPlaces(String search, String status, int page, int size) {
        return adminApiService.getAdminPlaces(search, status, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> updateAdminPlace(String placeId, Map<String, Object> body) {
        return adminApiService.updateAdminPlace(placeId, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> updateAdminPlaceStatus(String placeId, boolean active) {
        return adminApiService.updateAdminPlaceStatus(placeId, Collections.singletonMap("active", active))
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> getAdminPlaceMenuHighlights(String placeId) {
        return adminApiService.getAdminPlaceMenuHighlights(placeId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> toggleAdminMenuItem(String itemId, boolean available) {
        return adminApiService.toggleAdminMenuItem(itemId, Collections.singletonMap("available", available))
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable deleteAdminMenuItem(String itemId) {
        return adminApiService.deleteAdminMenuItem(itemId);
    }

    public Completable deleteAdminHighlight(String highlightId) {
        return adminApiService.deleteAdminHighlight(highlightId);
    }

    public Single<PageResponse<Map<String, Object>>> getAdminReviews(String search, String status, int rating, int page, int size) {
        return adminApiService.getAdminReviews(search, status, rating, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> updateAdminReviewStatus(String reviewId, boolean active, String reason) {
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("active", active);
        if (reason != null && !reason.trim().isEmpty()) body.put("reason", reason.trim());
        return adminApiService.updateAdminReviewStatus(reviewId, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable deleteAdminReview(String reviewId) {
        return adminApiService.deleteAdminReview(reviewId);
    }

    public Single<PageResponse<Map<String, Object>>> getAdminNotifications(int page, int size) {
        return adminApiService.getAdminNotifications(page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> broadcastNotification(Map<String, Object> body) {
        return adminApiService.broadcastNotification(body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Completable deleteAdminNotification(String notificationId) {
        return adminApiService.deleteAdminNotification(notificationId);
    }

    public Single<PageResponse<Map<String, Object>>> getAdminProfiles(String role, String search, int page, int size) {
        return adminApiService.getAdminProfiles(role, search, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> verifyOwner(String userId, boolean verified) {
        return adminApiService.verifyOwner(userId, Collections.singletonMap("verified", verified))
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> adjustStudentPoints(String userId, int delta, String reason) {
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("delta", delta);
        if (reason != null && !reason.trim().isEmpty()) body.put("reason", reason.trim());
        return adminApiService.adjustStudentPoints(userId, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<PageResponse<Map<String, Object>>> getAdminPointTransactions(String search, int page, int size) {
        return adminApiService.getAdminPointTransactions(search, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<List<Map<String, Object>>> getAdminLeaderboards(String boardType) {
        return adminApiService.getAdminLeaderboards(boardType)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Map<String, Object>> refreshAdminLeaderboardSnapshot() {
        return adminApiService.refreshAdminLeaderboardSnapshot()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<PageResponse<Map<String, Object>>> getAdminSessions(boolean activeOnly, String search, int page, int size) {
        return adminApiService.getAdminSessions(activeOnly, search, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Completable revokeAdminSession(String tokenId) {
        return adminApiService.revokeAdminSession(tokenId);
    }

    public Single<Map<String, Object>> revokeAllUserSessions(String userId) {
        return adminApiService.revokeAllUserSessions(userId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<PageResponse<Map<String, Object>>> getAdminDevices(boolean activeOnly, int page, int size) {
        return adminApiService.getAdminDevices(activeOnly, page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : new PageResponse<>());
    }

    public Single<Map<String, Object>> updateAdminDeviceStatus(String deviceId, boolean active) {
        return adminApiService.updateAdminDeviceStatus(deviceId, Collections.singletonMap("active", active))
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }
}
