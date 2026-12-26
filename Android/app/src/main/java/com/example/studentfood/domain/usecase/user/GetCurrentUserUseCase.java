package com.example.studentfood.domain.usecase.user;

import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.repository.auth.AuthRepository;
import com.example.studentfood.domain.usecase.base.UseCase;

import javax.inject.Inject;

import io.reactivex.rxjava3.core.Single;

public class GetCurrentUserUseCase extends UseCase<GetCurrentUserUseCase.Params, User> {
    private final AuthRepository authRepository;

    @Inject
    public GetCurrentUserUseCase(AuthRepository repository) {
        this.authRepository = repository;
    }

    @Override
    public Single<User> execute(Params params) {
        return authRepository.getCurrentUser(params.forceRefresh);
    }

    public static class Params {
        public final boolean forceRefresh;

        public Params(boolean forceRefresh) {
            this.forceRefresh = forceRefresh;
        }

        public static Params refresh() {
            return new Params(true);
        }

        public static Params cache() {
            return new Params(false);
        }
    }
}