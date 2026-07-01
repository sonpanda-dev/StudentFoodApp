package com.example.studentfood.presentation.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.data.repository.CommentRepository;
import com.example.studentfood.domain.model.Comment;
import com.example.studentfood.domain.model.Review;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.ui.adapter.CommentAdapter;
import com.example.studentfood.presentation.viewmodel.CommentViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.List;

/**
 * CommentBottomSheet cho Reviews - Tương tự CommentBottomSheet nhưng cho reviews
 */
public class ReviewCommentBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_REVIEW_ID = "review_id";
    private static final String ARG_REVIEW_USER = "review_user";

    private RecyclerView rvComments;
    private EditText edtComment;
    private ImageView btnSend;
    private ImageView imgAvatar;

    private CommentViewModel commentViewModel;
    private CommentRepository commentRepository;
    private List<Comment> comments = new ArrayList<>();
    private CommentAdapter adapter;
    private String currentReviewId;
    private Comment replyingToComment = null;

    public static ReviewCommentBottomSheet newInstance(Review review) {
        ReviewCommentBottomSheet sheet = new ReviewCommentBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_REVIEW_ID, review.getReviewId());
        args.putString(ARG_REVIEW_USER, review.getUserName());
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bs_community_comment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        bindViews(view);
        setupViewModel();
        setupUI();
        loadComments();
        setupSendComment();
    }

    private void bindViews(View view) {
        rvComments = view.findViewById(R.id.rvComments);
        edtComment = view.findViewById(R.id.edtComment);
        btnSend = view.findViewById(R.id.btnSendComment);
        imgAvatar = view.findViewById(R.id.imgCommentAvatar);
    }

    private void setupViewModel() {
        commentViewModel = new androidx.lifecycle.ViewModelProvider(requireActivity()).get(CommentViewModel.class);
        commentRepository = CommentRepository.getInstance();
        
        // Lấy review ID từ arguments
        currentReviewId = getArguments() != null ? getArguments().getString(ARG_REVIEW_ID, "") : "";
    }

    private void setupUI() {
        // Tải avatar người dùng
        User user = UserManager.getUser(requireContext());
        if (user != null && imgAvatar != null) {
            Glide.with(this)
                .load(user.getAvatarUrl())
                .placeholder(R.drawable.ic_user)
                .circleCrop()
                .into(imgAvatar);
        }

        // Cài đặt RecyclerView
        adapter = new CommentAdapter(comments);
        adapter.setCallback(new CommentAdapter.CommentCallback() {
            @Override
            public void onReplyClick(Comment comment) {
                replyingToComment = comment;
                edtComment.setHint("Phản hồi " + comment.getUserName());
                edtComment.requestFocus();
                // Show keyboard
                edtComment.post(() -> {
                    android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) 
                        requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                    imm.showSoftInput(edtComment, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
                });
            }

            @Override
            public void onLikeClick(Comment comment) {
                commentViewModel.toggleLike(comment);
            }
        });
        rvComments.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvComments.setAdapter(adapter);
    }

    private void loadComments() {
        // Tải bình luận sử dụng CommentRepository
        commentViewModel.loadCommentsByTarget(currentReviewId, Comment.TargetType.REVIEW);
        
        // Quan sát LiveData bình luận
        commentViewModel.getCommentsLiveData().observe(getViewLifecycleOwner(), commentsList -> {
            if (commentsList != null) {
                comments.clear();
                // Sắp xếp comments theo thread structure
                List<Comment> threadedComments = organizeThreadedComments(commentsList);
                comments.addAll(threadedComments);
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }
            }
        });
    }

    private void setupSendComment() {
        btnSend.setOnClickListener(v -> {
            String text = edtComment.getText().toString().trim();
            if (text.isEmpty()) return;

            User user = UserManager.getUser(requireContext());
            String name = user != null ? user.getFullName() : "Bạn";
            String avatar = user != null ? user.getAvatarUrl() : "";
            
            // Tạo bình luận mới
            Comment newComment = new Comment();
            newComment.setCommentId("CMT_" + System.currentTimeMillis());
            newComment.setTargetId(currentReviewId);
            newComment.setTargetType(Comment.TargetType.REVIEW.name());
            newComment.setUserId(user != null ? user.getUserId() : "");
            newComment.setContent(text);
            newComment.setTimestamp(System.currentTimeMillis());
            newComment.setUserName(name);
            newComment.setUserAvatar(avatar);
            
            // Xử lý reply
            if (replyingToComment != null) {
                newComment.setParentCommentId(replyingToComment.getCommentId());
                newComment.setReplyToUserId(replyingToComment.getUserName());
            }
            
            // Thêm bình luận sử dụng ViewModel
            commentViewModel.addComment(newComment);
            
            // Reset reply state
            replyingToComment = null;
            edtComment.setText("");
            edtComment.setHint("Viết bình luận...");
            
            Toast.makeText(requireContext(), replyingToComment != null ? "Đã phản hồi!" : "Đã bình luận!", Toast.LENGTH_SHORT).show();
        });
    }
    
    /**
     * Tổ chức comments theo cấu trúc thread (parent comments trước, replies sau)
     */
    private List<Comment> organizeThreadedComments(List<Comment> flatComments) {
        List<Comment> result = new ArrayList<>();
        List<Comment> topLevelComments = new ArrayList<>();
        
        // Phân loại top-level và replies
        for (Comment comment : flatComments) {
            if (comment.getParentCommentId() == null || comment.getParentCommentId().isEmpty()) {
                topLevelComments.add(comment);
            }
        }
        
        // Sắp xếp top-level comments theo timestamp
        topLevelComments.sort((c1, c2) -> Long.compare(c2.getTimestamp(), c1.getTimestamp()));
        
        // Thêm top-level comments và replies của chúng
        for (Comment parent : topLevelComments) {
            result.add(parent);
            
            // Thêm replies của comment này
            for (Comment comment : flatComments) {
                if (parent.getCommentId().equals(comment.getParentCommentId())) {
                    result.add(comment);
                }
            }
        }
        
        return result;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}
