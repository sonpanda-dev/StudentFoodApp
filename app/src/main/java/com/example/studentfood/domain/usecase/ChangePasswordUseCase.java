package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.repository.UserRepository;

public class ChangePasswordUseCase {

    private final UserRepository userRepository;

    public ChangePasswordUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Result execute(String userId, String currentPassword, String newPassword, String confirmPassword) {
        if (userId == null || userId.trim().isEmpty()) {
            return Result.error("Ban can dang nhap de doi mat khau");
        }

        if (isBlank(currentPassword) || isBlank(newPassword) || isBlank(confirmPassword)) {
            return Result.error("Vui long nhap day du thong tin");
        }

        if (newPassword.length() < 6) {
            return Result.error("Mat khau moi phai co it nhat 6 ky tu");
        }

        if (!newPassword.equals(confirmPassword)) {
            return Result.error("Mat khau xac nhan khong khop");
        }

        if (!userRepository.verifyPassword(userId, currentPassword)) {
            return Result.error("Mat khau hien tai khong dung");
        }

        boolean updated = userRepository.updatePassword(userId, newPassword);
        if (!updated) {
            return Result.error("Khong the doi mat khau, vui long thu lai");
        }

        return Result.success("Doi mat khau thanh cong");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static class Result {
        private final boolean success;
        private final String message;

        private Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static Result success(String message) {
            return new Result(true, message);
        }

        public static Result error(String message) {
            return new Result(false, message);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }
}
