package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.CommunityGroupEntity;

import java.util.List;

@Dao
public interface CommunityGroupDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(CommunityGroupEntity group);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<CommunityGroupEntity> groups);

    @Query("SELECT * FROM community_groups WHERE groupId = :groupId LIMIT 1")
    CommunityGroupEntity getById(String groupId);

    @Query("SELECT * FROM community_groups WHERE isActive = 1 ORDER BY groupName ASC")
    List<CommunityGroupEntity> getAllActive();

    @Query("SELECT * FROM community_groups WHERE groupName LIKE '%' || :query || '%' AND isActive = 1")
    List<CommunityGroupEntity> searchGroups(String query);

    @Query("SELECT * FROM community_groups WHERE category = :category AND isActive = 1")
    List<CommunityGroupEntity> getByCategory(String category);

    @Update
    void update(CommunityGroupEntity group);

    @Query("DELETE FROM community_groups WHERE groupId = :groupId")
    void deleteById(String groupId);

    @Query("UPDATE community_groups SET memberCount = :count WHERE groupId = :groupId")
    void updateMemberCount(String groupId, int count);

    @Query("UPDATE community_groups SET postCount = :count WHERE groupId = :groupId")
    void updatePostCount(String groupId, int count);
}
