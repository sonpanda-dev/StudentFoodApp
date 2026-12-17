package com.example.studentfood.domain.usecase.common;

import com.example.studentfood.domain.repository.auth.SessionRepository;

import javax.inject.Inject;

/**
 * UseCase hoàn thành Onboarding.
 *
 * Nằm ở tầng Domain của Clean Architecture.
 *
 * Nhiệm vụ:
 * - Chứa logic nghiệp vụ liên quan đến việc hoàn thành onboarding.
 * - Gọi Repository để lưu trạng thái người dùng đã xem onboarding.
 *
 * UseCase giúp tách biệt logic nghiệp vụ khỏi ViewModel.
 * ViewModel chỉ cần gọi UseCase.execute() mà không cần biết
 * logic chi tiết bên trong.
 */
public class CompleteOnboardingUseCase {

    /**
     * Repository quản lý Session người dùng.
     *
     * UseCase sẽ gọi Repository để lưu trạng thái
     * người dùng đã hoàn thành onboarding.
     */
    private final SessionRepository sessionRepository;

    /**
     * Constructor.
     *
     * @param sessionRepository Repository quản lý Session.
     */
    @Inject
    public CompleteOnboardingUseCase(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    /**
     * Thực thi UseCase.
     *
     * Hàm này sẽ:
     * 1. Gọi Repository để đánh dấu người dùng đã hoàn thành onboarding.
     * 2. Lần mở app tiếp theo sẽ không hiển thị onboarding nữa.
     */
    public void execute() {
        sessionRepository.completeOnboarding();
    }
}
