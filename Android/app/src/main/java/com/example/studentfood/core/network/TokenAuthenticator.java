package com.example.studentfood.core.network;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.studentfood.domain.repository.common.AppStateRepository;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import javax.inject.Inject;
import javax.inject.Singleton;

import okhttp3.Authenticator;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.Route;

/**
 * Tự động gọi POST /api/v1/auth/refresh-token khi Access Token hết hạn (401)
 * và lưu cặp Access/Refresh Token mới cho request retry.
 */
@Singleton
public class TokenAuthenticator implements Authenticator {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final dagger.Lazy<AppStateRepository> appStateRepositoryProvider;
    private final OkHttpClient refreshClient;

    @Inject
    public TokenAuthenticator(dagger.Lazy<AppStateRepository> appStateRepositoryProvider) {
        this.appStateRepositoryProvider = appStateRepositoryProvider;
        this.refreshClient = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    @Nullable
    @Override
    public Request authenticate(@Nullable Route route, @NonNull Response response) throws IOException {
        String path = response.request().url().encodedPath();
        if (path.contains("/auth/login") || path.contains("/auth/register")
                || path.contains("/auth/refresh-token") || responseCount(response) >= 2) {
            return null;
        }

        AppStateRepository appState = appStateRepositoryProvider.get();
        if (appState == null || !appState.isLoggedIn()) return null;

        String currentRefreshToken = appState.getRefreshToken();
        if (currentRefreshToken == null || currentRefreshToken.trim().isEmpty()) {
            appState.clearSession();
            return null;
        }

        synchronized (this) {
            String latestAccess = appState.getAuthToken();
            String failedAuth = response.request().header("Authorization");
            if (latestAccess != null && !latestAccess.isEmpty()
                    && failedAuth != null && !failedAuth.equals("Bearer " + latestAccess)) {
                return response.request().newBuilder()
                        .header("Authorization", "Bearer " + latestAccess)
                        .build();
            }

            HttpUrl refreshUrl = response.request().url().newBuilder()
                    .encodedPath("/api/v1/auth/refresh-token")
                    .query(null)
                    .build();

            JsonObject payload = new JsonObject();
            payload.addProperty("refreshToken", currentRefreshToken.trim());

            Request refreshReq = new Request.Builder()
                    .url(refreshUrl)
                    .post(RequestBody.create(payload.toString(), JSON))
                    .header("Accept", "application/json")
                    .build();

            try (Response refreshRes = refreshClient.newCall(refreshReq).execute()) {
                if (!refreshRes.isSuccessful() || refreshRes.body() == null) {
                    appState.clearSession();
                    return null;
                }
                String bodyStr = refreshRes.body().string();
                JsonObject root = JsonParser.parseString(bodyStr).getAsJsonObject();
                if (!root.has("data") || !root.get("data").isJsonObject()) {
                    appState.clearSession();
                    return null;
                }
                JsonObject data = root.getAsJsonObject("data");
                String newAccess = data.has("accessToken") && !data.get("accessToken").isJsonNull()
                        ? data.get("accessToken").getAsString() : null;
                String newRefresh = data.has("refreshToken") && !data.get("refreshToken").isJsonNull()
                        ? data.get("refreshToken").getAsString() : null;

                if (newAccess == null || newAccess.trim().isEmpty()) {
                    appState.clearSession();
                    return null;
                }

                appState.saveAuthToken(newAccess.trim());
                if (newRefresh != null && !newRefresh.trim().isEmpty()) {
                    appState.saveRefreshToken(newRefresh.trim());
                }
                appState.setLoggedIn(true);

                return response.request().newBuilder()
                        .header("Authorization", "Bearer " + newAccess.trim())
                        .build();
            } catch (Exception e) {
                appState.clearSession();
                return null;
            }
        }
    }

    private int responseCount(Response response) {
        int result = 1;
        while ((response = response.priorResponse()) != null) {
            result++;
        }
        return result;
    }
}
