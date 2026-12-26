package com.example.studentfood.domain.repository.place;

import com.example.studentfood.domain.model.place.PlaceReport;

import io.reactivex.rxjava3.core.Completable;

public interface PlaceReportRepository {
    Completable submitReport(PlaceReport report);
}
