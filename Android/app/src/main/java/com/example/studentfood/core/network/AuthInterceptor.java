package com.example.studentfood.core.network;

import androidx.annotation.NonNull;

import com.example.studentfood.domain.repository.common.AppStateRepository;

import java.io.IOException;

import javax.inject.Inject;
import javax.inject.Singleton;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

@Singleton
public class AuthInterceptor implements Interceptor {

    private final dagger.Lazy<AppStateRepository> appStateRepositoryProvider;

    @Inject
    public AuthInterceptor(dagger.Lazy<AppStateRepository> appStateRepositoryProvider) {
        this.appStateRepositoryProvider = appStateRepositoryProvider;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request original = chain.request();
        Request.Builder requestBuilder = original.newBuilder();

        requestBuilder.header("Accept", "application/json");

        String path = original.url().encodedPath();
        boolean isPublicAuth = path.contains("/auth/login")
                || path.contains("/auth/register")
                || path.contains("/auth/google")
                || path.contains("/auth/check-email")
                || path.contains("/auth/refresh-token")
                || path.contains("/auth/forgot-password")
                || path.contains("/auth/reset-password")
                || path.contains("/auth/verify-otp")
                || path.contains("/auth/send-otp");

        AppStateRepository appState = appStateRepositoryProvider.get();
        if (appState != null && !isPublicAuth) {
            String token = appState.getAuthToken();
            if (token != null && !token.trim().isEmpty()) {
                requestBuilder.header("Authorization", "Bearer " + token.trim());
            }
        }

        return chain.proceed(requestBuilder.build());
    }
}
