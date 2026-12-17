package com.example.studentfood.domain.usecase.user;

import javax.inject.Inject;

import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.repository.user.UserRepository;

import io.reactivex.rxjava3.core.Single;

public class UpdateProfileUseCase {

    private final UserRepository userRepository;

    @Inject
    public UpdateProfileUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Single<Result> execute(User user) {
        if (user == null || user.userId == null || user.userId.trim().isEmpty()) {
            return Single.just(Result.error("Bạn cần đăng nhập để cập nhật hồ sơ"));
        }

        return userRepository.updateProfile(user)
                .flatMap(success -> {
                    if (!Boolean.TRUE.equals(success)) {
                        return Single.just(Result.error("Không thể cập nhật hồ sơ, vui lòng thử lại"));
                    }
                    return userRepository.getFullUserProfile(user.userId)
                            .map(finalUser -> {
                                userRepository.saveUserSession(finalUser);
                                return Result.success(finalUser);
                            })
                            .onErrorReturn(err -> {
                                userRepository.saveUserSession(user);
                                return Result.success(user);
                            });
                })
                .onErrorReturn(throwable -> Result.error("Không tìm thấy thông tin người dùng hoặc lỗi hệ thống: " + throwable.getMessage()));
    }

    public Single<Result> execute(String userId, String fullName, String avatarUri, String bio, String gender, long birthDate, String university, String businessLicense) {
        return execute(userId, fullName, null, avatarUri, bio, gender, birthDate, university, businessLicense);
    }

    public Single<Result> execute(String userId, String fullName, String username, String avatarUri, String bio, String gender, long birthDate, String university, String businessLicense) {
        if (userId == null || userId.trim().isEmpty()) {
            return Single.just(Result.error("Bạn cần đăng nhập để cập nhật hồ sơ"));
        }

        return userRepository.getFullUserProfile(userId)
                .flatMap(user -> {
                    // Only update editable fields
                    user.fullName = fullName;
                    if (username != null && !username.trim().isEmpty()) {
                        user.username = username.trim();
                    }
                    user.bio = bio;
                    user.gender = gender;
                    user.birthDate = birthDate;

                    if (user.role == User.Role.STUDENT) {
                        if (university != null && !university.trim().isEmpty() && !"Chưa cập nhật trường".equals(university.trim())) {
                            user.requireStudentProfile().university = university;
                            if (user.universityName == null || user.universityName.trim().isEmpty()) {
                                user.universityName = university;
                            }
                        }
                    } else if (user.role == User.Role.OWNER) {
                        user.requireOwnerProfile().businessLicense = businessLicense;
                    }
                    
                    // Update avatar if provided
                    if (avatarUri != null && !avatarUri.trim().isEmpty()) {
                        user.avatarUrl = avatarUri;
                    }

                    return execute(user);
                });
    }

    public static class Result {
        private final boolean success;
        private final User user;
        private final String message;

        private Result(boolean success, User user, String message) {
            this.success = success;
            this.user = user;
            this.message = message;
        }

        public static Result success(User user) {
            return new Result(true, user, "Cập nhật thành công");
        }

        public static Result error(String message) {
            return new Result(false, null, message);
        }

        public boolean isSuccess() {
            return success;
        }

        public User getUser() {
            return user;
        }

        public String getMessage() {
            return message;
        }
    }
}
