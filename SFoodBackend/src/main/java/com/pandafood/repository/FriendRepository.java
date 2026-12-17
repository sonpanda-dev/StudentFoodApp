package com.pandafood.repository;

import com.pandafood.entity.Friend;
import com.pandafood.entity.FriendId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendRepository extends JpaRepository<Friend, FriendId> {

    @Query("SELECT f FROM Friend f WHERE f.status = 'ACCEPTED' AND (f.userId = :userId OR f.friendId = :userId) ORDER BY f.establishedAt DESC")
    List<Friend> findAcceptedFriends(@Param("userId") String userId);

    List<Friend> findByFriendIdAndStatusOrderByCreatedAtDesc(String friendId, String status);

    @Query("SELECT f FROM Friend f WHERE (f.userId = :u1 AND f.friendId = :u2) OR (f.userId = :u2 AND f.friendId = :u1)")
    Optional<Friend> findRelation(@Param("u1") String u1, @Param("u2") String u2);
}
