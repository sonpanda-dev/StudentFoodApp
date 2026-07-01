package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.ReportEntity;
import com.example.studentfood.domain.model.Report;

import java.util.ArrayList;
import java.util.List;

public class ReportMapper {

    public static ReportEntity toEntity(Report report) {
        if (report == null) return null;
        ReportEntity entity = new ReportEntity();
        entity.setReportId(report.getReportId());
        entity.setUserId(report.getUserId());
        entity.setTargetId(report.getTargetId());
        entity.setTargetType(report.getTargetType().name());
        entity.setReason(report.getReason());
        entity.setStatus(report.getStatus().name());
        entity.setCreatedAt(report.getCreatedAt());
        return entity;
    }

    public static Report toDomain(ReportEntity entity) {
        if (entity == null) return null;
        Report report = new Report();
        report.setReportId(entity.getReportId());
        report.setUserId(entity.getUserId());
        report.setTargetId(entity.getTargetId());
        report.setTargetType(Report.ReportTargetType.valueOf(entity.getTargetType()));
        report.setReason(entity.getReason());
        report.setStatus(Report.ReportStatus.valueOf(entity.getStatus()));
        report.setCreatedAt(entity.getCreatedAt());
        return report;
    }

    public static List<Report> toDomainList(List<ReportEntity> entities) {
        List<Report> reports = new ArrayList<>();
        if (entities != null) {
            for (ReportEntity entity : entities) {
                reports.add(toDomain(entity));
            }
        }
        return reports;
    }
}
