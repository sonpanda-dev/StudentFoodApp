package com.example.studentfood.domain.usecase.user;

import com.example.studentfood.domain.model.user.University;
import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.repository.common.UniversityRepository;
import com.example.studentfood.domain.usecase.base.UseCase;

import javax.inject.Inject;

import io.reactivex.rxjava3.core.Single;

public class SelectUniversityUseCase extends UseCase<SelectUniversityUseCase.Params, User> {
    
    private final UniversityRepository universityRepository;

    @Inject
    public SelectUniversityUseCase(UniversityRepository universityRepository) {
        this.universityRepository = universityRepository;
    }

    @Override
    public Single<User> execute(Params params) {
        if (params.universityId == null || params.universityId.trim().isEmpty()) {
            return Single.error(new IllegalArgumentException("Mã trường đại học không hợp lệ"));
        }
        return universityRepository.getUniversityById(params.universityId.trim())
                .onErrorResumeNext(err -> universityRepository.getUniversityByShortName(params.universityId.trim()))
                .map(university -> {
                    // Cập nhật user với thông tin trường
                    User updatedUser = params.user;
                    updatedUser.setUniversityId(university.id);
                    updatedUser.universityName = university.name;
                    updatedUser.universityShortName = university.shortName;
                    // Không gán logo trường làm avatar - user tự chọn avatar
                    updatedUser.setUniversitySelected(true);

                    // Đồng bộ sang StudentProfile
                    if (updatedUser.role == User.Role.STUDENT) {
                        updatedUser.requireStudentProfile().university = university.name;
                    }

                    return updatedUser;
                });
    }

    public static class Params {
        public final User user;
        public final String universityId;

        public Params(User user, String universityId) {
            this.user = user;
            this.universityId = universityId;
        }

        public static Params forUser(User user, String universityId) {
            return new Params(user, universityId);
        }
    }
}
