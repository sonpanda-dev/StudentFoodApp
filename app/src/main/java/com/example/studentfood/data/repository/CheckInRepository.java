package com.example.studentfood.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.example.studentfood.data.local.dao.CheckInDao;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.CheckInEntity;
import com.example.studentfood.data.local.mapper.CheckInMapper;
import com.example.studentfood.domain.model.CheckIn;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CheckInRepository {

    private final CheckInDao checkInDao;
    private final ExecutorService executorService;

    public CheckInRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        checkInDao = db.checkInDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    public void insert(CheckIn checkIn) {
        executorService.execute(() -> checkInDao.insert(CheckInMapper.toEntity(checkIn)));
    }

    public void update(CheckIn checkIn) {
        executorService.execute(() -> checkInDao.update(CheckInMapper.toEntity(checkIn)));
    }

    public void delete(CheckIn checkIn) {
        executorService.execute(() -> checkInDao.delete(CheckInMapper.toEntity(checkIn)));
    }

    public LiveData<CheckIn> getCheckInById(String checkinId) {
        return Transformations.map(checkInDao.getCheckInById(checkinId), CheckInMapper::toDomain);
    }

    public LiveData<List<CheckIn>> getCheckInsByUser(String userId) {
        return Transformations.map(checkInDao.getCheckInsByUser(userId), CheckInMapper::toDomainList);
    }

    public LiveData<List<CheckIn>> getCheckInsByPlace(String placeId) {
        return Transformations.map(checkInDao.getCheckInsByPlace(placeId), CheckInMapper::toDomainList);
    }

    public LiveData<List<CheckIn>> getCheckInsByPlaceAndTime(String placeId, long startTime, long endTime) {
        return Transformations.map(
                checkInDao.getCheckInsByPlaceAndTime(placeId, startTime, endTime),
                CheckInMapper::toDomainList
        );
    }

    public LiveData<Integer> getCheckInCountByPlace(String placeId) {
        return checkInDao.getCheckInCountByPlace(placeId);
    }
}
