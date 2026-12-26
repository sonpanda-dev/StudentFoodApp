package com.example.studentfood.data.remote.datasource;

import android.util.Log;

import com.example.studentfood.data.remote.api.CheckInApiService;
import com.example.studentfood.domain.model.place.CheckIn;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Single;

@Singleton
public class CheckInRemoteDataSource {

    private final CheckInApiService apiService;

    @Inject
    public CheckInRemoteDataSource(CheckInApiService apiService) {
        this.apiService = apiService;
    }

    public Single<CheckIn> checkIn(CheckIn checkIn) {
        Map<String, Object> req = new HashMap<>();
        req.put("placeId", checkIn.placeId);
        req.put("note", checkIn.note);
        if (checkIn.latitude != null && checkIn.longitude != null
                && (checkIn.latitude != 0.0 || checkIn.longitude != 0.0)) {
            req.put("latitude", checkIn.latitude);
            req.put("longitude", checkIn.longitude);
        }

        return apiService.checkIn(checkIn.placeId, req)
                .doOnSubscribe(disposable -> {
                    if (com.example.studentfood.BuildConfig.DEBUG) {
                        Log.d("CheckInAPI", "POST api/v1/restaurants/" + checkIn.placeId + "/check-in, checkinTime=" + req.get("checkinTime"));
                    }
                })
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        if (com.example.studentfood.BuildConfig.DEBUG) Log.d("CheckInAPI", "Check-in API returned success");
                        return mapToCheckIn(res.getData());
                    }
                    if (res != null && !res.isSuccess() && res.getMessage() != null && !res.getMessage().isEmpty()) {
                        if (com.example.studentfood.BuildConfig.DEBUG) Log.e("CheckInAPI", "Check-in API rejected request: " + res.getMessage());
                        throw new RuntimeException(res.getMessage());
                    }
                    return checkIn;
                })
                .doOnError(error -> {
                    if (com.example.studentfood.BuildConfig.DEBUG) Log.e("CheckInAPI", "Check-in HTTP call failed", error);
                });
    }

    public Single<List<CheckIn>> getPlaceCheckIns(String placeId) {
        return apiService.getPlaceCheckIns(placeId)
                .map(res -> {
                    if (res == null || !res.isSuccess() || res.getData() == null) {
                        return Collections.<CheckIn>emptyList();
                    }
                    List<CheckIn> list = new ArrayList<>();
                    for (Map<String, Object> m : res.getData()) {
                        list.add(mapToCheckIn(m));
                    }
                    return list;
                });
    }

    public Single<List<CheckIn>> getUserCheckIns(String userId) {
        return apiService.getUserCheckIns(userId)
                .map(res -> {
                    if (res == null || !res.isSuccess() || res.getData() == null) {
                        return Collections.<CheckIn>emptyList();
                    }
                    List<CheckIn> list = new ArrayList<>();
                    for (Map<String, Object> m : res.getData()) {
                        list.add(mapToCheckIn(m));
                    }
                    return list;
                });
    }

    public Single<Map<String, Object>> getCheckInStats(String placeId, String userId) {
        return apiService.getCheckInStats(placeId, userId)
                .map(res -> (res != null && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    private CheckIn mapToCheckIn(Map<String, Object> map) {
        CheckIn c = new CheckIn();
        if (map.get("checkinId") != null) c.checkinId = String.valueOf(map.get("checkinId"));
        if (map.get("placeId") != null) c.placeId = String.valueOf(map.get("placeId"));
        if (map.get("userId") != null) c.userId = String.valueOf(map.get("userId"));
        if (map.get("note") != null) c.note = String.valueOf(map.get("note"));
        Object createdObj = map.get("createdAt");
        if (createdObj instanceof Number) {
            c.createdAt = ((Number) createdObj).longValue();
        } else if (createdObj instanceof String) {
            try {
                c.createdAt = Instant.parse((String) createdObj).toEpochMilli();
            } catch (Exception ignored) {}
        }
        return c;
    }
}
