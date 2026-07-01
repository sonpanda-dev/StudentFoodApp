package com.example.studentfood.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.ReportEntity;

import java.util.List;

@Dao
public interface ReportDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ReportEntity report);

    @Update
    void update(ReportEntity report);

    @Delete
    void delete(ReportEntity report);

    @Query("SELECT * FROM reports WHERE reportId = :reportId")
    LiveData<ReportEntity> getReportById(String reportId);

    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    LiveData<List<ReportEntity>> getAllReports();

    @Query("SELECT * FROM reports WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<ReportEntity>> getReportsByUser(String userId);

    @Query("SELECT * FROM reports WHERE targetId = :targetId AND targetType = :targetType")
    LiveData<List<ReportEntity>> getReportsByTarget(String targetId, String targetType);

    @Query("SELECT * FROM reports WHERE status = :status ORDER BY createdAt DESC")
    LiveData<List<ReportEntity>> getReportsByStatus(String status);
}
