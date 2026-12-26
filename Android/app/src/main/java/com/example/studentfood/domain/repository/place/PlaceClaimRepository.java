package com.example.studentfood.domain.repository.place;

import com.example.studentfood.domain.model.place.PlaceClaim;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public interface PlaceClaimRepository {

    // ==========================
    // INSERT / UPDATE / DELETE
    // ==========================

    Single<Long> insert(PlaceClaim claim);

    Single<List<Long>> insertAll(List<PlaceClaim> claims);

    Completable update(PlaceClaim claim);

    Completable delete(PlaceClaim claim);

    Completable deleteById(int claimId);

    Completable deleteOldClaimsByOwner(String ownerId);

    // ==========================
    // GET BY ID
    // ==========================

    Single<PlaceClaim> getById(int claimId);

    // ==========================
    // OWNER FLOW
    // ==========================

    Single<List<PlaceClaim>> getByOwnerId(String ownerId);

    Single<PlaceClaim> getLastClaimByOwner(String ownerId);

    Observable<PlaceClaim> observeLatestClaimByOwner(String ownerId);

    // ==========================
    // PLACE FLOW
    // ==========================

    Single<List<PlaceClaim>> getByPlaceId(String placeId);

    Single<PlaceClaim> getLatestClaimOfPlace(String placeId);

    // ==========================
    // STATUS FLOW
    // ==========================

    Single<List<PlaceClaim>> getByStatus(String status);

    Single<List<PlaceClaim>> getPendingClaims();

    Single<List<PlaceClaim>> getApprovedClaims();

    Single<List<PlaceClaim>> getRejectedClaims();

    // ==========================
    // ADMIN FLOW
    // ==========================

    Single<List<PlaceClaim>> getByReviewer(String adminId);

    // ==========================
    // CHECK DUPLICATE
    // ==========================

    Single<Boolean> exists(String ownerId, String placeId);

    Single<Integer> countByOwnerAndPlace(String ownerId, String placeId);

    // ==========================
    // ACTIONS & SYNC (LOCAL + REMOTE)
    // ==========================

    Completable approveClaim(int claimId, String adminId);

    Completable rejectClaim(int claimId, String adminId, String reason);

    Completable syncApproveClaim(PlaceClaim claim, String adminId);

    Completable syncRejectClaim(PlaceClaim claim, String adminId, String reason);

    Completable submitClaim(PlaceClaim claim);

    // ==========================
    // COUNT
    // ==========================

    Single<Integer> countAll();

    Single<Integer> countByStatus(String status);
}