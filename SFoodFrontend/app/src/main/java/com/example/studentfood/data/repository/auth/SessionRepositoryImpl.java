package com.example.studentfood.data.repository.auth;

import com.example.studentfood.data.local.UserLocalDataSource;
import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.repository.auth.SessionRepository;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * SessionRepositoryImpl - Triển khai của SessionRepository.
 * Dùng UserLocalDataSource để quản lý dữ liệu phiên làm việc.
 */
@Singleton
public class SessionRepositoryImpl implements SessionRepository {

    private final UserLocalDataSource userLocalDataSource;

    @Inject
    public SessionRepositoryImpl(UserLocalDataSource userLocalDataSource) {
        this.userLocalDataSource = userLocalDataSource;
    }

    @Override
    public boolean isFirstTime() {
        return userLocalDataSource.isFirstTimeLaunch();
    }

    @Override
    public boolean isLoggedIn() {
        return userLocalDataSource.isLoggedIn();
    }

    @Override
    public User getCurrentUser() {
        return userLocalDataSource.getUserSession();
    }

    @Override
    public void saveLogin(User user) {
        userLocalDataSource.saveUserSession(user);
    }

    @Override
    public void logout() {
        userLocalDataSource.clearSession();
    }

    @Override
    public void completeOnboarding() {
        userLocalDataSource.setFirstTimeLaunch(false);
    }
}
