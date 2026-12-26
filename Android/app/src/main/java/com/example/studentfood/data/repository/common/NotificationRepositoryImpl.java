package com.example.studentfood.data.repository.common;

import android.util.Log;

import com.example.studentfood.data.remote.datasource.NotificationRemoteDataSource;
import com.example.studentfood.data.remote.fcm.NotificationHelper;
import com.example.studentfood.domain.model.common.Notification;
import com.example.studentfood.domain.repository.common.NotificationRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import io.reactivex.rxjava3.subjects.BehaviorSubject;

@Singleton
public class NotificationRepositoryImpl implements NotificationRepository {

    private static final String TAG = "NotificationRepoImpl";

    private final NotificationRemoteDataSource remoteDataSource;
    private final NotificationHelper notificationHelper;

    private final Object lock = new Object();
    private final Map<String, Notification> notificationStore = new LinkedHashMap<>();
    private final BehaviorSubject<List<Notification>> notificationsSubject =
            BehaviorSubject.createDefault(Collections.emptyList());

    private Disposable syncDisposable;
    private volatile String lastSyncedUserId;

    @Inject
    public NotificationRepositoryImpl(
            NotificationRemoteDataSource remoteDataSource,
            NotificationHelper notificationHelper
    ) {
        this.remoteDataSource = remoteDataSource;
        this.notificationHelper = notificationHelper;
    }

    @Override
    public void startRealtimeSync(String userId) {
        if (userId == null || userId.trim().isEmpty()) return;

        if (syncDisposable != null && !syncDisposable.isDisposed()) {
            syncDisposable.dispose();
        }

        lastSyncedUserId = userId;
        // Đồng bộ danh sách thông báo từ Spring Boot Backend vào bộ nhớ reactive
        syncDisposable = remoteDataSource.getMyNotifications(0, 50)
                .subscribeOn(Schedulers.io())
                .observeOn(Schedulers.io())
                .subscribe(
                        notifications -> {
                            synchronized (lock) {
                                if (notifications != null) {
                                    for (Notification n : notifications) {
                                        if (n == null) continue;
                                        if (n.getUserId() == null || n.getUserId().trim().isEmpty()) {
                                            n.setUserId(userId);
                                        }
                                        upsertLocked(n);
                                    }
                                }
                                emitSnapshotLocked();
                            }
                            Log.d(TAG, "Đã đồng bộ " + (notifications != null ? notifications.size() : 0) + " thông báo từ Backend");
                        },
                        error -> Log.w(TAG, "Lỗi đồng bộ thông báo từ Backend: " + error.getMessage())
                );
    }

    @Override
    public void stopRealtimeSync() {
        if (syncDisposable != null && !syncDisposable.isDisposed()) {
            syncDisposable.dispose();
            syncDisposable = null;
        }
    }

