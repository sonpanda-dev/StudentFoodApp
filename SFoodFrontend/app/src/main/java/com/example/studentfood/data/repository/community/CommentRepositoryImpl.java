package com.example.studentfood.data.repository.community;

import android.util.Log;

import com.example.studentfood.data.remote.datasource.CommunityRemoteDataSource;
import com.example.studentfood.data.remote.datasource.ReviewRemoteDataSource;
import com.example.studentfood.domain.model.community.Comment;
import com.example.studentfood.domain.repository.community.CommentRepository;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class CommentRepositoryImpl implements CommentRepository {

    private static final String TAG = "CommentRepository";

    private final CommunityRemoteDataSource communityRemoteDataSource;
    private final ReviewRemoteDataSource reviewRemoteDataSource;

    @Inject
    public CommentRepositoryImpl(
            CommunityRemoteDataSource communityRemoteDataSource,
            ReviewRemoteDataSource reviewRemoteDataSource
    ) {
        this.communityRemoteDataSource = communityRemoteDataSource;
        this.reviewRemoteDataSource = reviewRemoteDataSource;
    }

    // ========================== INSERT ==========================

    @Override
    public Completable insert(Comment comment) {
        if (comment == null) return Completable.complete();

        boolean isReview = Comment.TargetType.REVIEW.name().equalsIgnoreCase(comment.getTargetType());
        Map<String, Object> req = new HashMap<>();
        req.put("content", comment.content);
        if (comment.getParentId() != null) {
            req.put(isReview ? "parentCommentId" : "parentId", comment.getParentId());
        }
        if (comment.getReplyToUserId() != null) {
            req.put("replyToUserId", comment.getReplyToUserId());
        }

        Single<Map<String, Object>> remoteCall = isReview
                ? reviewRemoteDataSource.createReviewComment(comment.getTargetId(), req)
                : communityRemoteDataSource.createComment(comment.getTargetId(), req);

        return remoteCall
                .doOnSuccess(res -> {
                    if (res != null && res.get("commentId") != null) {
                        comment.setCommentId(String.valueOf(res.get("commentId")));
                    }
                })
                .doOnError(err -> Log.w(TAG, "Lỗi tạo bình luận qua backend: " + err.getMessage()))
                .ignoreElement();
    }

    @Override
    public Completable insertAll(List<Comment> comments) {
        return Completable.complete();
    }

    // ========================== GET BY ID ==========================

    @Override
    public Single<Comment> getById(String commentId) {
        return Single.error(new NoSuchElementException("Comment not found: " + commentId));
    }

    // ========================== TARGET COMMENTS ==========================

    @Override
    public Single<List<Comment>> getByTarget(String targetId, String targetType) {
        boolean isReview = Comment.TargetType.REVIEW.name().equalsIgnoreCase(targetType);
        Single<List<Map<String, Object>>> remoteSingle = isReview
                ? reviewRemoteDataSource.getReviewComments(targetId)
                : communityRemoteDataSource.getComments(targetId);

        return remoteSingle
                .map(list -> mapBackendComments(list, targetId, targetType))
                .doOnError(error -> Log.w(TAG, "Backend failed to load comments: " + error.getMessage()));
    }

    public Single<Boolean> toggleLike(String commentId, String userId) {
        return Single.just(true);
    }

    @Override
    public Single<List<Comment>> getByTargetPaging(String targetId, String targetType, int limit, int offset) {
        return getByTarget(targetId, targetType)
                .map(list -> slice(list, limit, offset));
    }

    // ========================== ROOT COMMENTS ==========================

    @Override
    public Single<List<Comment>> getRootComments(String targetId, String targetType, int limit, int offset) {
        return getByTarget(targetId, targetType)
                .map(list -> {
                    List<Comment> roots = new ArrayList<>();
                    for (Comment c : list) {
                        if (c != null && (c.getParentId() == null || c.getParentId().isEmpty())) {
                            roots.add(c);
                        }
                    }
                    return slice(roots, limit, offset);
                });
    }

    // ========================== REPLIES ==========================

    @Override
    public Single<List<Comment>> getReplies(String parentId) {
        return Single.just(Collections.emptyList());
    }

    @Override
    public Single<List<Comment>> getRepliesPaging(String parentId, int limit, int offset) {
        return Single.just(Collections.emptyList());
    }

    // ========================== USER ==========================

    @Override
    public Single<List<Comment>> getByUser(String userId, int limit, int offset) {
        return Single.just(Collections.emptyList());
    }

    // ========================== COUNT ==========================

    @Override
    public Single<Integer> countByTarget(String targetId, String targetType) {
        return getByTarget(targetId, targetType)
                .map(List::size)
                .onErrorReturnItem(0);
    }

    @Override
    public Single<Integer> countReplies(String parentId) {
        return Single.just(0);
    }

    // ========================== UPDATE ==========================

    @Override
    public Completable update(Comment comment) {
        return Completable.complete();
    }

    @Override
    public Completable editComment(String commentId, String content, long updatedAt) {
        return Completable.complete();
    }

    @Override
    public Completable updateLikeCount(String commentId, int likeCount) {
        return Completable.complete();
    }

    @Override
    public Completable updateDislikeCount(String commentId, int dislikeCount) {
        return Completable.complete();
    }

    // ========================== DELETE ==========================

    @Override
    public Completable softDelete(String commentId, long updatedAt) {
        if (commentId == null) return Completable.complete();
        return reviewRemoteDataSource.deleteReviewComment(commentId);
    }

    @Override
    public Completable restore(String commentId) {
        return Completable.complete();
    }

    @Override
    public Completable hardDelete(String commentId) {
        if (commentId == null) return Completable.complete();
        return reviewRemoteDataSource.deleteReviewComment(commentId);
    }

    @Override
    public Completable deleteAll() {
        return Completable.complete();
    }

    // ========================== HELPER ==========================

    private List<Comment> slice(List<Comment> list, int limit, int offset) {
        if (list == null || list.isEmpty() || offset >= list.size()) {
            return Collections.emptyList();
        }
        int start = Math.max(0, offset);
        int end = limit > 0 ? Math.min(list.size(), start + limit) : list.size();
        return new ArrayList<>(list.subList(start, end));
    }

    @SuppressWarnings("unchecked")
    private List<Comment> mapBackendComments(List<Map<String, Object>> list, String targetId, String targetType) {
        List<Comment> result = new ArrayList<>();
        flattenBackendComments(list, targetId, targetType, null, result);
        return result;
    }

    @SuppressWarnings("unchecked")
    private void flattenBackendComments(List<?> list, String targetId, String targetType, String implicitParentId, List<Comment> out) {
        if (list == null) return;
        for (Object obj : list) {
            if (!(obj instanceof Map)) continue;
            Map<String, Object> map = (Map<String, Object>) obj;
            Comment c = new Comment();
            String cId = map.get("commentId") != null ? String.valueOf(map.get("commentId")) : java.util.UUID.randomUUID().toString();
            c.setCommentId(cId);
            c.setTargetId(map.get("targetId") != null ? String.valueOf(map.get("targetId")) : targetId);
            c.setTargetType(targetType != null ? targetType : Comment.TargetType.POST.name());

            if (map.get("author") instanceof Map) {
                Map<String, Object> author = (Map<String, Object>) map.get("author");
                if (author.get("userId") != null) c.userId = String.valueOf(author.get("userId"));
                if (author.get("fullName") != null) c.userName = String.valueOf(author.get("fullName"));
                if (author.get("avatarUrl") != null) c.userAvatar = String.valueOf(author.get("avatarUrl"));
            }
            if (c.userId == null && map.get("userId") != null) c.userId = String.valueOf(map.get("userId"));
            if (c.userName == null && map.get("authorName") != null) c.userName = String.valueOf(map.get("authorName"));
            if (c.userAvatar == null && map.get("authorAvatar") != null) c.userAvatar = String.valueOf(map.get("authorAvatar"));
            if (map.get("content") != null) c.content = String.valueOf(map.get("content"));

            if (map.get("parentId") != null) {
                c.setParentId(String.valueOf(map.get("parentId")));
            } else if (map.get("parentCommentId") != null) {
                c.setParentId(String.valueOf(map.get("parentCommentId")));
            } else if (implicitParentId != null) {
                c.setParentId(implicitParentId);
            }

            if (map.get("replyToUserId") != null) c.setReplyToUserId(String.valueOf(map.get("replyToUserId")));
            if (map.get("replyToUserName") != null) c.setReplyToUserName(String.valueOf(map.get("replyToUserName")));
            if (map.get("depth") instanceof Number) c.setDepth(((Number) map.get("depth")).intValue());
            if (map.get("likeCount") instanceof Number) c.setLikeCount(((Number) map.get("likeCount")).intValue());
            if (map.get("createdAt") != null) {
                try {
                    Object ca = map.get("createdAt");
                    long ts = (ca instanceof Number) ? ((Number) ca).longValue() : java.time.Instant.parse(String.valueOf(ca)).toEpochMilli();
                    c.createdAt = ts;
                } catch (Exception ignored) {
                    c.createdAt = System.currentTimeMillis();
                }
            } else {
                c.createdAt = System.currentTimeMillis();
            }
            out.add(c);

            Object repliesObj = map.get("replies");
            if (repliesObj instanceof List) {
                flattenBackendComments((List<?>) repliesObj, targetId, targetType, cId, out);
            }
        }
    }
}
