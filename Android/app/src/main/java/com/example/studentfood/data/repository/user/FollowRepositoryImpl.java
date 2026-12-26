package com.example.studentfood.data.repository.user;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.core.common.AppSchedulers;
import com.example.studentfood.data.remote.datasource.FollowRemoteDataSource;
import com.example.studentfood.domain.model.user.Follow;
import com.example.studentfood.domain.repository.user.FollowRepository;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;

@Singleton
public class FollowRepositoryImpl implements FollowRepository {

    private final FollowRemoteDataSource remoteDataSource;
    private final Map<String, MutableLiveData<Boolean>> followingStateMap = new ConcurrentHashMap<>();

    @Inject
    public FollowRepositoryImpl(FollowRemoteDataSource remoteDataSource) {
        this.remoteDataSource = remoteDataSource;
    }

    @Override
    public Completable follow(Follow follow) {
        if (follow == null || follow.followingId == null) {
            return Completable.complete();
        }
        return remoteDataSource.follow(follow.followingId)
                .doOnComplete(() -> updateFollowingState(follow.followerId, follow.followingId, true))
                .onErrorComplete()
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable unfollow(Follow follow) {
        if (follow == null || follow.followingId == null) {
            return Completable.complete();
        }
        return remoteDataSource.unfollow(follow.followingId)
                .doOnComplete(() -> updateFollowingState(follow.followerId, follow.followingId, false))
                .onErrorComplete()
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public LiveData<Boolean> isFollowing(String followerId, String followingId) {
        String key = followKey(followerId, followingId);
        MutableLiveData<Boolean> result = followingStateMap.computeIfAbsent(key, k -> {
            MutableLiveData<Boolean> data = new MutableLiveData<>();
            data.postValue(false);
            return data;
        });

        if (followingId != null && !followingId.isEmpty()) {
            remoteDataSource.isFollowing(followingId, followerId)
                    .subscribeOn(AppSchedulers.io())
                    .subscribe(
                            remoteState -> result.postValue(Boolean.TRUE.equals(remoteState)),
                            err -> {}
                    );
        }
        return result;
    }

    @Override
    public LiveData<List<Follow>> getFollowingList(String userId) {
        MutableLiveData<List<Follow>> result = new MutableLiveData<>();
        result.postValue(Collections.emptyList());
        if (userId != null && !userId.isEmpty()) {
            remoteDataSource.getFollowing(userId)
                    .subscribeOn(AppSchedulers.io())
                    .subscribe(
                            list -> result.postValue(list != null ? list : Collections.emptyList()),
                            throwable -> {}
                    );
        }
        return result;
    }

    @Override
    public LiveData<List<Follow>> getFollowersList(String userId) {
        MutableLiveData<List<Follow>> result = new MutableLiveData<>();
        result.postValue(Collections.emptyList());
        if (userId != null && !userId.isEmpty()) {
            remoteDataSource.getFollowers(userId)
                    .subscribeOn(AppSchedulers.io())
                    .subscribe(
                            list -> result.postValue(list != null ? list : Collections.emptyList()),
                            throwable -> {}
                    );
        }
        return result;
    }

    @Override
    public LiveData<Integer> getFollowingCount(String userId) {
        MutableLiveData<Integer> result = new MutableLiveData<>();
        result.postValue(0);
        if (userId != null && !userId.isEmpty()) {
            remoteDataSource.getFollowCounts(userId)
                    .subscribeOn(AppSchedulers.io())
                    .subscribe(map -> {
                        Object count = map.get("followingCount");
                        if (count instanceof Number) {
                            result.postValue(((Number) count).intValue());
                        }
                    }, err -> {});
        }
        return result;
    }

    @Override
    public LiveData<Integer> getFollowersCount(String userId) {
        MutableLiveData<Integer> result = new MutableLiveData<>();
        result.postValue(0);
        if (userId != null && !userId.isEmpty()) {
            remoteDataSource.getFollowCounts(userId)
                    .subscribeOn(AppSchedulers.io())
                    .subscribe(map -> {
                        Object count = map.get("followerCount") != null ? map.get("followerCount") : map.get("followersCount");
                        if (count instanceof Number) {
                            result.postValue(((Number) count).intValue());
                        }
                    }, err -> {});
        }
        return result;
    }

    private void updateFollowingState(String followerId, String followingId, boolean isFollowing) {
        if (followerId == null || followingId == null) return;
        MutableLiveData<Boolean> liveData = followingStateMap.get(followKey(followerId, followingId));
        if (liveData != null) {
            liveData.postValue(isFollowing);
        }
    }

    private String followKey(String followerId, String followingId) {
        return (followerId != null ? followerId : "") + "_" + (followingId != null ? followingId : "");
    }
}
