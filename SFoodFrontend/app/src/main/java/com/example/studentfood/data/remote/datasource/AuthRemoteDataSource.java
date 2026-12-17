package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.dto.ApiResponse;
import com.example.studentfood.data.remote.api.AuthApiService;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import retrofit2.HttpException;

@Singleton
public class AuthRemoteDataSource {

    private final AuthApiService authApiService;

    @Inject
    public AuthRemoteDataSource(AuthApiService authApiService) {
        this.authApiService = authApiService;
    }

    public Single<Map<String, Object>> login(String email, String password) {
        Map<String, Object> req = new HashMap<>();
        req.put("email", email);
        req.put("password", password);
        req.put("deviceId", "android_app");
        req.put("deviceName", android.os.Build.MODEL);
        return unwrap(authApiService.login(req), "Đăng nhập thất bại");
    }

    public Single<Map<String, Object>> register(String email, String password, String fullName, String username, String role, String verificationToken) {
        Map<String, Object> req = new HashMap<>();
        req.put("email", email);
        req.put("password", password);
        req.put("confirmPassword", password);
        req.put("fullName", fullName);
        req.put("username", username != null ? username : (email.contains("@") ? email.split("@")[0] : "user"));
        req.put("role", role != null ? role : "STUDENT");
        req.put("verificationToken", verificationToken != null ? verificationToken : "verified_dummy_token");

        return unwrap(authApiService.register(req), "Đăng ký thất bại");
    }

    public Single<Map<String, Object>> googleLogin(String idToken) {
        Map<String, Object> req = new HashMap<>();
        req.put("idToken", idToken);
        req.put("role", "STUDENT");
        req.put("deviceId", "android_app");
        req.put("deviceName", android.os.Build.MODEL);

        return unwrap(authApiService.loginGoogle(req), "Đăng nhập Google thất bại");
    }

    public Single<Map<String, Object>> refreshToken(String refreshToken) {
        Map<String, Object> req = new HashMap<>();
        req.put("refreshToken", refreshToken);
        return unwrap(authApiService.refreshToken(req),
                "Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại.");
    }

    public Single<Map<String, Object>> getCurrentUser() {
        return unwrap(authApiService.getCurrentUser(), "Không thể lấy thông tin người dùng");
    }

    public Single<Map<String, Object>> sendOtp(String email) {
        Map<String, Object> req = new HashMap<>();
        req.put("email", email);
        req.put("type", "REGISTER");
        return unwrap(authApiService.sendRegisterOtp(req), "Không thể gửi OTP");
    }

    public Single<Map<String, Object>> verifyOtp(String email, String otp) {
        Map<String, Object> req = new HashMap<>();
        req.put("email", email);
        req.put("otp", otp);
        req.put("type", "REGISTER");
        return unwrap(authApiService.verifyOtp(req), "Xác thực OTP thất bại");
    }

    public Single<Map<String, Object>> forgotPassword(String email) {
        Map<String, Object> req = new HashMap<>();
        req.put("email", email);
        req.put("type", "FORGOT_PASSWORD");
        return unwrap(authApiService.forgotPassword(req),
                "Không thể gửi yêu cầu đặt lại mật khẩu");
    }

    public Completable logout() {
        return logout(null);
    }

    public Completable logout(String refreshToken) {
        Map<String, String> body = (refreshToken != null && !refreshToken.trim().isEmpty())
                ? Collections.singletonMap("refreshToken", refreshToken.trim())
                : Collections.emptyMap();
        return authApiService.logout(body)
                .onErrorComplete();
    }

    private <T> Single<T> unwrap(Single<ApiResponse<T>> call, String fallbackMessage) {
        return call.flatMap(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return Single.just(res.getData());
                    }
                    String err = res != null && res.getMessage() != null && !res.getMessage().trim().isEmpty()
                            ? res.getMessage()
                            : fallbackMessage;
                    return Single.error(new Exception(err));
                })
                .onErrorResumeNext(err -> Single.error(toReadableException(err, fallbackMessage)));
    }

    private Throwable toReadableException(Throwable err, String fallback) {
        if (err instanceof HttpException) {
            HttpException httpEx = (HttpException) err;
            try {
                if (httpEx.response() != null && httpEx.response().errorBody() != null) {
                    String raw = httpEx.response().errorBody().string();
                    JsonObject obj = JsonParser.parseString(raw).getAsJsonObject();
                    if (obj.has("message") && !obj.get("message").isJsonNull()) {
                        String msg = obj.get("message").getAsString();
                        if (msg != null && !msg.trim().isEmpty()) {
                            return new Exception(msg.trim(), err);
                        }
                    }
                }
            } catch (Exception ignored) {}
            return new Exception(fallback + " (HTTP " + httpEx.code() + ")", err);
        }
        if (err instanceof IOException) {
            return new Exception("Không kết nối được tới máy chủ. Kiểm tra Backend/mạng (adb reverse tcp:8888 tcp:8888).", err);
        }
        return err;
    }
}
