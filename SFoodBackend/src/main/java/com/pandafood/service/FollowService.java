package com.pandafood.service;

import com.pandafood.entity.Follow;
import com.pandafood.entity.User;
import com.pandafood.repository.FollowRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;

    @Transactional
    public Follow follow(String followerId, String followingId) {
        if (followerId.equals(followingId)) {
            throw new IllegalArgumentException("Không thể tự follow chính mình");
        }

        String id = followerId + "_" + followingId;
        Optional<Follow> existing = followRepository.findById(id);
        if (existing.isPresent()) {
            return existing.get();
        }

        String followerName = "Người dùng";
        String followerAvatar = null;
        Optional<User> u1 = userRepository.findById(followerId);
        if (u1.isPresent()) {
            followerName = u1.get().getFullName() != null ? u1.get().getFullName() : u1.get().getUsername();
            followerAvatar = u1.get().getAvatarUrl();
        }

        String followingName = "Người dùng";
        String followingAvatar = null;
        Optional<User> u2 = userRepository.findById(followingId);
        if (u2.isPresent()) {
            followingName = u2.get().getFullName() != null ? u2.get().getFullName() : u2.get().getUsername();
            followingAvatar = u2.get().getAvatarUrl();
        }

        Follow follow = Follow.builder()
                .followId(id)
                .followerId(followerId)
                .followingId(followingId)
                .followerName(followerName)
                .followerAvatar(followerAvatar)
                .followingName(followingName)
                .followingAvatar(followingAvatar)
                .createdAt(Instant.now())
                .build();

        return followRepository.save(follow);
    }

    @Transactional
    public void unfollow(String followerId, String followingId) {
        String id = followerId + "_" + followingId;
        followRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public boolean isFollowing(String followerId, String followingId) {
        return followRepository.existsByFollowerIdAndFollowingId(followerId, followingId);
    }

    @Transactional(readOnly = true)
    public List<Follow> getFollowing(String userId) {
        return followRepository.findByFollowerIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<Follow> getFollowers(String userId) {
        return followRepository.findByFollowingIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getFollowCounts(String userId) {
        Map<String, Object> map = new HashMap<>();
        map.put("followingCount", followRepository.countByFollowerId(userId));
        map.put("followersCount", followRepository.countByFollowingId(userId));
        return map;
    }
}
