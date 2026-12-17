package com.example.studentfood.domain.repository.common;

import com.example.studentfood.domain.model.common.Location;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public interface LocationRepository {

    // Trả về Observable/Single của Domain Location thay vì LiveData/Callback
    Observable<Location> observeLocationUpdates();

    Single<Location> getCurrentLocation();

    Single<Location> getCachedLocation();

    boolean isLocationUpdatesRunning();

    void startLocationUpdates();

    void stopLocationUpdates();

    void stopAllLocationRequests();

    boolean isGpsEnabled();

    // Các thao tác Local Database (Room)
    Completable insert(Location location);

    Completable insertAll(List<Location> locations);

    Single<List<Location>> getAll();

    Single<Location> getById(String locationId);

    Single<List<Location>> getByCity(String city);

    Single<List<Location>> getAllOrderByUpdatedTime();

    Single<Integer> count();

    Completable update(Location location);

    Completable updateTime(String locationId, long time);

    Completable delete(Location location);

    Completable deleteById(String locationId);

    Completable deleteAll();
}