package com.example.studentfood.data.repository.community;

import android.util.Log;

import com.example.studentfood.core.common.AppSchedulers;
import com.example.studentfood.data.dto.PageResponse;
import com.example.studentfood.data.remote.datasource.CommunityRemoteDataSource;
import com.example.studentfood.domain.model.community.Post;
import com.example.studentfood.domain.repository.community.PostRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class PostRepositoryImpl implements PostRepository {

    private static final String TAG = "PostRepositoryImpl";

    private final CommunityRemoteDataSource communityRemoteDataSource;

    @Inject
    public PostRepositoryImpl(CommunityRemoteDataSource communityRemoteDataSource) {
        this.communityRemoteDataSource = communityRemoteDataSource;
    }

    // ========================== READ ==========================

    @Override
    public Single<List<Post>> getHomeFeed(int limit, int offset) {
        int page = offset / Math.max(1, limit);

        return communityRemoteDataSource.getPosts(page, limit, null, null, "LATEST")
                .map(this::mapBackendPosts)
                .doOnError(error -> Log.w(TAG, "Lỗi lấy posts từ backend: " + error.getMessage()))
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<Post>> getPostsByUser(String userId) {
        return getPostsByUser(userId, 100, 0);
    }

    @Override
    public Single<List<Post>> getPostsByUser(String userId, int limit, int offset) {
        int page = offset / Math.max(1, limit);

        return communityRemoteDataSource.getUserPosts(userId, page, limit)
                .map(this::mapBackendPosts)
                .doOnError(error -> Log.w(TAG, "Lỗi lấy user posts từ backend: " + error.getMessage()))
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<Post>> getPostsByUniversity(String universityId, int limit, int offset) {
        int page = offset / Math.max(1, limit);
        return communityRemoteDataSource.getPosts(page, limit, universityId, null, "LATEST")
                .map(this::mapBackendPosts)
                .onErrorReturnItem(Collections.emptyList())
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public List<Post> getByUserSync(String userId) {
        return Collections.emptyList();
    }

    @Override
    public Single<List<Post>> getSavedPostsByUser(String userId) {
        return communityRemoteDataSource.getSavedPosts(0, 50)
                .map(pageRes -> {
                    List<Post> posts = mapBackendPosts(pageRes);
                    for (Post p : posts) {
                        p.isSaved = true;
                    }
                    return posts;
                })
                .onErrorReturnItem(Collections.emptyList())
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<Post>> getPostsByLocation(String locationId, int limit, int offset) {
        int page = offset / Math.max(1, limit);
        return communityRemoteDataSource.getPosts(page, limit, null, locationId, "LATEST")
                .map(this::mapBackendPosts)
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<Post>> getPostsSortedByLikes() {
        return communityRemoteDataSource.getPosts(0, 50, null, null, "POPULAR")
                .map(pageRes -> {
                    List<Post> posts = mapBackendPosts(pageRes);
                    posts.sort((a, b) -> Integer.compare(b.likeCount, a.likeCount));
                    return posts;
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<Post>> search(String keyword, int limit, int offset) {
        String normalized = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return communityRemoteDataSource.getPosts(0, Math.max(limit, 50), null, null, "LATEST")
                .map(pageRes -> {
                    List<Post> all = mapBackendPosts(pageRes);
                    List<Post> filtered = new ArrayList<>();
                    for (Post post : all) {
                        if (normalized.isEmpty()
                                || (post.title != null && post.title.toLowerCase(Locale.ROOT).contains(normalized))
                                || (post.content != null && post.content.toLowerCase(Locale.ROOT).contains(normalized))
                                || (post.location != null && post.location.toLowerCase(Locale.ROOT).contains(normalized))
                                || (post.userName != null && post.userName.toLowerCase(Locale.ROOT).contains(normalized))) {
                            filtered.add(post);
                        }
                    }
                    if (offset >= filtered.size()) return Collections.<Post>emptyList();
                    int start = Math.max(0, offset);
                    int end = limit > 0 ? Math.min(filtered.size(), start + limit) : filtered.size();
                    return new ArrayList<>(filtered.subList(start, end));
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<Post> getPostById(String postId) {
        return communityRemoteDataSource.getPostDetail(postId)
                .map(map -> {
                    if (map == null || map.isEmpty() || map.get("postId") == null) {
                        throw new NoSuchElementException("Post not found: " + postId);
                    }
                    return mapBackendPost(map);
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<Post>> getPostsSortedByTime() {
        return getHomeFeed(50, 0);
    }

    @Override
    public Single<List<Post>> getTrending(int limit) {
        return communityRemoteDataSource.getPosts(0, Math.max(1, limit), null, null, "POPULAR")
                .map(this::mapBackendPosts)
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<Post>> getPostsSortedByRating() {
        return getHomeFeed(50, 0);
    }

    // ========================== WRITE ==========================

    @Override
    public Single<Boolean> insert(Post post) {
        if (post == null) return Single.just(false);

        Map<String, Object> req = new HashMap<>();
        req.put("title", post.title);
        req.put("content", post.content);
        req.put("placeId", post.placeId);
        req.put("universityId", post.universityId);
        if (post.getVideoUrl() != null) req.put("videoUrl", post.getVideoUrl());
        if (post.getImages() != null && !post.getImages().isEmpty()) {
            List<String> imgUrls = new ArrayList<>();
            for (var img : post.getImages()) {
                if (img != null && img.getImageValue() != null) imgUrls.add(img.getImageValue());
            }
            req.put("images", imgUrls);
        }

        return communityRemoteDataSource.createPost(req)
                .map(res -> {
                    if (res != null && res.get("postId") != null) {
                        post.setPostId(String.valueOf(res.get("postId")));
                    }
                    return true;
                })
                .doOnError(err -> Log.w(TAG, "Lỗi đăng post lên backend: " + err.getMessage()))
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<Boolean> insertAll(List<Post> posts) {
        return Single.just(true);
    }

    @Override
    public Completable updatePost(Post post) {
        if (post == null) return Completable.complete();

        Map<String, Object> req = new HashMap<>();
        req.put("title", post.title);
        req.put("content", post.content);
        req.put("placeId", post.placeId);
        req.put("universityId", post.universityId);
        if (post.getVideoUrl() != null) req.put("videoUrl", post.getVideoUrl());
        if (post.getImages() != null && !post.getImages().isEmpty()) {
            List<String> imgUrls = new ArrayList<>();
            for (var img : post.getImages()) {
                if (img != null && img.getImageValue() != null) imgUrls.add(img.getImageValue());
            }
            req.put("images", imgUrls);
        }

        return communityRemoteDataSource.updatePost(post.getPostId(), req)
                .ignoreElement()
                .subscribeOn(AppSchedulers.io());
    }

    public Single<Boolean> update(Post post) {
        return updatePost(post).toSingleDefault(true);
    }

    @Override
    public Completable deletePost(String postId) {
        return communityRemoteDataSource.deletePost(postId)
                .subscribeOn(AppSchedulers.io());
    }

    // ========================== LIKE ACTION ==========================

    @Override
    public Completable toggleLike(String postId, String userId) {
        return communityRemoteDataSource.likePost(postId)
                .ignoreElement()
                .subscribeOn(AppSchedulers.io());
    }

    // ========================== SAVE / BOOKMARK ==========================

    @Override
    public Completable savePost(String userId, String postId) {
        return communityRemoteDataSource.savePost(postId)
                .ignoreElement()
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable unsavePost(String userId, String postId) {
        return communityRemoteDataSource.savePost(postId)
                .ignoreElement()
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<Boolean> isPostSaved(String userId, String postId) {
        return getSavedPostsByUser(userId)
                .map(posts -> {
                    if (posts == null || postId == null) return false;
                    for (Post p : posts) {
                        if (p != null && postId.equals(p.getPostId())) {
                            return true;
                        }
                    }
                    return false;
                })
                .onErrorReturnItem(false)
                .subscribeOn(AppSchedulers.io());
    }

    // ========================== UPDATE STATS ==========================

    @Override
    public Single<Boolean> updateLikeCount(String postId, int count) {
        return Single.just(true);
    }

    @Override
    public Single<Boolean> updateCommentCount(String postId, int count) {
        return Single.just(true);
    }

    @Override
    public Single<Boolean> updateShareCount(String postId, int count) {
        return communityRemoteDataSource.sharePost(postId)
                .map(map -> true)
                .subscribeOn(AppSchedulers.io());
    }

    // ========================== HELPERS ==========================

    private List<Post> mapBackendPosts(PageResponse<Map<String, Object>> pageRes) {
        List<Post> posts = new ArrayList<>();
        if (pageRes != null && pageRes.getContent() != null) {
            for (Map<String, Object> map : pageRes.getContent()) {
                Post p = mapBackendPost(map);
                if (p != null) posts.add(p);
            }
        }
        return posts;
    }

    @SuppressWarnings("unchecked")
    private Post mapBackendPost(Map<String, Object> map) {
        if (map == null) return null;
        Post post = new Post();
        post.setPostId(String.valueOf(map.get("postId")));
        if (map.get("userId") != null) post.userId = String.valueOf(map.get("userId"));
        if (map.get("authorName") != null) post.userName = String.valueOf(map.get("authorName"));
        if (map.get("authorAvatar") != null) post.userAvatar = String.valueOf(map.get("authorAvatar"));
        if (map.get("title") != null) post.title = String.valueOf(map.get("title"));
        if (map.get("content") != null) post.content = String.valueOf(map.get("content"));
        if (map.get("placeId") != null) post.placeId = String.valueOf(map.get("placeId"));
        if (map.get("locationName") != null) post.location = String.valueOf(map.get("locationName"));
        if (map.get("universityId") != null) post.universityId = String.valueOf(map.get("universityId"));
        if (map.get("universityName") != null) post.universityName = String.valueOf(map.get("universityName"));
        if (map.get("universityShortName") != null) post.universityShortName = String.valueOf(map.get("universityShortName"));
        if (map.get("videoUrl") != null) post.setVideoUrl(String.valueOf(map.get("videoUrl")));

        if (map.get("likeCount") != null) {
            try { post.likeCount = ((Number) map.get("likeCount")).intValue(); } catch (Exception ignored) {}
        }
        if (map.get("commentCount") != null) {
            try { post.commentCount = ((Number) map.get("commentCount")).intValue(); } catch (Exception ignored) {}
        }
        if (map.get("shareCount") != null) {
            try { post.shareCount = ((Number) map.get("shareCount")).intValue(); } catch (Exception ignored) {}
        }
        if (map.get("saveCount") != null) {
            try { post.saveCount = ((Number) map.get("saveCount")).intValue(); } catch (Exception ignored) {}
        }
        if (map.get("isLiked") != null) post.isLiked = Boolean.TRUE.equals(map.get("isLiked"));
        if (map.get("isSaved") != null) post.isSaved = Boolean.TRUE.equals(map.get("isSaved"));

        Object imgObj = map.get("images");
        if (imgObj instanceof List) {
            List<com.example.studentfood.domain.model.common.Image> imgList = new ArrayList<>();
            int idx = 0;
            for (Object o : (List<?>) imgObj) {
                if (o != null) {
                    String url = String.valueOf(o).trim();
                    if (url.isEmpty()) continue;
                    com.example.studentfood.domain.model.common.Image img = new com.example.studentfood.domain.model.common.Image();
                    img.setImageValue(url);
                    img.source = com.example.studentfood.domain.model.common.Image.ImageSource.URL;
                    boolean isVid = isVideoMediaUrl(url) || (post.getVideoUrl() != null && post.getVideoUrl().equals(url));
                    img.type = isVid
                            ? com.example.studentfood.domain.model.common.Image.ImageType.VIDEO
                            : com.example.studentfood.domain.model.common.Image.ImageType.NORMAL;
                    img.sortOrder = idx++;
                    if (isVid && (post.getVideoUrl() == null || post.getVideoUrl().isBlank())) {
                        post.setVideoUrl(url);
                    }
                    imgList.add(img);
                }
            }
            post.setImages(imgList);
        }
        return post;
    }

    private boolean isVideoMediaUrl(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase(java.util.Locale.ROOT);
        int q = lower.indexOf('?');
        String clean = q >= 0 ? lower.substring(0, q) : lower;
        return clean.endsWith(".mp4")
                || clean.endsWith(".mov")
                || clean.endsWith(".mkv")
                || clean.endsWith(".webm")
                || clean.endsWith(".3gp")
                || clean.contains("/videos/")
                || clean.contains("/video/upload/");
    }
}
