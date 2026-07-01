package com.example.studentfood.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.example.studentfood.data.local.dao.ReportDao;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.ReportEntity;
import com.example.studentfood.data.local.mapper.ReportMapper;
import com.example.studentfood.domain.model.Report;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReportRepository {

    private final ReportDao reportDao;
    private final ExecutorService executorService;

    public ReportRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        reportDao = db.reportDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    public void insert(Report report) {
        executorService.execute(() -> reportDao.insert(ReportMapper.toEntity(report)));
    }

    public void update(Report report) {
        executorService.execute(() -> reportDao.update(ReportMapper.toEntity(report)));
    }

    public void delete(Report report) {
        executorService.execute(() -> reportDao.delete(ReportMapper.toEntity(report)));
    }

    public LiveData<Report> getReportById(String reportId) {
        return Transformations.map(reportDao.getReportById(reportId), ReportMapper::toDomain);
    }

    public LiveData<List<Report>> getAllReports() {
        return Transformations.map(reportDao.getAllReports(), ReportMapper::toDomainList);
    }

    public LiveData<List<Report>> getReportsByUser(String userId) {
        return Transformations.map(reportDao.getReportsByUser(userId), ReportMapper::toDomainList);
    }

    public LiveData<List<Report>> getReportsByTarget(String targetId, Report.ReportTargetType targetType) {
        return Transformations.map(
                reportDao.getReportsByTarget(targetId, targetType.name()),
                ReportMapper::toDomainList
        );
    }

    public LiveData<List<Report>> getReportsByStatus(Report.ReportStatus status) {
        return Transformations.map(
                reportDao.getReportsByStatus(status.name()),
                ReportMapper::toDomainList
        );
    }
}
