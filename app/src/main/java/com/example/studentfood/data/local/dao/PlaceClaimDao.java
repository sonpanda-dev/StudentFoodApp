package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.PlaceClaimEntity;

import java.util.List;

@Dao
public interface PlaceClaimDao {

    // ==========================
    // INSERT
    // ==========================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(PlaceClaimEntity claim);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertAll(List<PlaceClaimEntity> claims);

    // ==========================
    // UPDATE
    // ==========================

    @Update
    void update(PlaceClaimEntity claim);

    // ==========================
    // DELETE
    // ==========================

    @Delete
    void delete(PlaceClaimEntity claim);

    @Query("""
            DELETE FROM place_claim
            WHERE claim_id = :claimId
            """)
    void deleteById(int claimId);

    @Query("""
            DELETE FROM place_claim
            WHERE owner_id = :ownerId
            """)
    void deleteByOwnerId(String ownerId);

    // ==========================
    // GET BY ID
    // ==========================

    @Query("""
            SELECT *
            FROM place_claim
            WHERE claim_id = :claimId
            LIMIT 1
            """)
    PlaceClaimEntity getById(int claimId);

    // ==========================
    // OWNER
    // ==========================

    @Query("""
            SELECT *
            FROM place_claim
            WHERE owner_id = :ownerId
            ORDER BY created_at DESC
            """)
    List<PlaceClaimEntity> getByOwnerId(String ownerId);

    // ==========================
    // PLACE
    // ==========================

    @Query("""
            SELECT *
            FROM place_claim
            WHERE place_id = :placeId
            ORDER BY created_at DESC
            """)
    List<PlaceClaimEntity> getByPlaceId(String placeId);

    // ==========================
    // STATUS
    // ==========================

    @Query("""
            SELECT *
            FROM place_claim
            WHERE status = :status
            ORDER BY created_at ASC
            """)
    List<PlaceClaimEntity> getByStatus(String status);

    // ==========================
    // STATUS + TIME
    // Admin dashboard
    // ==========================

    @Query("""
            SELECT *
            FROM place_claim
            WHERE status = :status
            ORDER BY created_at DESC
            """)
    List<PlaceClaimEntity> getByStatusLatest(String status);

    // ==========================
    // REVIEWER
    // ==========================

    @Query("""
            SELECT *
            FROM place_claim
            WHERE reviewed_by = :adminId
            ORDER BY updated_at DESC
            """)
    List<PlaceClaimEntity> getByReviewer(String adminId);

    // ==========================
    // PENDING CLAIMS
    // ==========================

    @Query("""
            SELECT *
            FROM place_claim
            WHERE status = 'PENDING'
            ORDER BY created_at ASC
            """)
    List<PlaceClaimEntity> getPendingClaims();

    // ==========================
    // APPROVED CLAIMS
    // ==========================

    @Query("""
            SELECT *
            FROM place_claim
            WHERE status = 'APPROVED'
            ORDER BY updated_at DESC
            """)
    List<PlaceClaimEntity> getApprovedClaims();

    // ==========================
    // REJECTED CLAIMS
    // ==========================

    @Query("""
            SELECT *
            FROM place_claim
            WHERE status = 'REJECTED'
            ORDER BY updated_at DESC
            """)
    List<PlaceClaimEntity> getRejectedClaims();

    // ==========================
    // DUPLICATE CHECK
    // owner + place
    // ==========================

    @Query("""
            SELECT COUNT(*)
            FROM place_claim
            WHERE owner_id = :ownerId
            AND place_id = :placeId
            """)
    int countByOwnerAndPlace(
            String ownerId,
            String placeId
    );

    // ==========================
    // EXISTS
    // ==========================

    @Query("""
            SELECT EXISTS(
                SELECT 1
                FROM place_claim
                WHERE owner_id = :ownerId
                AND place_id = :placeId
            )
            """)
    boolean exists(
            String ownerId,
            String placeId
    );

    // ==========================
    // LAST CLAIM
    // ==========================

    @Query("""
            SELECT *
            FROM place_claim
            WHERE owner_id = :ownerId
            ORDER BY created_at DESC
            LIMIT 1
            """)
    PlaceClaimEntity getLastClaimByOwner(
            String ownerId
    );

    // ==========================
    // CLAIM OF PLACE
    // ==========================

    @Query("""
            SELECT *
            FROM place_claim
            WHERE place_id = :placeId
            ORDER BY created_at DESC
            LIMIT 1
            """)
    PlaceClaimEntity getLatestClaimOfPlace(
            String placeId
    );

    // ==========================
    // APPROVE
    // ==========================

    @Query("""
            UPDATE place_claim
            SET status = 'APPROVED',
                reviewed_by = :adminId,
                updated_at = :updatedAt
            WHERE claim_id = :claimId
            """)
    void approveClaim(
            int claimId,
            String adminId,
            long updatedAt
    );

    // ==========================
    // REJECT
    // ==========================

    @Query("""
            UPDATE place_claim
            SET status = 'REJECTED',
                reviewed_by = :adminId,
                reject_reason = :reason,
                updated_at = :updatedAt
            WHERE claim_id = :claimId
            """)
    void rejectClaim(
            int claimId,
            String adminId,
            String reason,
            long updatedAt
    );

    // ==========================
    // COUNT
    // ==========================

    @Query("""
            SELECT COUNT(*)
            FROM place_claim
            """)
    int countAll();

    @Query("""
            SELECT COUNT(*)
            FROM place_claim
            WHERE status = :status
            """)
    int countByStatus(String status);
}