package com.pandafood.service;

import com.pandafood.entity.*;
import com.pandafood.repository.*;
import com.pandafood.common.PageResponse;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.dto.user.UpdateUserRequest;
import com.pandafood.dto.user.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UniversityRepository universityRepository;

    @Transactional(readOnly = true)
    public UserResponse getUserById(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllUsers(Pageable pageable) {
        return PageResponse.of(userRepository.findAll(pageable).map(this::toUserResponse));
    }

    @Transactional
    public UserResponse updateUser(String userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getUsername() != null) {
            String newUsername = request.getUsername().trim();
            if (!newUsername.isEmpty() && !newUsername.equals(user.getUsername())) {
                if (newUsername.length() < 3 || newUsername.length() > 30
                        || !newUsername.matches("^[a-zA-Z0-9_.]+$")) {
                    throw new AppException(ErrorCode.VALIDATION_ERROR,
                            "Tên tài khoản phải từ 3 đến 30 ký tự và chỉ chứa chữ cái, số, dấu chấm hoặc gạch dưới.");
                }
                boolean takenByOther = userRepository.findByUsername(newUsername)
                        .map(existing -> !existing.getUserId().equals(userId))
                        .orElse(false);
                if (takenByOther) {
                    throw new AppException(ErrorCode.USERNAME_ALREADY_EXISTS);
                }
                user.setUsername(newUsername);
            }
        }
        if (request.getAvatarUrl() != null) user.setAvatarUrl(request.getAvatarUrl());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getGender() != null) user.setGender(request.getGender());
        if (request.getBirthDate() != null) user.setBirthDate(request.getBirthDate());
        if (request.getUniversityId() != null) {
            String uId = request.getUniversityId().trim();
            if (!uId.isEmpty()) {
                University uni = universityRepository.findById(uId)
                        .orElseGet(() -> universityRepository.findAll().stream()
                                .filter(u -> uId.equalsIgnoreCase(u.getShortName()))
                                .findFirst().orElse(null));
                user.setUniversity(uni);
            } else {
                user.setUniversity(null);
            }
        }

        return toUserResponse(userRepository.save(user));
    }

    private UserResponse toUserResponse(User user) {
        Integer points = user.getStudentProfile() != null ? user.getStudentProfile().getRewardPoints() : 0;
        Integer reviews = user.getStudentProfile() != null ? user.getStudentProfile().getTotalReviews() : 0;
        String badge = (user.getStudentProfile() != null && user.getStudentProfile().getReviewerBadge() != null)
                ? user.getStudentProfile().getReviewerBadge()
                : StudentProfile.resolveBadge(points != null ? points : 0, reviews != null ? reviews : 0);
        String uniId = user.getUniversity() != null ? user.getUniversity().getId() : null;
        String uniName = user.getUniversity() != null ? user.getUniversity().getName() : null;
        String uniShortName = user.getUniversity() != null ? user.getUniversity().getShortName() : null;

        return UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .bio(user.getBio())
                .gender(user.getGender())
                .birthDate(user.getBirthDate())
                .role(user.getRole())
                .status(user.getStatus())
                .universityId(uniId)
                .universityName(uniName)
                .universityShortName(uniShortName)
                .rewardPoints(points)
                .totalReviews(reviews)
                .reviewerBadge(badge)
                .createdAt(user.getCreatedAt())
                .build();
    }
}
