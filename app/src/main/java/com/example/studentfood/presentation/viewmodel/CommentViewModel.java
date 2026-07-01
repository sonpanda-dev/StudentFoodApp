package com.example.studentfood.presentation.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.manager.DataImporter;
import com.example.studentfood.data.repository.CommentRepository;
import com.example.studentfood.data.repository.InteractionRepository;
import com.example.studentfood.data.repository.PostRepository;
import com.example.studentfood.domain.model.Comment;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * CommentViewModel - ViewModel cho Comments
 * Sử dụng CommentRepository để quản lý dữ liệu comments theo chuẩn MVVM & Clean Architecture
 */
public class CommentViewModel extends AndroidViewModel {

    private static final String TAG = "CommentViewModel";

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final InteractionRepository interactionRepository;
    private final DataImporter dataImporter;
    private final ExecutorService executorService;

    private final MutableLiveData<List<Comment>> commentsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Comment>> topLevelCommentsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessageLiveData = new MutableLiveData<>();

    public CommentViewModel(@NonNull Application application) {
        super(application);

        // Khởi tạo Database và Repository
        AppDatabase db = AppDatabase.getInstance(application);
        this.commentRepository = new CommentRepository(db.commentDao());
        this.postRepository = new PostRepository(db.postDao());
        this.interactionRepository = new InteractionRepository(db.interactionDao());
        this.dataImporter = DataImporter.getInstance(application);
        this.executorService = Executors.newSingleThreadExecutor();

        // Tự động load dữ liệu ban đầu
        refreshComments();
    }

    public void refreshComments() {
        executorService.execute(() -> {
            isLoadingLiveData.postValue(true);
            try {
                dataImporter.importComments();
                // Trong Room thực tế, thường dùng LiveData từ DAO,
                // ở đây ta giả định load thủ công để fix logic cũ
                loadCommentsByTarget("default_target", Comment.TargetType.POST);
            } catch (Exception e) {
                Log.e(TAG, "Error refreshing comments", e);
                errorMessageLiveData.postValue("Lỗi tải bình luận: " + e.getMessage());
            } finally {
                isLoadingLiveData.postValue(false);
            }
        });
    }

    public void loadCommentsByTarget(String targetId, Comment.TargetType targetType) {
        executorService.execute(() -> {
            isLoadingLiveData.postValue(true);
            try {
                String typeStr = targetType.name();
                List<Comment> comments = commentRepository.getByTarget(targetId, typeStr);
                commentsLiveData.postValue(comments);

                // Load root comments (offset 0, limit 100)
                List<Comment> rootComments = commentRepository.getRootComments(targetId, typeStr, 100, 0);
                topLevelCommentsLiveData.postValue(rootComments);

                updateActualCommentCount(targetId, targetType, comments.size());
            } catch (Exception e) {
                Log.e(TAG, "Error loading comments", e);
                errorMessageLiveData.postValue("Lỗi tải bình luận");
            } finally {
                isLoadingLiveData.postValue(false);
            }
        });
    }

    private void updateActualCommentCount(String targetId, Comment.TargetType targetType, int actualCount) {
        if (targetType == Comment.TargetType.POST) {
            postRepository.updateCommentCount(targetId, actualCount);
        }
    }

    public void addComment(Comment comment) {
        executorService.execute(() -> {
            try {
                commentRepository.insert(comment);
                // Refresh list sau khi thêm
                loadCommentsByTarget(comment.getTargetId(), Comment.TargetType.fromString(comment.getTargetType()));
            } catch (Exception e) {
                Log.e(TAG, "Error adding comment", e);
                errorMessageLiveData.postValue("Lỗi thêm bình luận");
            }
        });
    }

    public void updateComment(Comment comment) {
        executorService.execute(() -> {
            try {
                commentRepository.update(comment);
                loadCommentsByTarget(comment.getTargetId(), Comment.TargetType.fromString(comment.getTargetType()));
            } catch (Exception e) {
                Log.e(TAG, "Error updating comment", e);
                errorMessageLiveData.postValue("Lỗi cập nhật bình luận");
            }
        });
    }

    public void deleteComment(String commentId) {
        executorService.execute(() -> {
            try {
                Comment comment = commentRepository.getById(commentId);
                if (comment != null) {
                    commentRepository.hardDelete(commentId);
                    loadCommentsByTarget(comment.getTargetId(), Comment.TargetType.fromString(comment.getTargetType()));
                }
            } catch (Exception e) {
                Log.e(TAG, "Error deleting comment", e);
                errorMessageLiveData.postValue("Lỗi xóa bình luận");
            }
        });
    }

    public void toggleLike(Comment comment) {
        if (comment == null) return;
        
        executorService.execute(() -> {
            try {
                com.example.studentfood.domain.model.User currentUser = com.example.studentfood.data.manager.UserManager.getUser(getApplication());
                if (currentUser == null) return;

                String userId = currentUser.getUserId();
                String refId = comment.getCommentId();
                String refType = com.example.studentfood.domain.model.Interaction.RefType.COMMENT.name();
                
                // Toggle like logic
                interactionRepository.toggleLike(userId, refId, refType);
                
                // Update like count in Comment table
                int newLikeCount = interactionRepository.countByTarget(refId, refType, com.example.studentfood.domain.model.Interaction.InteractionType.LIKE.name());
                commentRepository.updateLikeCount(refId, newLikeCount);
                
                // Refresh data
                loadCommentsByTarget(comment.getTargetId(), Comment.TargetType.fromString(comment.getTargetType()));
            } catch (Exception e) {
                Log.e(TAG, "Error toggling like", e);
            }
        });
    }

    // Getters for LiveData
    public LiveData<List<Comment>> getCommentsLiveData() { return commentsLiveData; }
    public LiveData<List<Comment>> getTopLevelCommentsLiveData() { return topLevelCommentsLiveData; }
    public LiveData<Boolean> getIsLoadingLiveData() { return isLoadingLiveData; }
    public LiveData<String> getErrorMessageLiveData() { return errorMessageLiveData; }

    public void clearErrorMessage() { errorMessageLiveData.setValue(null); }
}