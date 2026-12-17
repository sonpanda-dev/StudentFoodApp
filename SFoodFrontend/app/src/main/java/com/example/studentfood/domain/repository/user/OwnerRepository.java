package com.example.studentfood.domain.repository.user;

import com.example.studentfood.domain.model.user.OwnerProfile;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface OwnerRepository {
    Completable insert(OwnerProfile ownerProfile);
    Single<OwnerProfile> getById(String userId);
    Single<List<OwnerProfile>> getAll();
    Single<List<OwnerProfile>> getVerifiedOwners();
    Single<Boolean> exists(String userId);
    Single<Integer> countOwners();
    Completable update(OwnerProfile ownerProfile);
    Completable updateVerified(String userId, boolean verified);
    Completable deleteById(String userId);
    Completable deleteAll();
}
