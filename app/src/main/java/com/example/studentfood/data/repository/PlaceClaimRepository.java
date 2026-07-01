package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.PlaceClaimDao;
import com.example.studentfood.data.local.entity.PlaceClaimEntity;
import com.example.studentfood.data.local.mapper.PlaceClaimMapper;
import com.example.studentfood.domain.model.PlaceClaim;

import java.util.ArrayList;
import java.util.List;

public class PlaceClaimRepository {

    private static volatile PlaceClaimRepository INSTANCE;
    private final PlaceClaimDao dao;

    public PlaceClaimRepository(PlaceClaimDao dao) {
        this.dao = dao;
    }

    public static PlaceClaimRepository getInstance(android.content.Context context) {
        if (INSTANCE == null) {
            synchronized (PlaceClaimRepository.class) {
                if (INSTANCE == null) {
                    com.example.studentfood.data.local.db.AppDatabase db = 
                        com.example.studentfood.data.local.db.AppDatabase.getInstance(context);
                    INSTANCE = new PlaceClaimRepository(db.placeClaimDao());
                }
            }
        }
        return INSTANCE;
    }

    // ==========================
    // INSERT
    // ==========================

    public long insert(PlaceClaim claim) {
        return dao.insert(
                PlaceClaimMapper.toEntity(claim)
        );
    }

    public List<Long> insertAll(List<PlaceClaim> claims) {

        List<PlaceClaimEntity> entities = new ArrayList<>();

        for (PlaceClaim c : claims) {
            entities.add(
                    PlaceClaimMapper.toEntity(c)
            );
        }

        return dao.insertAll(entities);
    }

    // ==========================
    // UPDATE
    // ==========================

    public void update(PlaceClaim claim) {
        dao.update(
                PlaceClaimMapper.toEntity(claim)
        );
    }

    // ==========================
    // DELETE
    // ==========================

    public void delete(PlaceClaim claim) {
        dao.delete(
                PlaceClaimMapper.toEntity(claim)
        );
    }

    public void deleteById(int claimId) {
        dao.deleteById(claimId);
    }

    public void deleteOldClaimsByOwner(String ownerId) {
        dao.deleteByOwnerId(ownerId);
    }

    // ==========================
    // GET BY ID
    // ==========================

    public PlaceClaim getById(int claimId) {
        return PlaceClaimMapper.toDomain(
                dao.getById(claimId)
        );
    }

    // ==========================
    // OWNER FLOW
    // ==========================

    public List<PlaceClaim> getByOwnerId(String ownerId) {

        List<PlaceClaimEntity> entities =
                dao.getByOwnerId(ownerId);

        List<PlaceClaim> result = new ArrayList<>();

        for (PlaceClaim e : mapEntities(entities)) {
            result.add(e);
        }

        return result;
    }

    public PlaceClaim getLastClaimByOwner(String ownerId) {
        return PlaceClaimMapper.toDomain(
                dao.getLastClaimByOwner(ownerId)
        );
    }

    // ==========================
    // PLACE FLOW
    // ==========================

    public List<PlaceClaim> getByPlaceId(String placeId) {

        List<PlaceClaimEntity> entities =
                dao.getByPlaceId(placeId);

        List<PlaceClaim> result = new ArrayList<>();

        for (PlaceClaim e : mapEntities(entities)) {
            result.add(e);
        }

        return result;
    }

    public PlaceClaim getLatestClaimOfPlace(String placeId) {
        return PlaceClaimMapper.toDomain(
                dao.getLatestClaimOfPlace(placeId)
        );
    }

    // ==========================
    // STATUS FLOW
    // ==========================

    public List<PlaceClaim> getByStatus(String status) {

        List<PlaceClaimEntity> entities =
                dao.getByStatus(status);

        return mapEntities(entities);
    }

    public List<PlaceClaim> getPendingClaims() {
        return mapEntities(
                dao.getPendingClaims()
        );
    }

    public List<PlaceClaim> getApprovedClaims() {
        return mapEntities(
                dao.getApprovedClaims()
        );
    }

    public List<PlaceClaim> getRejectedClaims() {
        return mapEntities(
                dao.getRejectedClaims()
        );
    }

    // ==========================
    // ADMIN FLOW
    // ==========================

    public List<PlaceClaim> getByReviewer(String adminId) {

        return mapEntities(
                dao.getByReviewer(adminId)
        );
    }

    // ==========================
    // CHECK DUPLICATE
    // ==========================

    public boolean exists(String ownerId, String placeId) {
        return dao.exists(ownerId, placeId);
    }

    public int countByOwnerAndPlace(String ownerId, String placeId) {
        return dao.countByOwnerAndPlace(ownerId, placeId);
    }

    // ==========================
    // ACTIONS
    // ==========================

    public void approveClaim(int claimId, String adminId) {
        dao.approveClaim(
                claimId,
                adminId,
                System.currentTimeMillis()
        );
    }

    public void rejectClaim(int claimId, String adminId, String reason) {
        dao.rejectClaim(
                claimId,
                adminId,
                reason,
                System.currentTimeMillis()
        );
    }

    // ==========================
    // COUNT
    // ==========================

    public int countAll() {
        return dao.countAll();
    }

    public int countByStatus(String status) {
        return dao.countByStatus(status);
    }

    // ==========================
    // HELPERS
    // ==========================

    private List<PlaceClaim> mapEntities(List<PlaceClaimEntity> entities) {

        List<PlaceClaim> result = new ArrayList<>();

        if (entities == null) return result;

        for (PlaceClaimEntity e : entities) {
            result.add(
                    PlaceClaimMapper.toDomain(e)
            );
        }

        return result;
    }
}