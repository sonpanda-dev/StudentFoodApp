package com.example.studentfood.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.studentfood.data.local.entity.FollowEntity;

import java.util.List;

@Dao
public interface FollowDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void follow(FollowEntity follow);

    @Delete
    void unfollow(FollowEntity follow);

    @Query("SELECT EXISTS(SELECT 1 FROM follows WHERE followerId = :followerId AND followingId = :followingId)")
    LiveData<Boolean> isFollowing(String followerId, String followingId);

    // Lấy danh sách những người mình đang theo dõi (Following)
    @Query("SELECT * FROM follows WHERE followerId = :userId ORDER BY createdAt DESC")
    LiveData<List<FollowEntity>> getFollowingList(String userId);

    // Lấy danh sách những người đang theo dõi mình (Followers)
    @Query("SELECT * FROM follows WHERE followingId = :userId ORDER BY createdAt DESC")
    LiveData<List<FollowEntity>> getFollowersList(String userId);

    @Query("SELECT COUNT(*) FROM follows WHERE followerId = :userId")
    LiveData<Integer> getFollowingCount(String userId);

    @Query("SELECT COUNT(*) FROM follows WHERE followingId = :userId")
    LiveData<Integer> getFollowersCount(String userId);
}