    @Override
    public Completable insert(Notification notification) {
        return Completable.fromAction(() -> {
            if (notification == null) return;
            synchronized (lock) {
                upsertLocked(notification);
                emitSnapshotLocked();
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable createNotification(Notification notification) {
        if (notification == null || notification.getUserId() == null || notification.getUserId().trim().isEmpty()) {
            return Completable.complete();
        }

        if (notification.getNotificationId() == null || notification.getNotificationId().trim().isEmpty()) {
            notification.setNotificationId(UUID.randomUUID().toString());
        }
        if (notification.getSendDate() <= 0) {
            notification.setSendDate(System.currentTimeMillis());
        }

        return Completable.fromAction(() -> {
            // 1. Lưu ngay vào bộ nhớ cục bộ để UI cập nhật tức thì (0ms)
            synchronized (lock) {
                upsertLocked(notification);
                emitSnapshotLocked();
            }

            // 2. Bắn thông báo lên thanh trạng thái hệ thống
            if (notificationHelper != null) {
                notificationHelper.showNotification(notification);
            }
        }).andThen(remoteDataSource.createNotification(notification)
                .doOnSuccess(created -> {
                    if (created != null) {
                        synchronized (lock) {
                            if (created.getUserId() == null || created.getUserId().trim().isEmpty()) {
                                created.setUserId(notification.getUserId());
                            }
                            upsertLocked(created);
                            emitSnapshotLocked();
                        }
                    }
                })
                .ignoreElement()
                .onErrorComplete())
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable insertAll(List<Notification> notifications) {
        return Completable.fromAction(() -> {
            if (notifications == null || notifications.isEmpty()) return;
            synchronized (lock) {
                for (Notification n : notifications) {
                    if (n != null) {
                        upsertLocked(n);
                    }
                }
                emitSnapshotLocked();
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Observable<List<Notification>> getByUser(String userId) {
        return notificationsSubject
                .doOnSubscribe(d -> {
                    if (userId != null && !userId.trim().isEmpty() && !userId.equals(lastSyncedUserId)) {
                        startRealtimeSync(userId);
                    }
                })
                .map(all -> filterByUser(all, userId));
    }

    @Override
    public Single<Integer> getUnreadCount(String userId) {
        return remoteDataSource.getUnreadCount()
                .subscribeOn(Schedulers.io())
                .map(Long::intValue)
                .onErrorReturn(err -> countUnreadLocal(userId));
    }

    @Override
    public Observable<Integer> observeUnreadCount(String userId) {
        return getByUser(userId)
                .map(list -> {
                    int unread = 0;
                    for (Notification n : list) {
                        if (n != null && !n.isRead()) {
                            unread++;
                        }
                    }
                    return unread;
                })
                .distinctUntilChanged();
    }

    @Override
    public Single<Integer> countByUser(String userId) {
        return Single.fromCallable(() -> {
            synchronized (lock) {
                return filterByUser(new ArrayList<>(notificationStore.values()), userId).size();
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable markAsRead(String notificationId) {
        return Completable.fromAction(() -> {
            if (notificationId == null) return;
            synchronized (lock) {
                Notification existing = notificationStore.get(notificationId);
                if (existing != null) {
                    existing.setRead(true);
                    emitSnapshotLocked();
                }
            }
        }).andThen(remoteDataSource.markAsRead(notificationId))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable markAllAsRead(String userId) {
        return Completable.fromAction(() -> {
            synchronized (lock) {
                boolean changed = false;
                for (Notification n : notificationStore.values()) {
                    if (n != null && matchesUser(n, userId) && !n.isRead()) {
                        n.setRead(true);
                        changed = true;
                    }
                }
                if (changed) {
                    emitSnapshotLocked();
                }
            }
        }).andThen(remoteDataSource.markAllAsRead())
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable deleteById(String notificationId) {
        return Completable.fromAction(() -> {
            if (notificationId == null) return;
            synchronized (lock) {
                if (notificationStore.remove(notificationId) != null) {
                    emitSnapshotLocked();
                }
            }
        }).andThen(remoteDataSource.deleteNotification(notificationId))
                .subscribeOn(Schedulers.io());
    }

    private void upsertLocked(Notification notification) {
        if (notification.getNotificationId() == null || notification.getNotificationId().trim().isEmpty()) {
            notification.setNotificationId(UUID.randomUUID().toString());
        }
        if (notification.getSendDate() <= 0) {
            notification.setSendDate(System.currentTimeMillis());
        }
        notificationStore.put(notification.getNotificationId(), notification);
    }

    private void emitSnapshotLocked() {
        List<Notification> snapshot = new ArrayList<>(notificationStore.values());
        snapshot.sort(Comparator.comparingLong(Notification::getSendDate).reversed());
        notificationsSubject.onNext(snapshot);
    }

    private List<Notification> filterByUser(List<Notification> source, String userId) {
        List<Notification> result = new ArrayList<>();
        if (source == null) return result;
        for (Notification n : source) {
            if (n != null && matchesUser(n, userId)) {
                result.add(n);
            }
        }
        result.sort(Comparator.comparingLong(Notification::getSendDate).reversed());
        return result;
    }

    private boolean matchesUser(Notification notification, String userId) {
        if (userId == null || userId.trim().isEmpty()) return true;
        return userId.equals(notification.getUserId());
    }

    private int countUnreadLocal(String userId) {
        synchronized (lock) {
            int count = 0;
            for (Notification n : notificationStore.values()) {
                if (n != null && matchesUser(n, userId) && !n.isRead()) {
                    count++;
                }
            }
            return count;
        }
    }
}
