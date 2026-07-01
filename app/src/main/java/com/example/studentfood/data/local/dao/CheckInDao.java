package com.example.studentfood.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.CheckInEntity;

import java.util.List;

@Dao
public interface CheckInDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(CheckInEntity checkIn);

    @Update
    void update(CheckInEntity checkIn);

    @Delete
    void delete(CheckInEntity checkIn);

    @Query("SELECT * FROM checkins WHERE checkinId = :checkinId")
    LiveData<CheckInEntity> getCheckInById(String checkinId);

    // Lịch sử check-in của user
    @Query("SELECT * FROM checkins WHERE userId = :userId ORDER BY checkinTime DESC")
    LiveData<List<CheckInEntity>> getCheckInsByUser(String userId);

    // Danh sách người check-in tại quán
    @Query("SELECT * FROM checkins WHERE placeId = :placeId ORDER BY checkinTime DESC")
    LiveData<List<CheckInEntity>> getCheckInsByPlace(String placeId);

    // Thống kê check-in theo địa điểm và khoảng thời gian
    @Query("SELECT * FROM checkins WHERE placeId = :placeId AND checkinTime BETWEEN :startTime AND :endTime ORDER BY checkinTime DESC")
    LiveData<List<CheckInEntity>> getCheckInsByPlaceAndTime(String placeId, long startTime, long endTime);

    @Query("SELECT COUNT(*) FROM checkins WHERE placeId = :placeId")
    LiveData<Integer> getCheckInCountByPlace(String placeId);
}
