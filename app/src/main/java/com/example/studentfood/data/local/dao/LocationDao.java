package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.studentfood.data.local.entity.LocationEntity;

import java.util.List;

@Dao
public interface LocationDao {

    // ================= INSERT =================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(LocationEntity location);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<LocationEntity> locations);

    // ================= READ =================

    @Query("SELECT * FROM locations")
    List<LocationEntity> getAll();

    @Query("SELECT * FROM locations WHERE locationId = :locationId LIMIT 1")
    LocationEntity getById(String locationId);

    @Query("SELECT * FROM locations WHERE city = :city")
    List<LocationEntity> getByCity(String city);

    @Query("SELECT * FROM locations ORDER BY updatedAt DESC")
    List<LocationEntity> getAllOrderByUpdatedTime();

    @Query("SELECT COUNT(*) FROM locations")
    int count();

    // ================= UPDATE =================

    @Update
    void update(LocationEntity location);

    @Query("UPDATE locations SET updatedAt = :time WHERE locationId = :locationId")
    void updateTime(String locationId, long time);

    // ================= DELETE =================

    @Delete
    void delete(LocationEntity location);

    @Query("DELETE FROM locations WHERE locationId = :locationId")
    void deleteById(String locationId);

    @Query("DELETE FROM locations")
    void deleteAll();
}