package com.example.studentfood.domain.repository.common;

import com.example.studentfood.domain.model.user.University;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface UniversityRepository {

    /**
     * Lấy danh sách tất cả các trường đại học đang hoạt động
     */
    Single<List<University>> getAllActiveUniversities();

    /**
     * Tìm kiếm trường đại học theo từ khóa
     * @param query từ khóa tìm kiếm
     * @return danh sách trường khớp với từ khóa
     */
    Single<List<University>> searchUniversities(String query);

    /**
     * Lấy thông tin trường theo ID
     */
    Single<University> getUniversityById(String universityId);

    /**
     * Lấy thông tin trường theo shortName (ví dụ: UTC, TLU)
     */
    Single<University> getUniversityByShortName(String shortName);

    /**
     * Tăng bộ đếm username cho một trường và trả về số thứ tự mới
     * Sử dụng transaction để đảm bảo tính nguyên tử
     */
    Single<Integer> incrementUniversityCounter(String universityId, String prefix);

    /**
     * Kiểm tra username đã tồn tại chưa
     */
    Single<Boolean> isUsernameTaken(String username);

    /**
     * Cache danh sách trường vào local storage để tìm kiếm nhanh
     */
    Completable cacheUniversities(List<University> universities);

    /**
     * Lấy danh sách trường từ cache
     */
    Single<List<University>> getCachedUniversities();
}
