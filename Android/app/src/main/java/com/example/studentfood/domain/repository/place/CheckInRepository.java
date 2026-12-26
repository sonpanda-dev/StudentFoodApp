package com.example.studentfood.domain.repository.place;

import androidx.lifecycle.LiveData;

import com.example.studentfood.domain.model.place.CheckIn;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface CheckInRepository {
    Completable insert(CheckIn checkIn);
    Completable update(CheckIn checkIn);
    Completable delete(CheckIn checkIn);
    LiveData<CheckIn> getCheckInById(String checkinId);
    LiveData<List<CheckIn>> getCheckInsByUser(String userId);
    LiveData<List<CheckIn>> getCheckInsByPlace(String placeId);
    LiveData<List<CheckIn>> getCheckInsByPlaceAndTime(String placeId, long startTime, long endTime);
    LiveData<Integer> getCheckInCountByPlace(String placeId);
    LiveData<Integer> getCheckInCountByUserAndPlace(String userId, String placeId);
    int getCheckInCountByUserAndPlaceSync(String userId, String placeId);
    Long getLatestCheckInTime(String userId, String placeId);
    LiveData<Integer> getCheckInCountByUser(String userId);
    Single<Map<String, Object>> getCheckInStats(String placeId, String userId);
}
