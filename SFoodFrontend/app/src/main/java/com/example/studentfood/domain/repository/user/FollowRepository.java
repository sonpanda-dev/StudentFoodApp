package com.example.studentfood.domain.repository.user;

import androidx.lifecycle.LiveData;

import com.example.studentfood.domain.model.user.Follow;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;

public interface FollowRepository {
    Completable follow(Follow follow);
    Completable unfollow(Follow follow);
    LiveData<Boolean> isFollowing(String followerId, String followingId);
    LiveData<List<Follow>> getFollowingList(String userId);
    LiveData<List<Follow>> getFollowersList(String userId);
    LiveData<Integer> getFollowingCount(String userId);
    LiveData<Integer> getFollowersCount(String userId);
}
