package com.example.studentfood.domain.repository;

import com.example.studentfood.domain.model.Location;
import com.example.studentfood.domain.model.User;

public interface UserRepository {
    User getById(String userId);

    boolean updateProfile(User user, Location location, String avatarUri);

    boolean verifyPassword(String userId, String password);

    boolean updatePassword(String userId, String newPassword);
}
