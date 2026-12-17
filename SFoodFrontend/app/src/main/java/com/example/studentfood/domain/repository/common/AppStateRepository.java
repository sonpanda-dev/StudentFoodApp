package com.example.studentfood.domain.repository.common;

public interface AppStateRepository {
    void saveAuthToken(String token);
    String getAuthToken();

    void saveRefreshToken(String token);
    String getRefreshToken();

    void setLoggedIn(boolean isLoggedIn);
    boolean isLoggedIn();

    void clearSession();

    void clearAuthSessionKeepRefreshToken();
}