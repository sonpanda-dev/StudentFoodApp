package com.example.studentfood.data.repository.place;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.studentfood.core.location.LocationUtils;
import com.example.studentfood.data.remote.datasource.CategoryRemoteDataSource;
import com.example.studentfood.data.remote.datasource.RestaurantRemoteDataSource;
import com.example.studentfood.domain.model.place.Category;
import com.example.studentfood.domain.model.place.Place;
import com.example.studentfood.domain.repository.place.PlaceRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import io.reactivex.rxjava3.subjects.BehaviorSubject;

@Singleton
public class PlaceRepositoryImpl implements PlaceRepository {

    private static final String TAG = "PlaceRepositoryImpl";
    private static final String LEGACY_JUNK_NAME = "Địa điểm OSM";
    private static final long NETWORK_TIMEOUT_SEC = 50;

    public static final class SyncStatus {
        public enum State { IDLE, SYNCING, SUCCESS, ERROR }

        public final State state;
        public final String message;

        private SyncStatus(State state, String message) {
            this.state = state;
            this.message = message;
        }

        public static SyncStatus idle() { return new SyncStatus(State.IDLE, null); }
        public static SyncStatus syncing() { return new SyncStatus(State.SYNCING, null); }
        public static SyncStatus success() { return new SyncStatus(State.SUCCESS, null); }
        public static SyncStatus error(String message) { return new SyncStatus(State.ERROR, message); }
    }

    private final Context context;
    private final RestaurantRemoteDataSource restaurantRemoteDataSource;
    private final CategoryRemoteDataSource categoryRemoteDataSource;

    private final ConcurrentHashMap<String, Place> memoryCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> osmCachedAtMap = new ConcurrentHashMap<>();
    private final BehaviorSubject<List<Place>> cacheSubject = BehaviorSubject.createDefault(Collections.emptyList());
    private final BehaviorSubject<SyncStatus> syncStatus = BehaviorSubject.createDefault(SyncStatus.idle());

    @Inject
    public PlaceRepositoryImpl(
            @ApplicationContext Context context,
            RestaurantRemoteDataSource restaurantRemoteDataSource,
            CategoryRemoteDataSource categoryRemoteDataSource
    ) {
        this.context = context;
        this.restaurantRemoteDataSource = restaurantRemoteDataSource;
        this.categoryRemoteDataSource = categoryRemoteDataSource;
    }

    public Observable<SyncStatus> observeSyncStatus() {
        return syncStatus.hide();
    }

    // =====================================================
    // CORE SYNC & FALLBACK STRATEGY
    // =====================================================

    private static final double DISTANCE_THRESHOLD_METERS = 500.0;
    private static final long CACHE_EXPIRY_MS = 7L * 24 * 60 * 60 * 1000L; // 7 ngày
    private static final String PREF_NAME = "osm_place_cache_pref";
    private static final String KEY_LAST_OSM_LAT = "last_osm_lat";
    private static final String KEY_LAST_OSM_LNG = "last_osm_lng";
    private static final String KEY_LAST_OSM_TIME = "last_osm_time";

    private double getLastOsmLat() {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return Double.longBitsToDouble(prefs.getLong(KEY_LAST_OSM_LAT, Double.doubleToLongBits(0.0)));
    }

    private double getLastOsmLng() {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return Double.longBitsToDouble(prefs.getLong(KEY_LAST_OSM_LNG, Double.doubleToLongBits(0.0)));
    }

    private long getLastOsmTime() {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getLong(KEY_LAST_OSM_TIME, 0L);
    }

