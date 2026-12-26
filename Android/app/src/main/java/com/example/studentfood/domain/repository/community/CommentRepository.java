package com.example.studentfood.domain.repository.community;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

import com.example.studentfood.domain.model.community.Comment;
import java.util.List;

public interface CommentRepository {
    Completable insert(Comment comment);
    Completable insertAll(List<Comment> comments);
    Single<Comment> getById(String commentId);
    Single<List<Comment>> getByTarget(String targetId, String targetType);
    Single<List<Comment>> getByTargetPaging(String targetId, String targetType, int limit, int offset);
    Single<List<Comment>> getRootComments(String targetId, String targetType, int limit, int offset);
    Single<List<Comment>> getReplies(String parentId);
    Single<List<Comment>> getRepliesPaging(String parentId, int limit, int offset);
    Single<List<Comment>> getByUser(String userId, int limit, int offset);
    Single<Integer> countByTarget(String targetId, String targetType);
    Single<Integer> countReplies(String parentId);
    Completable update(Comment comment);
    Completable editComment(String commentId, String content, long updatedAt);
    Completable updateLikeCount(String commentId, int likeCount);
    Completable updateDislikeCount(String commentId, int dislikeCount);
    Completable softDelete(String commentId, long updatedAt);
    Completable restore(String commentId);
    Completable hardDelete(String commentId);
    Completable deleteAll();
}
