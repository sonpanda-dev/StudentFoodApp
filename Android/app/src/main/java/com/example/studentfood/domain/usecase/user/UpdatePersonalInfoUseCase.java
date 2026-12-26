package com.example.studentfood.domain.usecase.user;

import com.example.studentfood.domain.model.user.StudentProfile;
import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.repository.user.UserRepository;

import javax.inject.Inject;

import io.reactivex.rxjava3.core.Single;

public class UpdatePersonalInfoUseCase {

    private final UserRepository userRepository;

    @Inject
    public UpdatePersonalInfoUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Cập nhật thông tin người dùng bất đồng bộ, trả về Single<Result>.
     */
    public Single<Result> execute(
            String userId,
            String fullName,
            String email,
            String gender,
            long birthDate,
            String university
    ) {
        if (userId == null || userId.trim().isEmpty()) {
            return Single.just(Result.error("Bạn cần đăng nhập để cập nhật thông tin"));
        }

        return userRepository.getFullUserProfile(userId)
                .flatMap(currentUser -> {
                    // Cập nhật thông tin cá nhân
                    if (fullName != null && !fullName.trim().isEmpty()) {
                        currentUser.fullName = fullName.trim();
                    }
                    if (email != null && !email.trim().isEmpty()) {
                        currentUser.email = email.trim();
                    }
                    currentUser.gender = gender;
                    currentUser.birthDate = birthDate;

                    // Cập nhật trường học nếu là STUDENT
                    if (currentUser.role == User.Role.STUDENT && university != null) {
                        StudentProfile profile = currentUser.requireStudentProfile();
                        profile.university = university.trim();
                    }

                    // Đồng bộ cả Local (Room) và Remote (Firestore)
                    return userRepository.updateProfile(currentUser)
                            .flatMap(success -> {
                                if (success) {
                                    // Lưu lại session mới nhất vào SharedPreferences
                                    userRepository.saveUserSession(currentUser);
                                    return Single.just(Result.success(currentUser));
                                } else {
                                    return Single.just(Result.error("Không thể lưu thông tin, vui lòng thử lại"));
                                }
                            });
                })
                .onErrorReturn(throwable ->
                        Result.error("Lỗi cập nhật: " + throwable.getMessage())
                );
    }

    // ============================================================
    // WRAPPER RESULT
    // ============================================================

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
            return new Result(true, user, "Cập nhật thông tin thành công");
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