    private void saveLastOsmFetch(double lat, double lng, long time) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putLong(KEY_LAST_OSM_LAT, Double.doubleToLongBits(lat))
                .putLong(KEY_LAST_OSM_LNG, Double.doubleToLongBits(lng))
                .putLong(KEY_LAST_OSM_TIME, time)
                .apply();
    }

    private boolean isCacheValid(double lat, double lng, List<Place> localPlaces, boolean forceRefresh) {
        if (forceRefresh) return false;
        if (localPlaces == null || localPlaces.isEmpty()) return false;

        double lastLat = getLastOsmLat();
        double lastLng = getLastOsmLng();
        long lastTime = getLastOsmTime();

        if (lastLat == 0.0 && lastLng == 0.0) {
            return localPlaces.size() >= 3;
        }

        double distanceMeters = LocationUtils.calculateDistance(lat, lng, lastLat, lastLng) * 1000.0;
        long ageMs = System.currentTimeMillis() - lastTime;

        boolean distanceOk = distanceMeters < DISTANCE_THRESHOLD_METERS;
        boolean timeOk = ageMs < CACHE_EXPIRY_MS;

        Log.d(TAG, "Cache check for (" + lat + ", " + lng + "): distance=" + distanceMeters + "m (limit=" + DISTANCE_THRESHOLD_METERS + "m), age=" + (ageMs / 86400000) + " days, places=" + localPlaces.size());
        return distanceOk && timeOk;
    }

    @Override
    public Observable<List<Place>> getPlacesObservable(double lat, double lng, double radiusInMeters, boolean forceRefresh) {
        return Observable.<List<Place>>create(emitter -> {
            double latDelta = radiusInMeters / 111000.0;
            double lngDelta = radiusInMeters / (111000.0 * Math.cos(Math.toRadians(lat)));

            double minLat = lat - latDelta;
            double maxLat = lat + latDelta;
            double minLon = lng - lngDelta;
            double maxLon = lng + lngDelta;

            // 1. Đọc dữ liệu từ in-memory cache cục bộ
            List<Place> localPlaces = getCachedInBoundingBox(minLat, maxLat, minLon, maxLon);

            boolean cacheHit = isCacheValid(lat, lng, localPlaces, forceRefresh);

            if (cacheHit) {
                Log.i(TAG, "Cache Hit (<500m & valid): Phát " + localPlaces.size() + " places từ memory cache (0ms)");
                syncStatus.onNext(SyncStatus.success());
                emitter.onNext(localPlaces);
                emitter.onComplete();
                return;
            }

            // 2. SWR (Stale-While-Revalidate): phát dữ liệu memory cache (nếu có) trước
            if (!localPlaces.isEmpty()) {
                Log.i(TAG, "SWR (1): Phát ngay " + localPlaces.size() + " places từ memory cache cho UI hiển thị trước");
                emitter.onNext(localPlaces);
            }

            // 3. Gọi Backend API lấy dữ liệu quán + OSM từ Spring Boot Backend
            syncStatus.onNext(SyncStatus.syncing());
            Log.i(TAG, "SWR (2): Gọi Backend API lấy dữ liệu OSM tại tọa độ: " + lat + ", " + lng);

            final List<Place> finalLocalPlaces = localPlaces;

            Single<List<Category>> categoriesSingle = categoryRemoteDataSource.getActiveCategories()
                    .timeout(15, TimeUnit.SECONDS)
                    .onErrorReturnItem(new ArrayList<>());

            // Lấy các quán từ Spring Boot Backend
            double radiusKm = radiusInMeters / 1000.0;
            Single<List<Place>> backendSingle = restaurantRemoteDataSource.getNearbyRestaurants(lat, lng, radiusKm)
                    .timeout(15, TimeUnit.SECONDS)
                    .onErrorReturnItem(new ArrayList<>());

            Single<List<Place>> overpassSingle = restaurantRemoteDataSource.getOsmNearbyRestaurants(lat, lng, radiusInMeters)
                    .timeout(NETWORK_TIMEOUT_SEC, TimeUnit.SECONDS)
                    .map(this::cleanAndDedupe)
                    .onErrorResumeNext(e -> {
                        Log.w(TAG, "Backend OSM API call failed: " + e.getMessage());
                        return Single.just(new ArrayList<>());
                    });

            Disposable syncDisposable = Single.zip(overpassSingle, backendSingle, categoriesSingle, (overpassPlaces, backendPlaces, categories) -> {
                        for (Place place : overpassPlaces) {
                            matchCategories(place, categories);
                        }
                        for (Place place : backendPlaces) {
                            if (place.categoryIds == null || place.categoryIds.isEmpty()) {
                                matchCategories(place, categories);
                            }
                        }
                        // Gộp quán từ Backend Spring Boot và quán OSM cào về
                        List<Place> allRemote = new ArrayList<>(backendPlaces);
                        allRemote.addAll(overpassPlaces);
                        return cleanAndDedupe(allRemote);
                    })
                    .map(remotePlaces -> {
                        if (remotePlaces.isEmpty()) {
                            syncStatus.onNext(SyncStatus.success());
                            if (finalLocalPlaces.isEmpty()) {
                                return getCachedActiveApproved(50, 0);
                            }
                            return finalLocalPlaces;
                        }

                        // Cập nhật tọa độ và thời gian lần tải OSM này vào SharedPreferences
                        saveLastOsmFetch(lat, lng, System.currentTimeMillis());

                        List<Place> merged = mergePlaces(remotePlaces, finalLocalPlaces);
                        cachePlacesSync(remotePlaces);
                        syncStatus.onNext(SyncStatus.success());
                        return merged;
                    })
                    .subscribeOn(Schedulers.io())
                    .subscribe(
                            freshPlaces -> {
                                Log.i(TAG, "SWR (3): Cập nhật thành công " + freshPlaces.size() + " places tươi mới lên UI");
                                emitter.onNext(freshPlaces);
                                emitter.onComplete();
                            },
                            err -> {
                                Log.e(TAG, "Background OSM sync error: " + err.getMessage(), err);
                                syncStatus.onNext(SyncStatus.error(err.getMessage()));
                                if (finalLocalPlaces.isEmpty()) {
                                    emitter.onError(err);
                                } else {
                                    emitter.onComplete();
                                }
                            }
                    );

            emitter.setDisposable(syncDisposable);
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Place>> getPlacesWithFallback(double lat, double lng, double radiusInMeters) {
        return getPlacesWithFallback(lat, lng, radiusInMeters, false);
    }

    @Override
    public Single<List<Place>> getPlacesWithFallback(double lat, double lng, double radiusInMeters, boolean forceRefresh) {
        return getPlacesObservable(lat, lng, radiusInMeters, forceRefresh)
                .lastOrError()
                .onErrorResumeNext(e -> Single.fromCallable(() -> getCachedActiveApproved(50, 0)))
                .subscribeOn(Schedulers.io());
    }

    // =====================================================
    // INSERT & SAVE TO IN-MEMORY CACHE
    // =====================================================

    @Override
    public Completable savePlace(Place place) {
        if (place == null) return Completable.error(new IllegalArgumentException("Place is null"));
        return insertAll(Collections.singletonList(place));
    }

    @Override
    public Completable insertAll(List<Place> places) {
        if (places == null || places.isEmpty()) return Completable.complete();
        return Completable.fromAction(() -> cachePlacesSync(places))
                .subscribeOn(Schedulers.io());
    }

    // =====================================================
    // READ / QUERY
    // =====================================================

    @Override
    public Single<List<Place>> getAllPlaces(double lat, double lng) {
        return restaurantRemoteDataSource.getNearbyRestaurants(lat, lng, 10.0)
                .map(list -> {
                    List<Place> valid = filterValid(list);
                    if (!valid.isEmpty()) {
                        cachePlacesSync(valid);
                        return valid;
                    }
                    return getCachedActiveApproved(100, 0);
                })
                .onErrorReturn(e -> getCachedActiveApproved(100, 0))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Place>> getAll() {
        List<Place> cached = getCachedActiveApproved(100, 0);
        if (!cached.isEmpty()) {
            return Single.just(cached);
        }
        return restaurantRemoteDataSource.searchRestaurants("", 0, 50)
                .map(list -> {
                    List<Place> valid = filterValid(list);
                    cachePlacesSync(valid);
                    return valid;
                })
                .onErrorReturn(e -> getCachedActiveApproved(100, 0))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Place> getById(String placeId) {
        if (placeId == null || placeId.trim().isEmpty()) {
            return Single.error(new IllegalArgumentException("placeId is empty"));
        }
        return restaurantRemoteDataSource.getRestaurantDetail(placeId)
                .doOnSuccess(place -> {
                    if (place != null) {
                        cachePlacesSync(Collections.singletonList(place));
                    }
                })
                .onErrorResumeNext(err -> {
                    Place cached = memoryCache.get(placeId);
                    if (cached != null) {
                        return Single.just(cached);
                    }
                    return Single.error(err);
                })
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Observable<Place> observeById(String placeId) {
        if (placeId == null || placeId.trim().isEmpty()) {
            return Observable.empty();
        }
        if (!memoryCache.containsKey(placeId)) {
            restaurantRemoteDataSource.getRestaurantDetail(placeId)
                    .subscribeOn(Schedulers.io())
                    .subscribe(
                            place -> {
                                if (place != null) {
                                    cachePlacesSync(Collections.singletonList(place));
                                }
                            },
                            err -> {}
                    );
        }
        return cacheSubject
                .filter(list -> memoryCache.containsKey(placeId))
                .map(list -> memoryCache.get(placeId))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Observable<List<Place>> observeNearby(double lat, double lng, double radiusInMeters) {
        double latDelta = radiusInMeters / 111000.0;
        double lngDelta = radiusInMeters / (111000.0 * Math.cos(Math.toRadians(lat)));
        double minLat = lat - latDelta;
        double maxLat = lat + latDelta;
        double minLon = lng - lngDelta;
        double maxLon = lng + lngDelta;

        return cacheSubject
                .map(all -> getCachedInBoundingBox(minLat, maxLat, minLon, maxLon))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Place>> getActive() {
        return getActiveApproved(50, 0);
    }

    @Override
    public Single<List<Place>> getActiveApproved(int limit, int offset) {
        int size = Math.max(limit, 1);
        int page = Math.max(offset, 0) / size;
        return restaurantRemoteDataSource.searchRestaurants("", page, size)
                .map(list -> {
                    List<Place> valid = filterValid(list);
                    if (!valid.isEmpty()) {
                        cachePlacesSync(valid);
                        return valid;
                    }
                    return getCachedActiveApproved(limit, offset);
                })
                .onErrorReturn(e -> getCachedActiveApproved(limit, offset))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Place>> search(String keyword, int limit, int offset) {
        int size = Math.max(limit, 1);
        int page = Math.max(offset, 0) / size;
        return restaurantRemoteDataSource.searchRestaurants(keyword, page, size)
                .map(list -> {
                    List<Place> valid = filterValid(list);
                    if (!valid.isEmpty()) {
                        cachePlacesSync(valid);
                    }
                    return valid;
                })
                .onErrorReturn(e -> searchInMemoryCache(keyword, limit, offset))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Place>> getActiveByType(String placeType) {
        return getByType(placeType);
    }

    @Override
    public Single<List<Place>> getByType(String placeType) {
        return Single.fromCallable(() -> {
            List<Place> result = new ArrayList<>();
            if (placeType == null) return result;
            for (Place p : memoryCache.values()) {
                if (p != null && p.isActive && p.type != null && placeType.equalsIgnoreCase(p.type.name())) {
                    result.add(p);
                }
            }
            return result;
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Place>> getByCuisine(String cuisine) {
        return Single.fromCallable(() -> {
            List<Place> result = new ArrayList<>();
            if (cuisine == null) return result;
            String q = cuisine.trim().toLowerCase(Locale.ROOT);
            for (Place p : memoryCache.values()) {
                if (p != null && p.isActive && p.cuisine != null && p.cuisine.toLowerCase(Locale.ROOT).contains(q)) {
                    result.add(p);
                }
            }
            return result;
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Place>> getByCategoryIds(String categoryId) {
        return Single.fromCallable(() -> {
            List<Place> result = new ArrayList<>();
            if (categoryId == null) return result;
            for (Place p : memoryCache.values()) {
                if (p != null && p.isActive && p.categoryIds != null && p.categoryIds.contains(categoryId)) {
                    result.add(p);
                }
            }
            return result;
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Place>> getByLocation(String locationId) {
        return Single.fromCallable(() -> {
            List<Place> result = new ArrayList<>();
            if (locationId == null) return result;
            for (Place p : memoryCache.values()) {
                if (p != null && locationId.equals(p.locationId)) {
                    result.add(p);
                }
            }
            return result;
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Place>> getByOwner(String ownerId) {
        return Single.fromCallable(() -> {
            List<Place> result = new ArrayList<>();
            if (ownerId == null) return result;
            for (Place p : memoryCache.values()) {
                if (p != null && ownerId.equals(p.ownerId)) {
                    result.add(p);
                }
            }
            return result;
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Place>> getTopRated(int limit) {
        return restaurantRemoteDataSource.searchRestaurants("", 0, Math.max(limit, 1))
                .map(list -> {
                    List<Place> valid = filterValid(list);
                    if (!valid.isEmpty()) {
                        cachePlacesSync(valid);
                        return valid;
                    }
                    return getCachedTopRated(limit);
                })
                .onErrorReturn(e -> getCachedTopRated(limit))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Place>> getTrendingPlaces(int limit) {
        return restaurantRemoteDataSource.getTrendingRestaurants(limit)
                .map(list -> {
                    List<Place> valid = filterValid(list);
                    if (!valid.isEmpty()) {
                        cachePlacesSync(valid);
                        return valid;
                    }
                    return getCachedTrending(limit);
                })
                .onErrorReturn(e -> getCachedTrending(limit))
                .subscribeOn(Schedulers.io());
    }

    // =====================================================
    // UPDATE & DELETE
    // =====================================================

    @Override
    public Completable update(Place place) {
        if (place == null) return Completable.error(new IllegalArgumentException("Place is null"));
        return Completable.fromAction(() -> cachePlacesSync(Collections.singletonList(place)))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable updateRating(String placeId, float rating, int totalReviews) {
        return Completable.fromAction(() -> {
            Place existing = placeId != null ? memoryCache.get(placeId) : null;
            if (existing != null) {
                existing.rating = rating;
                existing.totalReviews = totalReviews;
                emitCacheSnapshot();
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable updateCheckInCount(String placeId, int checkInCount) {
        return Completable.fromAction(() -> {
            Place existing = placeId != null ? memoryCache.get(placeId) : null;
            if (existing != null) {
                existing.checkInCount = checkInCount;
                emitCacheSnapshot();
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable updateActive(String placeId, boolean active) {
        return Completable.fromAction(() -> {
            Place existing = placeId != null ? memoryCache.get(placeId) : null;
            if (existing != null) {
                existing.isActive = active;
                emitCacheSnapshot();
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable updateVerificationStatus(String placeId, Place.VerificationStatus status) {
        return Completable.fromAction(() -> {
            Place existing = placeId != null ? memoryCache.get(placeId) : null;
            if (existing != null && status != null) {
                existing.verificationStatus = status;
                emitCacheSnapshot();
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable deletePlace(String id) {
        return Completable.fromAction(() -> {
            if (id != null) {
                memoryCache.remove(id);
                osmCachedAtMap.remove(id);
                emitCacheSnapshot();
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable cleanupExpiredOsmCache(long maxAgeMillis) {
        return Completable.fromAction(() -> {
            long expiryTimestamp = System.currentTimeMillis() - maxAgeMillis;
            boolean removedAny = false;
            for (Map.Entry<String, Long> entry : new ArrayList<>(osmCachedAtMap.entrySet())) {
                if (entry.getValue() != null && entry.getValue() < expiryTimestamp) {
                    osmCachedAtMap.remove(entry.getKey());
                    memoryCache.remove(entry.getKey());
                    removedAny = true;
                }
            }
            if (removedAny) {
                emitCacheSnapshot();
            }
        }).subscribeOn(Schedulers.io());
    }

    // =====================================================
    // IN-MEMORY CACHE HELPERS
    // =====================================================

    private void cachePlacesSync(List<Place> places) {
        if (places == null || places.isEmpty()) return;
        long now = System.currentTimeMillis();
        for (Place p : places) {
            if (p == null || p.placeId == null || p.placeId.trim().isEmpty()) continue;
            Place existing = memoryCache.get(p.placeId);
            if (existing != null && p.checkInCount == 0 && existing.checkInCount > 0) {
                p.checkInCount = existing.checkInCount;
            }
            memoryCache.put(p.placeId, p);
            if (p.placeId.startsWith("osm_")) {
                osmCachedAtMap.put(p.placeId, now);
            }
        }
        emitCacheSnapshot();
    }

    private void emitCacheSnapshot() {
        cacheSubject.onNext(new ArrayList<>(memoryCache.values()));
    }

    private List<Place> getCachedInBoundingBox(double minLat, double maxLat, double minLon, double maxLon) {
        List<Place> out = new ArrayList<>();
        for (Place p : memoryCache.values()) {
            if (p != null && isValidPlace(p) && p.lat != null && p.lon != null) {
                if (p.lat >= minLat && p.lat <= maxLat && p.lon >= minLon && p.lon <= maxLon) {
                    out.add(p);
                }
            }
        }
        return out;
    }

    private List<Place> getCachedActiveApproved(int limit, int offset) {
        List<Place> all = new ArrayList<>();
        for (Place p : memoryCache.values()) {
            if (p != null && isValidPlace(p) && p.isActive
                    && (p.verificationStatus == null || p.verificationStatus == Place.VerificationStatus.APPROVED)) {
                all.add(p);
            }
        }
        all.sort(Comparator.comparingDouble((Place p) -> p.rating).reversed());
        int start = Math.max(0, offset);
        if (start >= all.size()) return new ArrayList<>();
        int end = Math.min(all.size(), start + Math.max(limit, 0));
        return new ArrayList<>(all.subList(start, end));
    }

    private List<Place> searchInMemoryCache(String keyword, int limit, int offset) {
        String q = keyword != null ? keyword.trim().toLowerCase(Locale.ROOT) : "";
        List<Place> matches = new ArrayList<>();
        for (Place p : memoryCache.values()) {
            if (p == null || !isValidPlace(p)) continue;
            if (q.isEmpty()) {
                matches.add(p);
                continue;
            }
            String name = p.name != null ? p.name.toLowerCase(Locale.ROOT) : "";
            String addr = p.address != null ? p.address.toLowerCase(Locale.ROOT) : "";
            String cuisine = p.cuisine != null ? p.cuisine.toLowerCase(Locale.ROOT) : "";
            if (name.contains(q) || addr.contains(q) || cuisine.contains(q)) {
                matches.add(p);
            }
        }
        int start = Math.max(0, offset);
        if (start >= matches.size()) return new ArrayList<>();
        int end = Math.min(matches.size(), start + Math.max(limit, 0));
        return new ArrayList<>(matches.subList(start, end));
    }

    private List<Place> getCachedTopRated(int limit) {
        List<Place> all = new ArrayList<>(memoryCache.values());
        all.sort(Comparator.comparingDouble((Place p) -> p.rating).reversed());
        return all.size() > limit ? new ArrayList<>(all.subList(0, Math.max(limit, 0))) : all;
    }

    private List<Place> getCachedTrending(int limit) {
        List<Place> all = new ArrayList<>(memoryCache.values());
        all.sort(Comparator.comparingInt((Place p) -> p.totalReviews).reversed());
        return all.size() > limit ? new ArrayList<>(all.subList(0, Math.max(limit, 0))) : all;
    }

    // =====================================================
    // CATEGORY MATCHING & FILTER / CLEAN HELPERS
    // =====================================================

    private static void matchCategories(Place place, List<Category> activeCategories) {
        if (place == null || activeCategories == null || activeCategories.isEmpty()) return;

        List<String> matchedIds = new ArrayList<>();
        List<String> matchedNames = new ArrayList<>();

        String placeName = place.name != null ? place.name.toLowerCase(Locale.ROOT) : "";
        String cuisine = place.cuisine != null ? place.cuisine.toLowerCase(Locale.ROOT) : "";
        String typeDisplay = place.type != null ? place.type.displayName.toLowerCase(Locale.ROOT) : "";
        String existingCatNames = place.categoryNames != null ? String.join(" ", place.categoryNames).toLowerCase(Locale.ROOT) : "";

        String searchTarget = placeName + " " + cuisine + " " + typeDisplay + " " + existingCatNames;

        for (Category cat : activeCategories) {
            boolean isParentMatched = false;
            String catId = cat.categoryId;
            String catName = cat.categoryName;

            if (catName != null && !catName.trim().isEmpty()) {
                String catNameLower = catName.trim().toLowerCase(Locale.ROOT);
                if (searchTarget.contains(catNameLower)) {
                    if (!matchedIds.contains(catId)) {
                        matchedIds.add(catId);
                        matchedNames.add(catName);
                    }
                    isParentMatched = true;
                }
            }

            if (cat.subCategories != null) {
                for (Category.SubCategory sub : cat.subCategories) {
                    if (sub.subName != null && !sub.subName.trim().isEmpty()) {
                        String[] subKeywords = sub.subName.toLowerCase(Locale.ROOT).split("/");
                        for (String kw : subKeywords) {
                            if (!kw.trim().isEmpty() && searchTarget.contains(kw.trim())) {
                                if (!matchedIds.contains(sub.subId)) {
                                    matchedIds.add(sub.subId);
                                    matchedNames.add(sub.subName);
                                }
                                if (!isParentMatched && !matchedIds.contains(catId)) {
                                    matchedIds.add(catId);
                                    matchedNames.add(catName);
                                    isParentMatched = true;
                                }
                                break;
                            }
                        }
                    }
                }
            }
        }

        if (matchedIds.isEmpty()) {
            for (Category cat : activeCategories) {
                String catId = cat.categoryId;
                String catName = cat.categoryName;
                String catNameLower = catName != null ? catName.toLowerCase(Locale.ROOT) : "";

                if ((cuisine.contains("sandwich") || cuisine.contains("bread") || cuisine.contains("burger") || cuisine.contains("pizza") || place.type == Place.PlaceType.FAST_FOOD || place.type == Place.PlaceType.BAKERY)
                        && (catNameLower.contains("bánh") || catNameLower.contains("nhanh"))) {
                    if (!matchedIds.contains(catId)) {
                        matchedIds.add(catId);
                        matchedNames.add(catName);
                    }
                } else if ((cuisine.contains("coffee") || cuisine.contains("tea") || cuisine.contains("bubble_tea") || place.type == Place.PlaceType.CAFE)
                        && (catNameLower.contains("uống") || catNameLower.contains("cà phê") || catNameLower.contains("cafe") || catNameLower.contains("trà"))) {
                    if (!matchedIds.contains(catId)) {
                        matchedIds.add(catId);
                        matchedNames.add(catName);
                    }
                } else if ((cuisine.contains("noodle") || cuisine.contains("pho") || cuisine.contains("ramen") || cuisine.contains("pasta"))
                        && (catNameLower.contains("phở") || catNameLower.contains("bún") || catNameLower.contains("mì"))) {
                    if (!matchedIds.contains(catId)) {
                        matchedIds.add(catId);
                        matchedNames.add(catName);
                    }
                } else if ((cuisine.contains("rice") || cuisine.contains("vietnamese") || place.type == Place.PlaceType.RESTAURANT)
                        && catNameLower.contains("cơm")) {
                    if (!matchedIds.contains(catId)) {
                        matchedIds.add(catId);
                        matchedNames.add(catName);
                    }
                }
            }
        }

        if (matchedIds.isEmpty()) {
            Category defaultCat = activeCategories.get(0);
            matchedIds.add(defaultCat.categoryId);
            matchedNames.add(defaultCat.categoryName);
        }

        place.setCategoryIds(matchedIds);
        place.setCategoryNames(matchedNames);
    }

    private boolean isValidPlace(Place p) {
        String name = p.name;
        if (name == null) return false;
        name = name.trim();
        return name.length() >= 2 && !LEGACY_JUNK_NAME.equals(name);
    }

    private List<Place> filterValid(List<Place> input) {
        List<Place> out = new ArrayList<>();
        if (input == null) return out;
        for (Place p : input) {
            if (p != null && isValidPlace(p)) out.add(p);
        }
        return out;
    }

    /** Returns backend places first, then appends cached OSM places with different IDs. */
    private List<Place> mergePlaces(List<Place> remotePlaces, List<Place> localPlaces) {
        if (localPlaces != null && !localPlaces.isEmpty() && remotePlaces != null) {
            Map<String, Integer> localCheckIns = new LinkedHashMap<>();
            for (Place lp : localPlaces) {
                if (lp != null && lp.placeId != null && lp.checkInCount > 0) {
                    localCheckIns.put(lp.placeId, lp.checkInCount);
                }
            }
            for (Place rp : remotePlaces) {
                if (rp != null && rp.placeId != null) {
                    Integer localCount = localCheckIns.get(rp.placeId);
                    if (localCount != null && localCount > rp.checkInCount) {
                        rp.checkInCount = localCount;
                    }
                }
            }
        }
        Map<String, Place> unique = new LinkedHashMap<>();
        addPlacesToMerge(unique, remotePlaces);
        addPlacesToMerge(unique, localPlaces);
        return new ArrayList<>(unique.values());
    }

    private void addPlacesToMerge(Map<String, Place> unique, List<Place> places) {
        if (places == null) return;
        for (Place place : places) {
            if (place == null || !isValidPlace(place)) continue;
            String key;
            if (place.placeId != null && !place.placeId.trim().isEmpty()) {
                key = "id:" + place.placeId;
            } else {
                String name = place.name.trim().toLowerCase(Locale.ROOT);
                long lat = place.lat == null ? 0 : Math.round(place.lat * 100000.0);
                long lon = place.lon == null ? 0 : Math.round(place.lon * 100000.0);
                key = name + "|" + lat + "|" + lon;
            }
            unique.putIfAbsent(key, place);
        }
    }

    private List<Place> cleanAndDedupe(List<Place> input) {
        Map<String, Place> unique = new LinkedHashMap<>();
        for (Place p : input) {
            if (!isValidPlace(p)) continue;
            if (p.type == Place.PlaceType.UNKNOWN) continue;
            if (p.lat == null || p.lon == null) continue;

            String key = p.name.trim().toLowerCase(Locale.ROOT) + "|"
                    + Math.round(p.lat * 2000) + "|"
                    + Math.round(p.lon * 2000);
            unique.putIfAbsent(key, p);
        }
        return new ArrayList<>(unique.values());
    }
}