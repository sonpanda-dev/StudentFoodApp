package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.NotificationEntity;
import com.example.studentfood.domain.model.Notification;

import java.util.ArrayList;
import java.util.List;

public class NotificationMapper {

    // ================= DOMAIN -> ENTITY =================
    public static NotificationEntity toEntity(Notification n) {
        if (n == null) return null;

        NotificationEntity e = new NotificationEntity();

        e.setNotificationId(n.getNotificationId());
        e.setUserId(n.getUserId());
        e.setRefId(n.getRefId());
        e.setRefType(n.getRefType());
        e.setActionType(n.getActionType());
        e.setTitle(n.getTitle());
        e.setContent(n.getContent());
        e.setType(n.getTypeValue());
        e.setIsRead(n.isRead() ? 1 : 0);
        e.setCreatedAt(n.getSendDate());

        return e;
    }

    // ================= ENTITY -> DOMAIN =================
    public static Notification toDomain(NotificationEntity e) {
        if (e == null) return null;

        Notification n = new Notification();

        n.setNotificationId(e.getNotificationId());
        n.setUserId(e.getUserId());
        n.setRefId(e.getRefId());
        n.setRefType(e.getRefType());
        n.setActionType(e.getActionType());
        n.setTitle(e.getTitle());
        n.setContent(e.getContent());
        n.setTypeFromString(e.getType());
        n.setRead(e.getIsRead() == 1);
        n.setSendDate(e.getCreatedAt());

        return n;
    }

    // ================= LIST ENTITY -> DOMAIN =================
    public static List<Notification> toDomainList(List<NotificationEntity> entities) {
        List<Notification> result = new ArrayList<>();
        if (entities == null) return result;

        for (NotificationEntity e : entities) {
            result.add(toDomain(e));
        }

        return result;
    }

    // ================= LIST DOMAIN -> ENTITY =================
    public static List<NotificationEntity> toEntityList(List<Notification> list) {
        List<NotificationEntity> result = new ArrayList<>();
        if (list == null) return result;

        for (Notification n : list) {
            result.add(toEntity(n));
        }

        return result;
    }
}