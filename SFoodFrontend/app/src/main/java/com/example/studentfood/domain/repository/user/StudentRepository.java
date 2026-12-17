package com.example.studentfood.domain.repository.user;

import com.example.studentfood.domain.model.user.StudentProfile;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface StudentRepository {

    // ============================================================
    // DỮ LIỆU ĐẶC THÙ STUDENT (STUDENT SPECIFIC FEATURES)
    // ============================================================

    /**
     * Lấy thông tin Profile Sinh viên theo userId
     */
    Single<StudentProfile> getStudentProfile(String userId);

    /**
     * Lấy danh sách Bảng xếp hạng điểm thưởng (Leaderboard)
     */
    Single<List<StudentProfile>> getLeaderboard(int limit);

    /**
     * Tìm kiếm danh sách sinh viên theo Trường Đại Học
     */
    Single<List<StudentProfile>> getByUniversity(String university);

    // ============================================================
    // QUẢN LÝ ĐIỂM THƯỞNG (REWARD POINTS SYSTEM)
    // ============================================================

    Completable addPoints(String userId, int points);

    Completable subtractPoints(String userId, int points);

    Completable updatePoints(String userId, int points);

    // ============================================================
    // CẬP NHẬT THÔNG TIN HỌC TẬP
    // ============================================================

    Completable updateUniversity(String userId, String university);

    Completable updateProfile(StudentProfile studentProfile);
}