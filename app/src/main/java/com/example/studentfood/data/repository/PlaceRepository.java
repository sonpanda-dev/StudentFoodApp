package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.PlaceDao;
import com.example.studentfood.data.local.entity.PlaceEntity;
import com.example.studentfood.data.local.mapper.PlaceMapper;
import com.example.studentfood.domain.model.Place;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public class PlaceRepository implements com.example.studentfood.domain.repository.PlaceRepository {

    private static volatile PlaceRepository INSTANCE;
    private final PlaceDao dao;

    public PlaceRepository(PlaceDao dao) {
        this.dao = dao;
    }

    public static PlaceRepository getInstance(android.content.Context context) {
        if (INSTANCE == null) {
            synchronized (PlaceRepository.class) {
                if (INSTANCE == null) {
                    com.example.studentfood.data.local.db.AppDatabase db = 
                        com.example.studentfood.data.local.db.AppDatabase.getInstance(context);
                    INSTANCE = new PlaceRepository(db.placeDao());
                }
            }
        }
        return INSTANCE;
    }

    // =====================================================
    // INSERT
    // =====================================================

    @Override
    public Completable savePlace(Place place) {
        if (place == null) return Completable.error(new IllegalArgumentException("Place is null"));
        return dao.insert(PlaceMapper.toEntity(place));
    }

    @Override
    public Completable deletePlace(String id) {
        return dao.deleteById(id);
    }

    public Completable insertAll(List<Place> places) {
        if (places == null) return Completable.complete();

        List<PlaceEntity> entities = new ArrayList<>();
        for (Place p : places) {
            entities.add(PlaceMapper.toEntity(p));
        }

        return dao.insertAll(entities);
    }

    // =====================================================
    // READ
    // =====================================================

    public List<Place> getAllPlaces(double lat, double lng) {
        List<PlaceEntity> entities = dao.getAll().blockingGet();
        List<Place> result = new ArrayList<>();
        for (PlaceEntity e : entities) {
            Place p = PlaceMapper.toDomain(e);
            if (lat != 0 && lng != 0) {
                p.calculateDistance(lat, lng);
            }
            result.add(p);
        }
        return result;
    }

    @Override
    public Single<List<Place>> getAll() {
        return dao.getAll().map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    @Override
    public Single<Place> getById(String placeId) {
        return dao.getById(placeId).map(PlaceMapper::toDomain);
    }

    @Override
    public Single<List<Place>> getActive() {
        return dao.getActive().map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    public Single<List<Place>> getByOwner(String ownerId) {
        return dao.getByOwner(ownerId).map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    public Single<List<Place>> getByLocation(String locationId) {
        return dao.getByLocation(locationId).map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    public Single<List<Place>> getByType(String placeType) {
        return dao.getByType(placeType).map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    public Single<List<Place>> getByCuisine(String cuisine) {
        return dao.getByCuisine(cuisine).map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    // =====================================================
    // SEARCH
    // =====================================================

    public Single<List<Place>> search(String keyword) {
        return dao.search(keyword).map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    public Single<List<Place>> searchByName(String keyword) {
        return dao.searchByName(keyword).map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    // =====================================================
    // SORT
    // =====================================================

    public Single<List<Place>> getTopRated() {
        return dao.getTopRated().map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    public Single<List<Place>> getMostReviewed() {
        return dao.getMostReviewed().map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    public Single<List<Place>> getTopRatedActive() {
        return dao.getTopRatedActive().map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    public Single<List<Place>> getTopRatedByLocation(String locationId, int limit) {
        return dao.getTopRatedByLocation(locationId, limit).map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    public Single<List<Place>> getTrendingPlaces(int limit) {
        return dao.getTrendingPlaces(limit).map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    // =====================================================
    // FILTER
    // =====================================================

    public Single<List<Place>> getByLocationAndType(String locationId, String placeType) {
        return dao.getByLocationAndType(locationId, placeType).map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    @Override
    public Single<List<Place>> getActiveByType(String placeType) {
        return dao.getActiveByType(placeType).map(entities -> {
            List<Place> result = new ArrayList<>();
            for (PlaceEntity e : entities) {
                result.add(PlaceMapper.toDomain(e));
            }
            return result;
        });
    }

    // =====================================================
    // COUNT
    // =====================================================

    public Single<Integer> countAll() {
        return dao.countAll();
    }

    public Single<Integer> countActive() {
        return dao.countActive();
    }

    // =====================================================
    // UPDATE
    // =====================================================

    public Completable update(Place place) {
        if (place == null) return Completable.error(new IllegalArgumentException("Place is null"));
        return dao.update(PlaceMapper.toEntity(place));
    }

    public Completable updateRating(String placeId, float rating, int totalReviews) {
        return dao.updateRating(placeId, rating, totalReviews);
    }

    public Completable updateActive(String placeId, boolean active) {
        return dao.updateActive(placeId, active);
    }

    // =====================================================
    // DELETE
    // =====================================================

    public Completable delete(Place place) {
        if (place == null) return Completable.error(new IllegalArgumentException("Place is null"));
        return dao.delete(PlaceMapper.toEntity(place));
    }

    public Completable deleteById(String placeId) {
        return dao.deleteById(placeId);
    }

    public Completable deleteAll() {
        return dao.deleteAll();
    }
}
