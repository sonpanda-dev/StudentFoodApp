package com.example.studentfood.data.local.dao;

import androidx.room.*;

import com.example.studentfood.data.local.entity.PlaceEntity;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Dao
public interface PlaceDao {

    // =====================================================
    // INSERT
    // =====================================================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    Completable insert(PlaceEntity place);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    Completable insertAll(List<PlaceEntity> places);

    // =====================================================
    // READ
    // =====================================================

    @Query("SELECT * FROM places")
    Single<List<PlaceEntity>> getAll();

    @Query("SELECT * FROM places WHERE placeId = :placeId LIMIT 1")
    Single<PlaceEntity> getById(String placeId);

    @Query("SELECT * FROM places WHERE isActive = 1")
    Single<List<PlaceEntity>> getActive();

    @Query("SELECT * FROM places WHERE ownerId = :ownerId")
    Single<List<PlaceEntity>> getByOwner(String ownerId);

    @Query("SELECT * FROM places WHERE locationId = :locationId")
    Single<List<PlaceEntity>> getByLocation(String locationId);

    @Query("SELECT * FROM places WHERE placeType = :placeType")
    Single<List<PlaceEntity>> getByType(String placeType);

    @Query("SELECT * FROM places WHERE cuisine = :cuisine")
    Single<List<PlaceEntity>> getByCuisine(String cuisine);

    // =====================================================
    // SEARCH
    // =====================================================

    @Query("""
            SELECT * FROM places
            WHERE placeName LIKE '%' || :keyword || '%'
            """)
    Single<List<PlaceEntity>> searchByName(String keyword);

    @Query("""
            SELECT * FROM places
            WHERE placeName LIKE '%' || :keyword || '%'
            OR cuisine LIKE '%' || :keyword || '%'
            """)
    Single<List<PlaceEntity>> search(String keyword);

    // =====================================================
    // SORT
    // =====================================================

    @Query("""
            SELECT * FROM places
            ORDER BY rating DESC
            """)
    Single<List<PlaceEntity>> getTopRated();

    @Query("""
            SELECT * FROM places
            ORDER BY totalReviews DESC
            """)
    Single<List<PlaceEntity>> getMostReviewed();

    @Query("""
            SELECT * FROM places
            WHERE isActive = 1
            ORDER BY rating DESC
            """)
    Single<List<PlaceEntity>> getTopRatedActive();

    // =====================================================
    // FILTER
    // =====================================================

    @Query("""
            SELECT * FROM places
            WHERE locationId = :locationId
            AND placeType = :placeType
            """)
    Single<List<PlaceEntity>> getByLocationAndType(
            String locationId,
            String placeType
    );
    @Query("""
            SELECT * FROM places
            WHERE locationId = :locationId
            ORDER BY rating DESC
            LIMIT :limit
            """)
                Single<List<PlaceEntity>> getTopRatedByLocation(
                        String locationId,
                        int limit
                );
    @Query("""
            SELECT * FROM places
            WHERE isActive = 1
            ORDER BY totalReviews DESC
            LIMIT :limit
            """)
                Single<List<PlaceEntity>> getTrendingPlaces(int limit);
    @Query("""
            SELECT * FROM places
            WHERE isActive = 1
            AND placeType = :placeType
            """)
    Single<List<PlaceEntity>> getActiveByType(String placeType);

    // =====================================================
    // COUNT
    // =====================================================

    @Query("SELECT COUNT(*) FROM places")
    Single<Integer> countAll();

    @Query("SELECT COUNT(*) FROM places WHERE isActive = 1")
    Single<Integer> countActive();

    // =====================================================
    // UPDATE
    // =====================================================

    @Update
    Completable update(PlaceEntity place);

    @Query("""
            UPDATE places
            SET rating = :rating,
                totalReviews = :totalReviews
            WHERE placeId = :placeId
            """)
    Completable updateRating(
            String placeId,
            float rating,
            int totalReviews
    );

    @Query("""
            UPDATE places
            SET isActive = :active
            WHERE placeId = :placeId
            """)
    Completable updateActive(
            String placeId,
            boolean active
    );

    // =====================================================
    // DELETE
    // =====================================================

    @Delete
    Completable delete(PlaceEntity place);

    @Query("DELETE FROM places WHERE placeId = :placeId")
    Completable deleteById(String placeId);

    @Query("DELETE FROM places")
    Completable deleteAll();
}