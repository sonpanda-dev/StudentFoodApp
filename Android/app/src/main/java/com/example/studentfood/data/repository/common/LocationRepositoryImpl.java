package com.example.studentfood.data.repository.common;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.studentfood.core.common.AppSchedulers;
import com.example.studentfood.data.local.LocationDataSource;
import com.example.studentfood.data.remote.api.LocationBackendApiService;
import com.example.studentfood.domain.model.common.Location;
import com.example.studentfood.domain.repository.common.LocationRepository;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class LocationRepositoryImpl implements LocationRepository {

    private static final String TAG = "LocationRepoImpl";
    private static final String PREFS_NAME = "student_food_locations_prefs";
    private static final String KEY_SAVED_LOCATIONS = "saved_locations_json";
    private static final String KEY_LAST_KNOWN_LOCATION = "last_known_location_json";
    private static final int MAX_SAVED_LOCATIONS = 50;

    private final LocationDataSource locationDataSource;
    private final LocationBackendApiService locationBackendApiService;
    private final SharedPreferences sharedPreferences;
    private final Gson gson;
    private final Object lock = new Object();
    private final Map<String, Location> savedLocations = new LinkedHashMap<>();
    private Location lastKnownLocation;

    @Inject
    public LocationRepositoryImpl(
            LocationDataSource locationDataSource,
            LocationBackendApiService locationBackendApiService,
            @ApplicationContext Context context,
            Gson gson
    ) {
        this.locationDataSource = locationDataSource;
        this.locationBackendApiService = locationBackendApiService;
        this.sharedPreferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.gson = gson;
        loadFromPrefs();
    }

    @Override
    public Observable<Location> observeLocationUpdates() {
        return locationDataSource.observeLocationUpdates()
                .map(this::toDomainLocation)
                .doOnNext(this::saveLastKnownLocation)
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<Location> getCurrentLocation() {
        return locationDataSource.getCurrentLocation()
                .map(this::toDomainLocation)
                .doOnSuccess(this::saveLastKnownLocation)
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<Location> getCachedLocation() {
        return locationDataSource.getCachedLocation()
                .map(this::toDomainLocation)
                .doOnSuccess(this::saveLastKnownLocation)
                .onErrorResumeNext(err -> {
                    Location persisted = getPersistedLastKnownLocation();
                    if (persisted != null) {
                        return Single.just(persisted);
                    }
                    return Single.error(err);
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public boolean isLocationUpdatesRunning() {
        return locationDataSource.isLocationUpdatesRunning();
    }

    @Override
    public void startLocationUpdates() {
        locationDataSource.startLocationUpdates();
    }

    @Override
    public void stopLocationUpdates() {
        locationDataSource.stopLocationUpdates();
    }

    @Override
    public void stopAllLocationRequests() {
        locationDataSource.stopAllLocationRequests();
    }

    @Override
    public boolean isGpsEnabled() {
        return locationDataSource.isGpsEnabled();
    }

    @Override
    public Completable insert(Location location) {
        if (location == null) {
            return Completable.complete();
        }
        return Completable.fromAction(() -> {
            synchronized (lock) {
                upsertLocked(location);
                lastKnownLocation = location;
                persistToPrefsLocked();
            }
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable insertAll(List<Location> locations) {
        if (locations == null || locations.isEmpty()) {
            return Completable.complete();
        }
        return Completable.fromAction(() -> {
            synchronized (lock) {
                for (Location location : locations) {
                    if (location != null) {
                        upsertLocked(location);
                        lastKnownLocation = location;
                    }
                }
                persistToPrefsLocked();
            }
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<Location>> getAll() {
        return Single.<List<Location>>fromCallable(() -> {
            synchronized (lock) {
                return new ArrayList<>(savedLocations.values());
            }
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<Location> getById(String locationId) {
        if (locationId == null || locationId.trim().isEmpty()) {
            return Single.error(new IllegalArgumentException("locationId is empty"));
        }
        return Single.fromCallable(() -> {
            synchronized (lock) {
                Location found = savedLocations.get(locationId);
                if (found == null) {
                    throw new NoSuchElementException("Location not found: " + locationId);
                }
                return found;
            }
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<Location>> getByCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            return Single.just(Collections.emptyList());
        }
        String query = city.trim().toLowerCase(Locale.ROOT);
        return Single.fromCallable(() -> {
            List<Location> matched = new ArrayList<>();
            synchronized (lock) {
                for (Location loc : savedLocations.values()) {
                    if (loc != null && loc.city != null
                            && loc.city.toLowerCase(Locale.ROOT).contains(query)) {
                        matched.add(loc);
                    }
                }
            }
            return matched;
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<Location>> getAllOrderByUpdatedTime() {
        return Single.fromCallable(() -> {
            List<Location> list;
            synchronized (lock) {
                list = new ArrayList<>(savedLocations.values());
            }
            list.sort(Comparator.comparingLong((Location l) -> l.updatedAt).reversed());
            return list;
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<Integer> count() {
        return Single.fromCallable(() -> {
            synchronized (lock) {
                return savedLocations.size();
            }
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable update(Location location) {
        return insert(location);
    }

    @Override
    public Completable updateTime(String locationId, long time) {
        if (locationId == null || locationId.trim().isEmpty()) {
            return Completable.complete();
        }
        return Completable.fromAction(() -> {
            synchronized (lock) {
                Location existing = savedLocations.get(locationId);
                if (existing != null) {
                    existing.updatedAt = time;
                    persistToPrefsLocked();
                }
            }
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable delete(Location location) {
        if (location == null || location.locationId == null) {
            return Completable.complete();
        }
        return deleteById(location.locationId);
    }

    @Override
    public Completable deleteById(String locationId) {
        if (locationId == null || locationId.trim().isEmpty()) {
            return Completable.complete();
        }
        return Completable.fromAction(() -> {
            synchronized (lock) {
                if (savedLocations.remove(locationId) != null) {
                    persistToPrefsLocked();
                }
            }
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable deleteAll() {
        return Completable.fromAction(() -> {
            synchronized (lock) {
                savedLocations.clear();
                lastKnownLocation = null;
                sharedPreferences.edit()
                        .remove(KEY_SAVED_LOCATIONS)
                        .remove(KEY_LAST_KNOWN_LOCATION)
                        .apply();
            }
        }).subscribeOn(AppSchedulers.io());
    }

    private Location toDomainLocation(android.location.Location androidLocation) {
        Location domain = new Location();
        domain.latitude = androidLocation.getLatitude();
        domain.longitude = androidLocation.getLongitude();
        domain.updatedAt = androidLocation.getTime() > 0
                ? androidLocation.getTime()
                : System.currentTimeMillis();
        return domain;
    }

    private void saveLastKnownLocation(Location location) {
        if (location == null) return;
        synchronized (lock) {
            lastKnownLocation = location;
            try {
                sharedPreferences.edit()
                        .putString(KEY_LAST_KNOWN_LOCATION, gson.toJson(location))
                        .apply();
            } catch (Exception e) {
                Log.w(TAG, "Failed to persist last known location", e);
            }
        }
    }

    private Location getPersistedLastKnownLocation() {
        synchronized (lock) {
            if (lastKnownLocation != null) {
                return lastKnownLocation;
            }
            if (!savedLocations.isEmpty()) {
                List<Location> sorted = new ArrayList<>(savedLocations.values());
                sorted.sort(Comparator.comparingLong((Location l) -> l.updatedAt).reversed());
                return sorted.get(0);
            }
            return null;
        }
    }

    private void upsertLocked(Location location) {
        if (location.locationId == null || location.locationId.trim().isEmpty()) {
            location.locationId = UUID.randomUUID().toString();
        }
        if (location.updatedAt <= 0) {
            location.updatedAt = System.currentTimeMillis();
        }
        savedLocations.put(location.locationId, location);
        while (savedLocations.size() > MAX_SAVED_LOCATIONS) {
            String oldestKey = null;
            long oldestTime = Long.MAX_VALUE;
            for (Map.Entry<String, Location> entry : savedLocations.entrySet()) {
                long t = entry.getValue() != null ? entry.getValue().updatedAt : 0L;
                if (t < oldestTime) {
                    oldestTime = t;
                    oldestKey = entry.getKey();
                }
            }
            if (oldestKey != null) {
                savedLocations.remove(oldestKey);
            } else {
                break;
            }
        }
    }

    private void loadFromPrefs() {
        synchronized (lock) {
            try {
                String json = sharedPreferences.getString(KEY_SAVED_LOCATIONS, null);
                if (json != null && !json.trim().isEmpty()) {
                    Type listType = new TypeToken<List<Location>>() {}.getType();
                    List<Location> loaded = gson.fromJson(json, listType);
                    if (loaded != null) {
                        for (Location loc : loaded) {
                            if (loc != null) {
                                if (loc.locationId == null || loc.locationId.trim().isEmpty()) {
                                    loc.locationId = UUID.randomUUID().toString();
                                }
                                savedLocations.put(loc.locationId, loc);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                Log.w(TAG, "Failed to load saved locations from SharedPreferences", e);
            }

            try {
                String lastJson = sharedPreferences.getString(KEY_LAST_KNOWN_LOCATION, null);
                if (lastJson != null && !lastJson.trim().isEmpty()) {
                    lastKnownLocation = gson.fromJson(lastJson, Location.class);
                }
            } catch (Exception e) {
                Log.w(TAG, "Failed to load last known location from SharedPreferences", e);
            }
        }
    }

    private void persistToPrefsLocked() {
        try {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(KEY_SAVED_LOCATIONS, gson.toJson(new ArrayList<>(savedLocations.values())));
            if (lastKnownLocation != null) {
                editor.putString(KEY_LAST_KNOWN_LOCATION, gson.toJson(lastKnownLocation));
            }
            editor.apply();
        } catch (Exception e) {
            Log.w(TAG, "Failed to persist locations to SharedPreferences", e);
        }
    }
}
