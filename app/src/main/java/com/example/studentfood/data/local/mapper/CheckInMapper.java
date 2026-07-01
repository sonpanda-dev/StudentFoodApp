package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.CheckInEntity;
import com.example.studentfood.domain.model.CheckIn;

import java.util.ArrayList;
import java.util.List;

public class CheckInMapper {

    public static CheckInEntity toEntity(CheckIn checkIn) {
        if (checkIn == null) return null;
        CheckInEntity entity = new CheckInEntity();
        entity.setCheckinId(checkIn.getCheckinId());
        entity.setUserId(checkIn.getUserId());
        entity.setPlaceId(checkIn.getPlaceId());
        entity.setCheckinTime(checkIn.getCheckinTime());
        entity.setNote(checkIn.getNote());
        entity.setCreatedAt(checkIn.getCreatedAt());
        return entity;
    }

    public static CheckIn toDomain(CheckInEntity entity) {
        if (entity == null) return null;
        CheckIn checkIn = new CheckIn();
        checkIn.setCheckinId(entity.getCheckinId());
        checkIn.setUserId(entity.getUserId());
        checkIn.setPlaceId(entity.getPlaceId());
        checkIn.setCheckinTime(entity.getCheckinTime());
        checkIn.setNote(entity.getNote());
        checkIn.setCreatedAt(entity.getCreatedAt());
        return checkIn;
    }

    public static List<CheckIn> toDomainList(List<CheckInEntity> entities) {
        List<CheckIn> checkIns = new ArrayList<>();
        if (entities != null) {
            for (CheckInEntity entity : entities) {
                checkIns.add(toDomain(entity));
            }
        }
        return checkIns;
    }
}
