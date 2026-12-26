package com.example.studentfood.data.repository.user;

import com.example.studentfood.core.common.AppSchedulers;
import com.example.studentfood.data.remote.datasource.OwnerRemoteDataSource;
import com.example.studentfood.domain.model.user.OwnerProfile;
import com.example.studentfood.domain.repository.user.OwnerRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class OwnerRepositoryImpl implements OwnerRepository {

    private final OwnerRemoteDataSource ownerRemoteDataSource;
    private final Map<String, OwnerProfile> ownerCache = new ConcurrentHashMap<>();

    @Inject
    public OwnerRepositoryImpl(OwnerRemoteDataSource ownerRemoteDataSource) {
        this.ownerRemoteDataSource = ownerRemoteDataSource;
    }

    @Override
    public Completable insert(OwnerProfile ownerProfile) {
        return Completable.fromAction(() -> {
            if (ownerProfile != null && ownerProfile.userId != null) {
                ownerCache.put(ownerProfile.userId, ownerProfile);
            }
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<OwnerProfile> getById(String userId) {
        return ownerRemoteDataSource.getOwnerProfile()
                .map(map -> {
                    OwnerProfile p = new OwnerProfile();
                    p.userId = userId;
                    if (map.get("businessLicense") != null) {
                        p.businessLicense = String.valueOf(map.get("businessLicense"));
                    }
                    if (map.get("placeId") != null) {
                        p.setPlaceId(String.valueOf(map.get("placeId")));
                    }
                    if (map.get("isVerified") != null) {
                        p.setVerified(Boolean.TRUE.equals(map.get("isVerified")));
                    }
                    if (userId != null) {
                        ownerCache.put(userId, p);
                    }
                    return p;
                })
                .onErrorResumeNext(err -> {
                    OwnerProfile cached = userId != null ? ownerCache.get(userId) : null;
                    if (cached != null) {
                        return Single.just(cached);
                    }
                    return Single.error(err);
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<OwnerProfile>> getAll() {
        return Single.fromCallable(() -> (List<OwnerProfile>) new ArrayList<>(ownerCache.values()))
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<OwnerProfile>> getVerifiedOwners() {
        return Single.fromCallable(() -> {
            List<OwnerProfile> result = new ArrayList<>();
            for (OwnerProfile profile : ownerCache.values()) {
                if (profile != null && profile.isVerified()) {
                    result.add(profile);
                }
            }
            return result;
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<Boolean> exists(String userId) {
        if (userId != null && ownerCache.containsKey(userId)) {
            return Single.just(true);
        }
        return ownerRemoteDataSource.getOwnerProfile()
                .map(map -> map != null && !map.isEmpty())
                .onErrorReturnItem(false)
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<Integer> countOwners() {
        return Single.fromCallable(ownerCache::size)
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable update(OwnerProfile ownerProfile) {
        if (ownerProfile == null) {
            return Completable.complete();
        }
        Map<String, Object> req = new HashMap<>();
        if (ownerProfile.businessLicense != null) {
            req.put("businessLicense", ownerProfile.businessLicense);
        }
        if (ownerProfile.getPlaceId() != null) {
            req.put("placeId", ownerProfile.getPlaceId());
        }
        return ownerRemoteDataSource.updateOwnerProfile(req)
                .doOnSuccess(ignored -> {
                    if (ownerProfile.userId != null) {
                        ownerCache.put(ownerProfile.userId, ownerProfile);
                    }
                })
                .ignoreElement()
                .onErrorComplete()
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable updateVerified(String userId, boolean verified) {
        return Completable.fromAction(() -> {
            if (userId != null) {
                OwnerProfile cached = ownerCache.get(userId);
                if (cached != null) {
                    cached.setVerified(verified);
                }
            }
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable deleteById(String userId) {
        return Completable.fromAction(() -> {
            if (userId != null) {
                ownerCache.remove(userId);
            }
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable deleteAll() {
        return Completable.fromAction(ownerCache::clear)
                .subscribeOn(AppSchedulers.io());
    }
}
