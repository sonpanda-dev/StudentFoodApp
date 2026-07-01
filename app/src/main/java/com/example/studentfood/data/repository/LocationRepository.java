package com.example.studentfood.data.repository;

import android.content.Context;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.LocationEntity;
import com.example.studentfood.data.local.mapper.LocationMapper;
import com.example.studentfood.domain.model.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LocationRepository {

    private final AppDatabase database;
    private final ExecutorService executorService;
    private static volatile LocationRepository instance;

    public LocationRepository(Context context) {
        this.database = AppDatabase.getInstance(context);
        this.executorService = Executors.newSingleThreadExecutor();
    }

    public static LocationRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (LocationRepository.class) {
                if (instance == null) {
                    instance = new LocationRepository(context);
                }
            }
        }
        return instance;
    }

    public void updateUserLocation(com.google.android.gms.maps.model.LatLng latLng) {
        // Implementation for updating user location
        // For now, maybe just a placeholder or save to some internal state/DB
    }

    // ================= INSERT =================

    public void insert(Location location) {
        executorService.execute(() -> {
            LocationEntity entity = LocationMapper.toEntity(location);
            database.locationDao().insert(entity);
        });
    }

    public void insertAll(List<Location> locations) {
        executorService.execute(() -> {
            List<LocationEntity> entities = new ArrayList<>();

            for (Location location : locations) {
                entities.add(LocationMapper.toEntity(location));
            }

            database.locationDao().insertAll(entities);
        });
    }

    // ================= READ =================

    public List<Location> getAll() {
        List<LocationEntity> entities = database.locationDao().getAll();

        List<Location> result = new ArrayList<>();
        for (LocationEntity entity : entities) {
            result.add(LocationMapper.toDomain(entity));
        }

        return result;
    }

    public Location getById(String locationId) {
        LocationEntity entity = database.locationDao().getById(locationId);
        return LocationMapper.toDomain(entity);
    }

    public List<Location> getByCity(String city) {
        List<LocationEntity> entities = database.locationDao().getByCity(city);

        List<Location> result = new ArrayList<>();
        for (LocationEntity entity : entities) {
            result.add(LocationMapper.toDomain(entity));
        }

        return result;
    }

    public List<Location> getAllOrderByUpdatedTime() {
        List<LocationEntity> entities = database.locationDao().getAllOrderByUpdatedTime();

        List<Location> result = new ArrayList<>();
        for (LocationEntity entity : entities) {
            result.add(LocationMapper.toDomain(entity));
        }

        return result;
    }

    public int count() {
        return database.locationDao().count();
    }

    // ================= UPDATE =================

    public void update(Location location) {
        executorService.execute(() -> {
            LocationEntity entity = LocationMapper.toEntity(location);
            database.locationDao().update(entity);
        });
    }

    public void updateTime(String locationId, long time) {
        executorService.execute(() -> {
            database.locationDao().updateTime(locationId, time);
        });
    }

    // ================= DELETE =================

    public void delete(Location location) {
        executorService.execute(() -> {
            LocationEntity entity = LocationMapper.toEntity(location);
            database.locationDao().delete(entity);
        });
    }

    public void deleteById(String locationId) {
        executorService.execute(() -> {
            database.locationDao().deleteById(locationId);
        });
    }

    public void deleteAll() {
        executorService.execute(() -> {
            database.locationDao().deleteAll();
        });
    }
}