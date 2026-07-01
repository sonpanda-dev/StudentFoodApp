package com.example.studentfood.presentation.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.local.dao.NotificationDao;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.repository.NotificationRepositoryImpl;
import com.example.studentfood.domain.model.Notification;
import com.example.studentfood.domain.repository.NotificationRepository;
import com.example.studentfood.domain.usecase.DeleteNotificationUseCase;
import com.example.studentfood.domain.usecase.GetNotificationsUseCase;
import com.example.studentfood.domain.usecase.MarkNotificationAsReadUseCase;
import com.example.studentfood.domain.usecase.SeedSampleNotificationsUseCase;

import java.util.List;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class NotificationViewModel extends AndroidViewModel {

    private final GetNotificationsUseCase getNotificationsUseCase;
    private final MarkNotificationAsReadUseCase markNotificationAsReadUseCase;
    private final DeleteNotificationUseCase deleteNotificationUseCase;
    private final SeedSampleNotificationsUseCase seedSampleNotificationsUseCase;
    private final CompositeDisposable disposables = new CompositeDisposable();

    private String currentUserId;

    private final MutableLiveData<List<Notification>> notifications = new MutableLiveData<>();
    private final MutableLiveData<Integer> unreadCount = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public NotificationViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        NotificationDao notificationDao = database.notificationDao();
        NotificationRepository notificationRepository = new NotificationRepositoryImpl(notificationDao);

        this.getNotificationsUseCase = new GetNotificationsUseCase(notificationRepository);
        this.markNotificationAsReadUseCase = new MarkNotificationAsReadUseCase(notificationRepository);
        this.deleteNotificationUseCase = new DeleteNotificationUseCase(notificationRepository);
        this.seedSampleNotificationsUseCase = new SeedSampleNotificationsUseCase(notificationRepository);
    }

    public void init(String userId) {
        this.currentUserId = userId;
        isLoading.setValue(true);
        disposables.add(
                seedSampleNotificationsUseCase.execute(userId)
                        .andThen(getNotificationsUseCase.execute(userId))
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                result -> {
                                    notifications.setValue(result);
                                    isLoading.setValue(false);
                                },
                                error -> {
                                    errorMessage.setValue("Không thể tải thông báo");
                                    isLoading.setValue(false);
                                }
                        )
        );
    }

    public void refresh() {
        if (currentUserId == null || currentUserId.isEmpty()) return;
        loadNotifications(currentUserId);
    }

    public void loadNotifications(String userId) {
        this.currentUserId = userId;
        isLoading.setValue(true);
        disposables.add(
                getNotificationsUseCase.execute(userId)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                result -> {
                                    notifications.setValue(result);
                                    isLoading.setValue(false);
                                },
                                error -> {
                                    errorMessage.setValue("Không thể tải thông báo");
                                    isLoading.setValue(false);
                                }
                        )
        );
    }

    public void loadUnreadCount(String userId) {
        disposables.add(
                getNotificationsUseCase.getUnreadCount(userId)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                unreadCount::setValue,
                                error -> {}
                        )
        );
    }

    public void markAsRead(String notificationId) {
        disposables.add(
                markNotificationAsReadUseCase.execute(notificationId)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                () -> refresh(),
                                error -> errorMessage.setValue("Không thể cập nhật trạng thái đọc")
                        )
        );
    }

    public void deleteNotification(String notificationId) {
        disposables.add(
                deleteNotificationUseCase.execute(notificationId)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                this::refresh,
                                error -> errorMessage.setValue("Không thể xóa thông báo")
                        )
        );
    }

    public LiveData<List<Notification>> getNotifications() {
        return notifications;
    }

    public LiveData<Integer> getUnreadCount() {
        return unreadCount;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        disposables.clear();
    }
}
