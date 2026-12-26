package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.mapper.UserBackendMapper;
import com.example.studentfood.data.remote.api.UserApiService;
import com.example.studentfood.domain.model.user.User;

import java.util.HashMap;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class UserRemoteDataSource {

    private final UserApiService userApiService;

    @Inject
    public UserRemoteDataSource(UserApiService userApiService) {
        this.userApiService = userApiService;
    }

    public Single<User> getUser(String userId) {
        return userApiService.getUserById(userId)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return UserBackendMapper.toDomain(res.getData());
                    }
                    throw new Exception("Không tìm thấy thông tin người dùng");
                });
    }

    public Single<User> updateUser(String userId, Map<String, Object> request) {
        return userApiService.updateUser(userId, request)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return UserBackendMapper.toDomain(res.getData());
                    }
                    throw new Exception("Cập nhật thông tin thất bại");
                });
    }

    public Completable saveFcmToken(String userId, String token) {
        Map<String, String> body = new HashMap<>();
        body.put("fcmToken", token != null ? token : "");
        body.put("platform", "ANDROID");
        body.put("deviceName", android.os.Build.MODEL);
        return userApiService.saveFcmToken(userId, body)
                .ignoreElement()
                .onErrorComplete();
    }
}
