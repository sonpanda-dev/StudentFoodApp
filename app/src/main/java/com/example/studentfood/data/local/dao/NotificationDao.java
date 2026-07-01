package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.NotificationEntity;

import java.util.List;

@Dao
public interface NotificationDao {

    // ================= INSERT =================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(NotificationEntity notification);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<NotificationEntity> notifications);

    // ================= GET LIST =================

    // Feed chính: user + time (đã có index idx_noti_user_time)
    @Query("SELECT * FROM notifications " +
            "WHERE user_id = :userId " +
            "ORDER BY created_at DESC")
    List<NotificationEntity> getNotificationsByUser(String userId);

    // Filter theo type (PROMO / ORDER / SYSTEM)
    @Query("SELECT * FROM notifications " +
            "WHERE user_id = :userId AND type = :type " +
            "ORDER BY created_at DESC")
    List<NotificationEntity> getNotificationsByType(String userId, String type);

    // ================= UNREAD =================

    // Badge count (quan trọng nhất)
    @Query("SELECT COUNT(*) FROM notifications " +
            "WHERE user_id = :userId AND is_read = 0")
    int getUnreadCount(String userId);

    // Lấy danh sách chưa đọc
    @Query("SELECT * FROM notifications " +
            "WHERE user_id = :userId AND is_read = 0 " +
            "ORDER BY created_at DESC")
    List<NotificationEntity> getUnreadNotifications(String userId);

    // ================= UPDATE =================

    // Đánh dấu 1 notification đã đọc
    @Query("UPDATE notifications SET is_read = 1 WHERE notification_id = :notificationId")
    void markAsRead(String notificationId);

    // Đánh dấu tất cả đã đọc
    @Query("UPDATE notifications SET is_read = 1 WHERE user_id = :userId")
    void markAllAsRead(String userId);

    // ================= DELETE =================

    @Query("DELETE FROM notifications WHERE notification_id = :notificationId")
    void deleteById(String notificationId);

    @Query("DELETE FROM notifications WHERE user_id = :userId")
    void deleteByUser(String userId);

    // ================= PAGING SIMPLE =================

    // Load pagination (load more)
    @Query("SELECT * FROM notifications " +
            "WHERE user_id = :userId " +
            "ORDER BY created_at DESC " +
            "LIMIT :limit OFFSET :offset")
    List<NotificationEntity> getNotificationsPaging(String userId, int limit, int offset);

    // ================= COUNT =================

    @Query("SELECT COUNT(*) FROM notifications WHERE user_id = :userId")
    int countByUser(String userId);

    @Query("SELECT COUNT(*) FROM notifications WHERE user_id = :userId AND type = :type")
    int countByType(String userId, String type);

    // ================= FILTER BY REF =================

    @Query("SELECT * FROM notifications " +
            "WHERE ref_type = :refType AND ref_id = :refId " +
            "ORDER BY created_at DESC")
    List<NotificationEntity> getByRef(String refType, String refId);
}