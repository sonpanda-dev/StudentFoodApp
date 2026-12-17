package com.example.studentfood.data.repository.place;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.core.common.AppSchedulers;
import com.example.studentfood.data.remote.datasource.CheckInRemoteDataSource;
import com.example.studentfood.domain.model.place.CheckIn;
import com.example.studentfood.domain.repository.place.CheckInRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

@Singleton
public class CheckInRepositoryImpl implements CheckInRepository {

    private final CheckInRemoteDataSource remoteDataSource;
    private final ConcurrentHashMap<String, CheckIn> checkInCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, MutableLiveData<List<CheckIn>>> userCheckInsLiveData = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, MutableLiveData<List<CheckIn>>> placeCheckInsLiveData = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, MutableLiveData<Integer>> placeCountLiveData = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, MutableLiveData<Integer>> userCountLiveData = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, MutableLiveData<Integer>> userPlaceCountLiveData = new ConcurrentHashMap<>();

    @Inject
    public CheckInRepositoryImpl(CheckInRemoteDataSource remoteDataSource) {
        this.remoteDataSource = remoteDataSource;
    }

    @Override
    public Completable insert(CheckIn checkIn) {
        if (checkIn == null) return Completable.complete();
        return remoteDataSource.checkIn(checkIn)
                .doOnSuccess(saved -> {
                    CheckIn toStore = saved != null ? saved : checkIn;
                    if (toStore.checkinId == null || toStore.checkinId.isEmpty()) {
                        toStore.checkinId = (checkIn.checkinId != null && !checkIn.checkinId.isEmpty())
                                ? checkIn.checkinId
                                : "ci_" + System.currentTimeMillis();
                    }
                    if (toStore.placeId == null) toStore.placeId = checkIn.placeId;
                    if (toStore.userId == null) toStore.userId = checkIn.userId;
                    if (toStore.createdAt <= 0L) toStore.createdAt = System.currentTimeMillis();
                    cacheCheckIn(toStore);
                })
                .ignoreElement()
                .onErrorResumeNext(err -> {
                    if (err instanceof retrofit2.HttpException) {
                        try {
                            retrofit2.HttpException httpEx = (retrofit2.HttpException) err;
                            if (httpEx.code() == 400 && httpEx.response() != null && httpEx.response().errorBody() != null) {
                                String body = httpEx.response().errorBody().string();
                                if (body.contains("CHECKIN_TOO_FAR") || body.contains("quá xa")) {
                                    return Completable.error(new RuntimeException("CHECKIN_TOO_FAR"));
                                }
                                if (body.contains("CHECKIN_TOO_FREQUENT") || body.contains("2 tiếng")) {
                                    return Completable.error(new RuntimeException("CHECKIN_TOO_FREQUENT"));
                                }
                            }
                        } catch (Exception ignored) {}
                    }
                    return Completable.error(err);
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable update(CheckIn checkIn) {
        return Completable.fromAction(() -> {
            if (checkIn != null && checkIn.checkinId != null) {
                cacheCheckIn(checkIn);
            }
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable delete(CheckIn checkIn) {
        return Completable.fromAction(() -> {
            if (checkIn != null && checkIn.checkinId != null) {
                CheckIn removed = checkInCache.remove(checkIn.checkinId);
                if (removed != null) {
                    notifyLiveDataFor(removed.userId, removed.placeId);
                }
            }
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public LiveData<CheckIn> getCheckInById(String checkinId) {
        MutableLiveData<CheckIn> liveData = new MutableLiveData<>();
        if (checkinId != null) {
            liveData.postValue(checkInCache.get(checkinId));
        }
        return liveData;
    }

    @Override
    public LiveData<List<CheckIn>> getCheckInsByUser(String userId) {
        String key = userId != null ? userId : "";
        MutableLiveData<List<CheckIn>> liveData = userCheckInsLiveData.computeIfAbsent(key, k -> new MutableLiveData<>());
        liveData.postValue(filterByUser(userId));
        syncUserCheckInsFromBackend(userId);
        return liveData;
    }

    @Override
    public LiveData<List<CheckIn>> getCheckInsByPlace(String placeId) {
        String key = placeId != null ? placeId : "";
        MutableLiveData<List<CheckIn>> liveData = placeCheckInsLiveData.computeIfAbsent(key, k -> new MutableLiveData<>());
        liveData.postValue(filterByPlace(placeId));
        syncPlaceCheckInsFromBackend(placeId);
        return liveData;
    }

    @Override
    public LiveData<List<CheckIn>> getCheckInsByPlaceAndTime(String placeId, long startTime, long endTime) {
        MutableLiveData<List<CheckIn>> liveData = new MutableLiveData<>();
        liveData.postValue(filterByPlaceAndTime(placeId, startTime, endTime));
        remoteDataSource.getPlaceCheckIns(placeId)
                .subscribeOn(Schedulers.io())
                .subscribe(list -> {
                    if (list != null) {
                        for (CheckIn c : list) {
                            storeWithoutNotify(c);
                        }
                        notifyLiveDataFor(null, placeId);
                    }
                    liveData.postValue(filterByPlaceAndTime(placeId, startTime, endTime));
                }, err -> {});
        return liveData;
    }

    @Override
    public LiveData<Integer> getCheckInCountByPlace(String placeId) {
        String key = placeId != null ? placeId : "";
        MutableLiveData<Integer> liveData = placeCountLiveData.computeIfAbsent(key, k -> new MutableLiveData<>());
        liveData.postValue(filterByPlace(placeId).size());
        syncPlaceCheckInsFromBackend(placeId);
        return liveData;
    }

    @Override
    public LiveData<Integer> getCheckInCountByUserAndPlace(String userId, String placeId) {
        String key = (userId != null ? userId : "") + "|" + (placeId != null ? placeId : "");
        MutableLiveData<Integer> liveData = userPlaceCountLiveData.computeIfAbsent(key, k -> new MutableLiveData<>());
        liveData.postValue(getCheckInCountByUserAndPlaceSync(userId, placeId));
        remoteDataSource.getCheckInStats(placeId, userId)
                .subscribeOn(Schedulers.io())
                .subscribe(stats -> {
                    if (stats != null) {
                        Object countObj = stats.get("userCheckInCount");
                        if (countObj == null) countObj = stats.get("userCount");
                        if (countObj instanceof Number) {
                            liveData.postValue(((Number) countObj).intValue());
                        }
                    }
                }, err -> {});
        return liveData;
    }

    @Override
    public int getCheckInCountByUserAndPlaceSync(String userId, String placeId) {
        if (userId == null || placeId == null) return 0;
        int count = 0;
        for (CheckIn c : checkInCache.values()) {
            if (userId.equals(c.userId) && placeId.equals(c.placeId)) {
                count++;
            }
        }
        return count;
    }

    @Override
    public Long getLatestCheckInTime(String userId, String placeId) {
        if (userId == null || placeId == null) return null;
        Long latest = null;
        for (CheckIn c : checkInCache.values()) {
            if (userId.equals(c.userId) && placeId.equals(c.placeId)) {
                if (latest == null || c.createdAt > latest) {
                    latest = c.createdAt;
                }
            }
        }
        return latest;
    }

    @Override
    public LiveData<Integer> getCheckInCountByUser(String userId) {
        String key = userId != null ? userId : "";
        MutableLiveData<Integer> liveData = userCountLiveData.computeIfAbsent(key, k -> new MutableLiveData<>());
        liveData.postValue(filterByUser(userId).size());
        syncUserCheckInsFromBackend(userId);
        return liveData;
    }

    @Override
    public Single<Map<String, Object>> getCheckInStats(String placeId, String userId) {
        return remoteDataSource.getCheckInStats(placeId, userId)
                .onErrorReturnItem(Collections.emptyMap())
                .subscribeOn(AppSchedulers.io());
    }

    private void syncPlaceCheckInsFromBackend(String placeId) {
        if (placeId == null || placeId.isEmpty()) return;
        remoteDataSource.getPlaceCheckIns(placeId)
                .subscribeOn(Schedulers.io())
                .subscribe(list -> {
                    if (list != null) {
                        for (CheckIn c : list) {
                            storeWithoutNotify(c);
                        }
                        notifyLiveDataFor(null, placeId);
                    }
                }, err -> {});
    }

    private void syncUserCheckInsFromBackend(String userId) {
        if (userId == null || userId.isEmpty()) return;
        remoteDataSource.getUserCheckIns(userId)
                .subscribeOn(Schedulers.io())
                .subscribe(list -> {
                    if (list != null) {
                        for (CheckIn c : list) {
                            storeWithoutNotify(c);
                        }
                        notifyLiveDataFor(userId, null);
                    }
                }, err -> {});
    }

    private void storeWithoutNotify(CheckIn c) {
        if (c == null) return;
        String id = c.checkinId;
        if (id == null || id.isEmpty()) {
            id = (c.userId != null ? c.userId : "") + "_" + (c.placeId != null ? c.placeId : "") + "_" + c.createdAt;
            c.checkinId = id;
        }
        checkInCache.put(id, c);
    }

    private void cacheCheckIn(CheckIn c) {
        storeWithoutNotify(c);
        notifyLiveDataFor(c.userId, c.placeId);
    }

    private void notifyLiveDataFor(String userId, String placeId) {
        if (userId != null) {
            List<CheckIn> userList = filterByUser(userId);
            MutableLiveData<List<CheckIn>> uLd = userCheckInsLiveData.get(userId);
            if (uLd != null) uLd.postValue(userList);
            MutableLiveData<Integer> uCnt = userCountLiveData.get(userId);
            if (uCnt != null) uCnt.postValue(userList.size());
        }
        if (placeId != null) {
            List<CheckIn> placeList = filterByPlace(placeId);
            MutableLiveData<List<CheckIn>> pLd = placeCheckInsLiveData.get(placeId);
            if (pLd != null) pLd.postValue(placeList);
            MutableLiveData<Integer> pCnt = placeCountLiveData.get(placeId);
            if (pCnt != null) pCnt.postValue(placeList.size());
        }
        if (userId != null && placeId != null) {
            String key = userId + "|" + placeId;
            MutableLiveData<Integer> upCnt = userPlaceCountLiveData.get(key);
            if (upCnt != null) upCnt.postValue(getCheckInCountByUserAndPlaceSync(userId, placeId));
        }
    }

    private List<CheckIn> filterByUser(String userId) {
        List<CheckIn> list = new ArrayList<>();
        if (userId == null) return list;
        for (CheckIn c : checkInCache.values()) {
            if (userId.equals(c.userId)) {
                list.add(c);
            }
        }
        list.sort(Comparator.comparingLong((CheckIn c) -> c.createdAt).reversed());
        return list;
    }

    private List<CheckIn> filterByPlace(String placeId) {
        List<CheckIn> list = new ArrayList<>();
        if (placeId == null) return list;
        for (CheckIn c : checkInCache.values()) {
            if (placeId.equals(c.placeId)) {
                list.add(c);
            }
        }
        list.sort(Comparator.comparingLong((CheckIn c) -> c.createdAt).reversed());
        return list;
    }

    private List<CheckIn> filterByPlaceAndTime(String placeId, long startTime, long endTime) {
        List<CheckIn> list = new ArrayList<>();
        if (placeId == null) return list;
        for (CheckIn c : checkInCache.values()) {
            if (placeId.equals(c.placeId) && c.createdAt >= startTime && c.createdAt <= endTime) {
                list.add(c);
            }
        }
        list.sort(Comparator.comparingLong((CheckIn c) -> c.createdAt).reversed());
        return list;
    }
}
