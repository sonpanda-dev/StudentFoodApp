package com.example.studentfood.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.example.studentfood.data.local.dao.FollowDao;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.FollowEntity;
import com.example.studentfood.data.local.mapper.FollowMapper;
import com.example.studentfood.domain.model.Follow;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FollowRepository {

    private final FollowDao followDao;
    private final ExecutorService executorService;

    public FollowRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        followDao = db.followDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    public void follow(Follow follow) {
        executorService.execute(() -> followDao.follow(FollowMapper.toEntity(follow)));
    }

    public void unfollow(Follow follow) {
        executorService.execute(() -> followDao.unfollow(FollowMapper.toEntity(follow)));
    }

    public LiveData<Boolean> isFollowing(String followerId, String followingId) {
        return followDao.isFollowing(followerId, followingId);
    }

    public LiveData<List<Follow>> getFollowingList(String userId) {
        return Transformations.map(followDao.getFollowingList(userId), FollowMapper::toDomainList);
    }

    public LiveData<List<Follow>> getFollowersList(String userId) {
        return Transformations.map(followDao.getFollowersList(userId), FollowMapper::toDomainList);
    }

    public LiveData<Integer> getFollowingCount(String userId) {
        return followDao.getFollowingCount(userId);
    }

    public LiveData<Integer> getFollowersCount(String userId) {
        return followDao.getFollowersCount(userId);
    }
}
