package com.example.studentfood.core.common;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.PublishSubject;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Quản lý đồng bộ tương tác thời gian thực giữa các màn hình (Feed, Chi tiết đánh giá, Bảng xếp hạng, Lưu trữ).
 * Đảm bảo khi người dùng like, save, share, comment ở một bên thì tất cả các màn hình còn lại
 * đều cập nhật ngay lập tức các chỉ số và trạng thái icon.
 */
@Singleton
public class InteractionSyncManager {

    private static volatile InteractionSyncManager sInstance;

    public enum TargetType {
        REVIEW,
        POST,
        PLACE
    }

    public enum ActionType {
        LIKE,
        SAVE,
        SHARE,
        COMMENT,
        CHECKIN
    }

    public static class InteractionEvent {
        private final TargetType targetType;
        private final String targetId;
        private final ActionType actionType;
        private final boolean state;
        private final int newCount;

        public InteractionEvent(TargetType targetType, String targetId, ActionType actionType, boolean state, int newCount) {
            this.targetType = targetType;
            this.targetId = targetId;
            this.actionType = actionType;
            this.state = state;
            this.newCount = newCount;
        }

        public TargetType getTargetType() { return targetType; }
        public String getTargetId() { return targetId; }
        public ActionType getActionType() { return actionType; }
        public boolean getState() { return state; }
        public int getNewCount() { return newCount; }
    }

    private final PublishSubject<InteractionEvent> subject = PublishSubject.create();

    @Inject
    public InteractionSyncManager() {
        sInstance = this;
    }

    public static InteractionSyncManager getInstance() {
        if (sInstance == null) {
            synchronized (InteractionSyncManager.class) {
                if (sInstance == null) {
                    sInstance = new InteractionSyncManager();
                }
            }
        }
        return sInstance;
    }

    public Observable<InteractionEvent> observeInteractions() {
        return subject.hide();
    }

    public void emit(TargetType targetType, String targetId, ActionType actionType, boolean state, int newCount) {
        if (targetId == null) return;
        subject.onNext(new InteractionEvent(targetType, targetId, actionType, state, newCount));
    }

    // Helper methods for Post
    public void emitPostLike(String postId, boolean isLiked, int count) {
        emit(TargetType.POST, postId, ActionType.LIKE, isLiked, count);
    }

    public void emitPostSave(String postId, boolean isSaved, int count) {
        emit(TargetType.POST, postId, ActionType.SAVE, isSaved, count);
    }

    public void emitPostShare(String postId, boolean isShared, int count) {
        emit(TargetType.POST, postId, ActionType.SHARE, isShared, count);
    }

    public void emitPostComment(String postId, int count) {
        emit(TargetType.POST, postId, ActionType.COMMENT, true, count);
    }

    // Helper methods for Review
    public void emitReviewLike(String reviewId, boolean isLiked, int count) {
        emit(TargetType.REVIEW, reviewId, ActionType.LIKE, isLiked, count);
    }

    public void emitReviewSave(String reviewId, boolean isSaved, int count) {
        emit(TargetType.REVIEW, reviewId, ActionType.SAVE, isSaved, count);
    }

    public void emitReviewShare(String reviewId, boolean isShared, int count) {
        emit(TargetType.REVIEW, reviewId, ActionType.SHARE, isShared, count);
    }

    public void emitReviewComment(String reviewId, int count) {
        emit(TargetType.REVIEW, reviewId, ActionType.COMMENT, true, count);
    }

    // Helper method for Place Check-In
    public void emitPlaceCheckIn(String placeId, int newCheckInCount) {
        emit(TargetType.PLACE, placeId, ActionType.CHECKIN, true, newCheckInCount);
    }
}
