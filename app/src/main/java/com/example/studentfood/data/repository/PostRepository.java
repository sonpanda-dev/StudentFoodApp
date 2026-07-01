package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.PostDao;
import com.example.studentfood.data.local.entity.PostEntity;
import com.example.studentfood.data.local.mapper.PostMapper;
import com.example.studentfood.domain.model.Post;

import java.util.ArrayList;
import java.util.List;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class PostRepository {

    private static PostRepository instance;
    private final PostDao postDao;

    public PostRepository(PostDao postDao) {
        this.postDao = postDao;
    }

    public static synchronized PostRepository getInstance(android.content.Context context) {
        if (instance == null) {
            com.example.studentfood.data.local.db.AppDatabase db = com.example.studentfood.data.local.db.AppDatabase.getInstance(context);
            instance = new PostRepository(db.postDao());
        }
        return instance;
    }

    public List<Post> getAllPosts() {
        return mapList(postDao.getHomeFeed(100, 0));
    }

    public List<Post> getPostsSortedByTime() {
        return getAllPosts(); // Placeholder
    }

    public List<Post> getPostsSortedByLikes() {
        return mapList(postDao.getTrending(100));
    }

    public List<Post> getPostsSortedByRating() {
        return getAllPosts(); // Placeholder
    }

    public Post getPostById(String postId) {
        return getById(postId);
    }

    public List<Post> getPostsByUser(String userId) {
        return getByUser(userId);
    }

    public List<Post> getPostsByLocation(String location) {
        return getByLocation(location, 100, 0);
    }

    public void addPost(Post post) {
        insert(post);
    }

    public void updatePost(Post post) {
        update(post);
    }

    public void deletePost(String postId) {
        delete(postId);
    }

    public void toggleLikePost(String postId) {
        // Implementation for toggle like
    }

    public void sharePost(String postId) {
        // Implementation for share
    }

    public LiveData<List<Post>> getPostsLiveData() {
        return new MutableLiveData<>(getAllPosts());
    }

    // ========================== INSERT ==========================

    public void insert(Post post) {
        postDao.insert(PostMapper.toEntity(post));
    }

    public void insertAll(List<Post> posts) {
        List<PostEntity> entities = new ArrayList<>();
        for (Post p : posts) {
            entities.add(PostMapper.toEntity(p));
        }
        postDao.insertAll(entities);
    }

    // ========================== GET BY ID ==========================

    public Post getById(String postId) {
        return PostMapper.toDomain(postDao.getById(postId));
    }

    // ========================== FEED ==========================

    public List<Post> getHomeFeed(int limit, int offset) {
        List<PostEntity> entities = postDao.getHomeFeed(limit, offset);
        return mapList(entities);
    }

    public List<Post> getByUser(String userId) {
        return mapList(postDao.getByUser(userId));
    }

    public List<Post> getByUser(String userId, int limit, int offset) {
        return mapList(postDao.getByUser(userId, limit, offset));
    }

    public List<Post> getByPlace(String placeId, int limit, int offset) {
        return mapList(postDao.getByPlace(placeId, limit, offset));
    }

    public List<Post> getByLocation(String locationId, int limit, int offset) {
        return mapList(postDao.getByLocation(locationId, limit, offset));
    }

    // ========================== TRENDING ==========================

    public List<Post> getTrending(int limit) {
        return mapList(postDao.getTrending(limit));
    }

    public List<Post> getTrendingByPlace(String placeId, int limit) {
        return mapList(postDao.getTrendingByPlace(placeId, limit));
    }

    // ========================== SEARCH ==========================

    public List<Post> search(String keyword, int limit, int offset) {
        return mapList(postDao.searchPosts(keyword, limit, offset));
    }

    // ========================== UPDATE ==========================

    public void update(Post post) {
        postDao.update(PostMapper.toEntity(post));
    }

    public void editPost(String postId, String content, long updatedAt) {
        postDao.editPost(postId, content, updatedAt);
    }

    public void updateLikeCount(String postId, int count) {
        postDao.updateLikeCount(postId, count);
    }

    public void updateCommentCount(String postId, int count) {
        postDao.updateCommentCount(postId, count);
    }

    public void updateShareCount(String postId, int count) {
        postDao.updateShareCount(postId, count);
    }

    // ========================== SOFT DELETE ==========================

    public void delete(String postId) {
        postDao.softDelete(postId, System.currentTimeMillis());
    }

    public void restore(String postId) {
        postDao.restore(postId);
    }

    // ========================== STATS ==========================

    public int countByUser(String userId) {
        return postDao.countByUser(userId);
    }

    public int countAll() {
        return postDao.countAll();
    }

    // ========================== HELPER ==========================

    private List<Post> mapList(List<PostEntity> entities) {
        List<Post> result = new ArrayList<>();
        if (entities == null) return result;

        for (PostEntity e : entities) {
            result.add(PostMapper.toDomain(e));
        }
        return result;
    }
}