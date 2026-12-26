package com.example.studentfood.data.repository.community;

import com.example.studentfood.core.common.AppSchedulers;
import com.example.studentfood.data.remote.api.FoodBuddyApiService;
import com.example.studentfood.domain.model.community.CommunityGroup;
import com.example.studentfood.domain.repository.community.CommunityGroupRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import io.reactivex.rxjava3.core.Single;

public class CommunityGroupRepositoryImpl implements CommunityGroupRepository {

    private final FoodBuddyApiService foodBuddyApiService;

    @Inject
    public CommunityGroupRepositoryImpl(FoodBuddyApiService foodBuddyApiService) {
        this.foodBuddyApiService = foodBuddyApiService;
    }

    // ========================== WRITE ==========================

    @Override
    public Single<Boolean> insert(CommunityGroup group) {
        Map<String, Object> req = new HashMap<>();
        req.put("name", group.groupName);
        req.put("description", group.description);
        req.put("category", group.category);
        req.put("avatarUrl", group.coverImageUrl);

        return foodBuddyApiService.createSquad(req)
                .map(res -> {
                    if (res != null && res.getData() != null && res.getData().get("squadId") != null) {
                        group.groupId = String.valueOf(res.getData().get("squadId"));
                    }
                    group.memberCount = 1;
                    return res != null && res.isSuccess();
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<Boolean> insertAll(List<CommunityGroup> groups) {
        return Single.just(true);
    }

    @Override
    public Single<Boolean> update(CommunityGroup group) {
        return Single.just(true);
    }

    @Override
    public Single<Boolean> delete(String groupId) {
        return Single.just(true);
    }

    public void insertSync(CommunityGroup group) {
        // No-op: local Room cache removed
    }

    public void insertAllSync(List<CommunityGroup> groups) {
        // No-op: local Room cache removed
    }

    public void updateSync(CommunityGroup group) {
        // No-op: local Room cache removed
    }

    public void deleteSync(String groupId) {
        // No-op: local Room cache removed
    }

    // ========================== READ ==========================

    @Override
    public Single<List<CommunityGroup>> getAllActive() {
        return foodBuddyApiService.getSquads(0, 50, null, null)
                .map(res -> {
                    List<CommunityGroup> list = new ArrayList<>();
                    if (res != null && res.getData() != null && res.getData().getContent() != null) {
                        for (Map<String, Object> map : res.getData().getContent()) {
                            CommunityGroup g = mapSquad(map);
                            if (g != null) {
                                list.add(g);
                            }
                        }
                    }
                    return list;
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<CommunityGroup> getById(String groupId) {
        return foodBuddyApiService.getSquadDetail(groupId)
                .map(res -> {
                    if (res != null && res.getData() != null) {
                        CommunityGroup group = mapSquad(res.getData());
                        if (group != null) {
                            return group;
                        }
                    }
                    throw new IllegalStateException("CommunityGroup not found for id: " + groupId);
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<CommunityGroup>> search(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase();
        return getAllActive().map(groups -> {
            List<CommunityGroup> matching = new ArrayList<>();
            for (CommunityGroup group : groups) {
                if ((group.groupName != null && group.groupName.toLowerCase().contains(normalized))
                        || (group.description != null && group.description.toLowerCase().contains(normalized))
                        || (group.category != null && group.category.toLowerCase().contains(normalized))) matching.add(group);
            }
            return matching;
        });
    }

    @Override
    public Single<List<CommunityGroup>> getByCategory(String category) {
        String normalized = category == null ? "" : category.trim().toLowerCase();
        return getAllActive().map(groups -> {
            List<CommunityGroup> matching = new ArrayList<>();
            for (CommunityGroup group : groups) {
                if (group.category != null && group.category.toLowerCase().contains(normalized)) matching.add(group);
            }
            return matching;
        });
    }

    @Override
    public Single<Boolean> toggleMembership(String groupId, String userId) {
        return foodBuddyApiService.joinSquad(groupId)
                .map(res -> res != null && res.isSuccess())
                .onErrorReturnItem(false)
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<String>> getJoinedGroupIds(String userId) {
        return Single.just(Collections.emptyList());
    }

    public List<CommunityGroup> getAllActiveSync() {
        return Collections.emptyList();
    }

    public CommunityGroup getByIdSync(String groupId) {
        return null;
    }

    public List<CommunityGroup> searchSync(String query) {
        return Collections.emptyList();
    }

    public List<CommunityGroup> getByCategorySync(String category) {
        return Collections.emptyList();
    }

    // ========================== UPDATES ==========================

    @Override
    public Single<Boolean> updateMemberCount(String groupId, int count) {
        return Single.just(true);
    }

    @Override
    public Single<Boolean> updatePostCount(String groupId, int count) {
        return Single.just(true);
    }

    public void updateMemberCountSync(String groupId, int count) {
        // No-op: local Room cache removed
    }

    public void updatePostCountSync(String groupId, int count) {
        // No-op: local Room cache removed
    }

    // ========================== HELPER ==========================

    private CommunityGroup mapSquad(Map<String, Object> map) {
        if (map == null) return null;
        CommunityGroup g = new CommunityGroup();
        if (map.get("squadId") != null) g.groupId = String.valueOf(map.get("squadId"));
        if (map.get("name") != null) g.groupName = String.valueOf(map.get("name"));
        if (map.get("description") != null) g.description = String.valueOf(map.get("description"));
        if (map.get("avatarUrl") != null) g.coverImageUrl = String.valueOf(map.get("avatarUrl"));
        if (map.get("category") != null) g.category = String.valueOf(map.get("category"));
        if (map.get("memberCount") != null) {
            try {
                g.memberCount = Double.valueOf(String.valueOf(map.get("memberCount"))).intValue();
            } catch (Exception ignored) {
            }
        }
        g.isActive = true;
        return g;
    }
}
