package com.example.studentfood.domain.repository.community;

import com.example.studentfood.domain.model.community.Post;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface PostRepository {

    // ========================== READ ==========================

    Single<List<Post>> getHomeFeed(int limit, int offset);

    Single<List<Post>> getPostsByUser(String userId);

    Single<List<Post>> getPostsByUser(String userId, int limit, int offset);

    Single<List<Post>> getPostsByUniversity(String universityId, int limit, int offset);

    List<Post> getByUserSync(String userId);

    Single<List<Post>> getSavedPostsByUser(String userId);

    Single<List<Post>> getPostsByLocation(String locationId, int limit, int offset);

    Single<List<Post>> getTrending(int limit);

    Single<List<Post>> search(String keyword, int limit, int offset);

    Single<Post> getPostById(String postId);

    Single<List<Post>> getPostsSortedByTime();

    Single<List<Post>> getPostsSortedByLikes();

    Single<List<Post>> getPostsSortedByRating();

    // ========================== WRITE ==========================

    Single<Boolean> insert(Post post);

    Single<Boolean> insertAll(List<Post> posts);

    Completable updatePost(Post post);

    Completable deletePost(String postId);

    // ========================== LIKE ACTION ==========================

    /**
     * Bật/tắt trạng thái thích bài viết (Đồng bộ Room + Firestore).
     */
    Completable toggleLike(String postId, String userId);

    // ========================== SAVE / BOOKMARK ==========================

    Completable savePost(String userId, String postId);

    Completable unsavePost(String userId, String postId);

    Single<Boolean> isPostSaved(String userId, String postId);

    // ========================== UPDATE STATS ==========================

    Single<Boolean> updateLikeCount(String postId, int count);

    Single<Boolean> updateCommentCount(String postId, int count);

    Single<Boolean> updateShareCount(String postId, int count);
}