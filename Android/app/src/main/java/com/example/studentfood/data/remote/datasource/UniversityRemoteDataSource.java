package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.data.mapper.UniversityBackendMapper;
import com.example.studentfood.data.remote.api.UniversityApiService;
import com.example.studentfood.domain.model.user.University;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Single;

@Singleton
public class UniversityRemoteDataSource {

    private final UniversityApiService universityApiService;

    @Inject
    public UniversityRemoteDataSource(UniversityApiService universityApiService) {
        this.universityApiService = universityApiService;
    }

    public Single<List<University>> getAllActiveUniversities() {
        return universityApiService.getUniversities(null, null)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return UniversityBackendMapper.toDomainList(res.getData());
                    }
                    return Collections.<University>emptyList();
                });
    }

    public Single<University> getUniversityById(String id) {
        return universityApiService.getUniversityById(id)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return UniversityBackendMapper.toDomain(res.getData());
                    }
                    throw new Exception("Không tìm thấy trường đại học");
                });
    }

    public Single<Integer> getUniversityMemberCount(String universityId) {
        return universityApiService.getUniversityMemberCount(universityId)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        Map<String, Object> data = res.getData();
                        Integer count = DtoMapUtils.intObj(data, "memberCount");
                        if (count == null) {
                            count = DtoMapUtils.intObj(data, "studentCount");
                        }
                        if (count != null) {
                            return count;
                        }
                    }
                    throw new Exception("Không thể lấy số lượng thành viên trường");
                });
    }
}
