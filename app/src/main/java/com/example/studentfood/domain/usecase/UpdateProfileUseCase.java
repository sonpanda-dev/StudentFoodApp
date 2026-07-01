package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.Location;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.domain.repository.UserRepository;

public class UpdateProfileUseCase {

    private final UserRepository userRepository;

    public UpdateProfileUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Result execute(User currentUser, String fullName, String email, String phone, String address, String avatarUri) {
        if (currentUser == null || currentUser.getUserId() == null || currentUser.getUserId().trim().isEmpty()) {
            return Result.error("Ban can dang nhap de cap nhat ho so");
        }

        User updatedUser = userRepository.getById(currentUser.getUserId());
        if (updatedUser == null) {
            return Result.error("Khong tim thay thong tin nguoi dung");
        }

        updatedUser.setFullName(fullName);
        updatedUser.setEmail(email);
        updatedUser.setPhoneNumber(phone);

        Location location = updatedUser.getLocation() != null
                ? updatedUser.getLocation()
                : currentUser.getLocation();
        if (address != null && !address.trim().isEmpty()) {
            if (location == null) {
                location = new Location();
                location.setLocationId(updatedUser.getLocationId());
            }
            location.setAddress(address.trim());
        }

        boolean success = userRepository.updateProfile(updatedUser, location, avatarUri);
        if (!success) {
            return Result.error("Khong the cap nhat ho so, vui long thu lai");
        }

        return Result.success(updatedUser);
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
            return new Result(true, user, "Cap nhat thanh cong");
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
