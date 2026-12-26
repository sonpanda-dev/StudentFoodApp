package com.example.studentfood.domain.repository.place;

import com.example.studentfood.domain.model.place.PlaceContribution;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

/**
 * Repository interface cho PlaceContribution - quản lý ảnh đóng góp cho địa điểm.
 */
public interface PlaceContributionRepository {

    /**
     * Lưu contribution mới
     */
    Completable insert(PlaceContribution contribution);

    /**
     * Lấy contribution theo ID
     */
    Single<PlaceContribution> getById(String contributionId);

    /**
     * Lấy tất cả contributions của một place
     */
    Single<List<PlaceContribution>> getByPlaceId(String placeId);

    /**
     * Lấy contributions đã được duyệt của một place
     */
    Single<List<PlaceContribution>> getApprovedByPlaceId(String placeId);

    /**
     * Lấy contributions pending (chờ duyệt) - cho admin
     */
    Single<List<PlaceContribution>> getPendingContributions();

    /**
     * Đếm số contributions pending - cho admin statistics
     */
    Single<Integer> countPending();

    /**
     * Lấy contributions của một user
     */
    Single<List<PlaceContribution>> getByUserId(String userId);

    /**
     * Cập nhật trạng thái contribution (approve/reject)
     */
    Completable updateStatus(String contributionId,
                             PlaceContribution.Status status,
                             String reviewedBy,
                             String rejectionReason);

    /**
     * Cập nhật vote score cho contribution
     */
    Completable updateVoteScore(String contributionId, int voteScore, int voteCount);

    /**
     * Xóa contribution
     */
    Completable delete(String contributionId);
}
