package com.example.studentfood.data.remote.fcm;

import androidx.annotation.Nullable;

import com.example.studentfood.data.remote.datasource.UserRemoteDataSource;
import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.repository.user.UserRepository;
import com.google.firebase.messaging.FirebaseMessaging;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.schedulers.Schedulers;

/**
 * Quản lý FCM token của thiết bị và đồng bộ lên Spring Boot Backend.
 */
@Singleton
public class FcmTokenManager {

    private final UserRepository userRepository;
    private final UserRemoteDataSource userRemoteDataSource;

    @Inject
    public FcmTokenManager(UserRepository userRepository, UserRemoteDataSource userRemoteDataSource) {
        this.userRepository = userRepository;
        this.userRemoteDataSource = userRemoteDataSource;
    }

    public void syncCurrentToken() {
        FirebaseMessaging.getInstance().getToken().addOnSuccessListener(this::saveToken);
    }

    public void saveToken(@Nullable String token) {
        String userId = currentUserId();
        if (userId == null || token == null || token.isEmpty()) return;

        userRemoteDataSource.saveFcmToken(userId, token)
                .subscribeOn(Schedulers.io())
                .subscribe(() -> {}, e -> {});
    }

    public void removeCurrentToken() {
        String userId = currentUserId();
        if (userId == null) return;
        userRemoteDataSource.saveFcmToken(userId, "")
                .subscribeOn(Schedulers.io())
                .subscribe(() -> {}, e -> {});
    }

    @Nullable
    private String currentUserId() {
        User u = userRepository.getCurrentUser();
        return u != null ? u.userId : null;
    }
}
