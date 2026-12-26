package com.example.studentfood.data.repository.place;

import com.example.studentfood.core.common.AppSchedulers;
import com.example.studentfood.data.remote.datasource.PlaceModerationRemoteDataSource;
import com.example.studentfood.domain.model.place.PlaceReport;
import com.example.studentfood.domain.repository.place.PlaceReportRepository;

import java.util.HashMap;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;

@Singleton
public class PlaceReportRepositoryImpl implements PlaceReportRepository {

    private final PlaceModerationRemoteDataSource moderationRemoteDataSource;

    @Inject
    public PlaceReportRepositoryImpl(PlaceModerationRemoteDataSource moderationRemoteDataSource) {
        this.moderationRemoteDataSource = moderationRemoteDataSource;
    }

    @Override
    public Completable submitReport(PlaceReport report) {
        if (report == null) return Completable.complete();

        Map<String, Object> req = new HashMap<>();
        req.put("targetType", "PLACE");
        req.put("targetId", report.placeId);
        String reason = (report.reportType != null ? report.reportType.name() + ": " : "")
                + (report.description != null ? report.description : "");
        req.put("reason", reason);

        return moderationRemoteDataSource.createReport(req)
                .ignoreElement()
                .subscribeOn(AppSchedulers.io());
    }
}
