package com.example.studentfood.data.mapper;

import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.domain.model.common.Image;
import com.example.studentfood.domain.model.common.Notification;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationBackendMapper {

    public static Notification toDomain(Map<String, Object> map) {
        if (map == null) return null;

        Notification notification = new Notification();
        notification.setNotificationId(DtoMapUtils.str(map, "notificationId"));
        notification.setUserId(DtoMapUtils.str(map, "userId"));
        notification.setTitle(DtoMapUtils.str(map, "title"));
        notification.setContent(DtoMapUtils.str(map, "content"));
        notification.setTypeFromString(DtoMapUtils.str(map, "type"));
        notification.setRefId(DtoMapUtils.str(map, "refId"));
        notification.setRefType(DtoMapUtils.str(map, "refType"));
        notification.setRead(DtoMapUtils.boolVal(map, "isRead", false));
        notification.setSendDate(System.currentTimeMillis());

        String senderAvatar = DtoMapUtils.str(map, "senderAvatar");
        if (senderAvatar != null && !senderAvatar.isEmpty()) {
            Image avatar = new Image();
            avatar.setImageValue(senderAvatar);
            avatar.source = Image.ImageSource.URL;
            notification.setSenderAvatar(avatar);
        }

        return notification;
    }

    public static Map<String, Object> toMap(Notification notification) {
        if (notification == null) return null;

        Map<String, Object> map = new HashMap<>();
        map.put("notificationId", notification.getNotificationId());
        map.put("userId", notification.getUserId());
        map.put("title", notification.getTitle());
        map.put("content", notification.getContent());
        map.put("type", notification.getType() != null ? notification.getType().name() : "SYSTEM");
        map.put("refId", notification.getRefId());
        map.put("refType", notification.getRefType());
        map.put("isRead", notification.isRead());
        if (notification.getSenderAvatar() != null) {
            map.put("senderAvatar", notification.getSenderAvatar().getImageValue());
        }

        return map;
    }

    public static List<Notification> toDomainList(List<Map<String, Object>> maps) {
        List<Notification> list = new ArrayList<>();
        if (maps == null) return list;
        for (Map<String, Object> map : maps) {
            Notification n = toDomain(map);
            if (n != null) list.add(n);
        }
        return list;
    }
}
