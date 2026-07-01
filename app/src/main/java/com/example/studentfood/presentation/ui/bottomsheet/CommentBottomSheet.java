package com.example.studentfood.presentation.ui.bottomsheet;

import android.os.Bundle;import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.data.repository.CommentRepository;
import com.example.studentfood.domain.model.Comment;
import com.example.studentfood.domain.model.Post;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.viewmodel.CommentViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.List;

/**
 * CommentBottomSheet - BottomSheet hiển thị bình luận nâng cao.
 * Hỗ trợ threaded comments (phản hồi tầng) và thụt lề (indentation).
 */
public class CommentBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_POST_ID = "post_id";
    private static final String ARG_POST_USER = "post_user";
    private static final String ARG_COMMENT_COUNT = "comment_count";

    private RecyclerView rvComments;
    private EditText edtComment;
    private ImageView btnSend;
    private ImageView imgAvatar;

    private CommentViewModel commentViewModel;
    private CommentRepository commentRepository;
    private List<Comment> comments = new ArrayList<>();
    private CommentAdapter adapter;
    private String currentPostId;
    private Comment replyingToComment = null;

    public static CommentBottomSheet newInstance(Post post) {
        CommentBottomSheet sheet = new CommentBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_POST_ID, post.getPostId());
        args.putString(ARG_POST_USER, post.getUserName());
        args.putInt(ARG_COMMENT_COUNT, post.getCommentCount());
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
        commentViewModel = new ViewModelProvider(requireActivity()).get(CommentViewModel.class);
        commentRepository = CommentRepository.getInstance();

        // Lấy post ID từ arguments
        currentPostId = getArguments() != null ? getArguments().getString(ARG_POST_ID, "") : "";
    }

    private void setupUI() {
        // Tải avatar người dùng hiện tại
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
                // Hiển thị bàn phím
                edtComment.post(() -> {
                    android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                            requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.showSoftInput(edtComment, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
                    }
                });
            }
        });
        rvComments.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvComments.setAdapter(adapter);
    }

    private void loadComments() {
        Log.d("CommentBottomSheet", "Đang tải bình luận cho bài viết: " + currentPostId);

        // Tải bình luận sử dụng ViewModel
        commentViewModel.loadCommentsByTarget(currentPostId, Comment.TargetType.POST);

        // Quan sát LiveData bình luận
        commentViewModel.getCommentsLiveData().observe(getViewLifecycleOwner(), commentsList -> {
            if (commentsList != null) {
                comments.clear();
                // Sắp xếp comments theo cấu trúc phân tầng (threaded)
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
            String name = user != null ? user.getFullName() : "Người dùng";
            String avatar = user != null ? user.getAvatarUrl() : "";

            // Tạo bình luận mới
            Comment newComment = new Comment();
            newComment.setCommentId("CMT_" + System.currentTimeMillis());
            newComment.setTargetId(currentPostId);
            newComment.setTargetType(Comment.TargetType.POST.name());
            newComment.setUserId(user != null ? user.getUserId() : "");
            newComment.setUserName(name);
            newComment.setUserAvatar(avatar);
            newComment.setContent(text);
            newComment.setTimestamp(System.currentTimeMillis());

            // Xử lý nếu là phản hồi
            if (replyingToComment != null) {
                newComment.setParentCommentId(replyingToComment.getCommentId());
                newComment.setReplyToUserId(replyingToComment.getUserName());
            }

            // Gửi bình luận qua ViewModel
            commentViewModel.addComment(newComment);

            // Reset trạng thái
            boolean wasReplying = (replyingToComment != null);
            replyingToComment = null;
            edtComment.setText("");
            edtComment.setHint("Viết bình luận...");

            Toast.makeText(requireContext(), wasReplying ? "Đã gửi phản hồi!" : "Đã gửi bình luận!", Toast.LENGTH_SHORT).show();
        });
    }

    /**
     * Tổ chức comments theo cấu trúc thread (parent comments trước, replies sau)
     */
    private List<Comment> organizeThreadedComments(List<Comment> flatComments) {
        List<Comment> result = new ArrayList<>();
        List<Comment> topLevelComments = new ArrayList<>();

        // Phân loại bình luận gốc và phản hồi
        for (Comment comment : flatComments) {
            if (comment.getParentCommentId() == null || comment.getParentCommentId().isEmpty()) {
                topLevelComments.add(comment);
            }
        }

        // Sắp xếp bình luận gốc mới nhất lên đầu
        topLevelComments.sort((c1, c2) -> Long.compare(c2.getTimestamp(), c1.getTimestamp()));

        // Thêm bình luận gốc và các phản hồi tương ứng
        for (Comment parent : topLevelComments) {
            result.add(parent);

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

    // ===================== ADAPTER ======================================
    static class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.VH> {
        private final List<Comment> list;

        CommentAdapter(List<Comment> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_comment_reply, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Comment comment = list.get(position);

            // Cài đặt thụt lề cho phản hồi
            int indentLevel = getIndentLevel(comment);
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) h.indentationSpace.getLayoutParams();
            params.width = indentLevel * 48; // 48dp cho mỗi cấp độ thụt lề
            h.indentationSpace.setLayoutParams(params);

            // Tên người dùng và nội dung
            h.txtUserName.setText(comment.getUserName() != null ? comment.getUserName() : "Nặc danh");

            // Xử lý thông tin phản hồi
            if (comment.getReplyToUserName() != null && !comment.getReplyToUserName().isEmpty()) {
                h.txtReplyInfo.setText("Trả lời " + comment.getReplyToUserName());
                h.txtReplyInfo.setVisibility(View.VISIBLE);

                android.text.SpannableString replyText = new android.text.SpannableString(comment.getReplyToUserName() + " " + comment.getContent());
                replyText.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0, comment.getReplyToUserName().length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                h.txtContent.setText(replyText);
            } else {
                h.txtReplyInfo.setVisibility(View.GONE);
                h.txtContent.setText(comment.getContent());
            }

            h.txtTime.setText(formatTime(comment.getTimestamp()));

            // Trạng thái nút Like
            String likeText = comment.isLiked() ? "Đã thích" : "Thích";
            if (comment.getLikeCount() > 0) {
                likeText += " (" + comment.getLikeCount() + ")";
            }
            h.btnLike.setText(likeText);
            h.btnLike.setTextColor(comment.isLiked() ?
                    h.btnLike.getContext().getResources().getColor(android.R.color.holo_blue_dark) :
                    h.btnLike.getContext().getResources().getColor(android.R.color.darker_gray));

            // Tải avatar người bình luận
            if (comment.getUserAvatar() != null && !comment.getUserAvatar().isEmpty()) {
                Glide.with(h.imgAvatar.getContext())
                        .load(comment.getUserAvatar())
                        .placeholder(R.drawable.ic_user)
                        .circleCrop()
                        .into(h.imgAvatar);
            }

            h.btnLike.setOnClickListener(v -> {
                comment.setLiked(!comment.isLiked());
                comment.setLikeCount(comment.isLiked() ?
                        comment.getLikeCount() + 1 :
                        Math.max(0, comment.getLikeCount() - 1));
                notifyItemChanged(position);
            });

            h.btnReply.setOnClickListener(v -> {
                if (callback != null) {
                    callback.onReplyClick(comment);
                }
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        private static String formatTime(long timestamp) {
            long now = System.currentTimeMillis();
            long diff = now - timestamp;

            if (diff < 60000) return "Vừa xong";
            if (diff < 3600000) return (diff / 60000) + " phút trước";
            if (diff < 86400000) return (diff / 3600000) + " giờ trước";
            return (diff / 86400000) + " ngày trước";
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView txtUserName, txtContent, txtTime, btnLike, btnReply, txtReplyInfo;
            ImageView imgAvatar, imgComment;
            View indentationSpace;

            VH(View v) {
                super(v);
                txtUserName = v.findViewById(R.id.txtUserName);
                txtContent = v.findViewById(R.id.txtContent);
                txtTime = v.findViewById(R.id.txtTime);
                btnLike = v.findViewById(R.id.btnLike);
                btnReply = v.findViewById(R.id.btnReply);
                txtReplyInfo = v.findViewById(R.id.txtReplyInfo);
                imgAvatar = v.findViewById(R.id.imgUserAvatar);
                imgComment = v.findViewById(R.id.imgComment);
                indentationSpace = v.findViewById(R.id.indentationSpace);
            }
        }

        private int getIndentLevel(Comment comment) {
            if (comment.getParentCommentId() == null || comment.getParentCommentId().isEmpty()) {
                return 0;
            }
            return 1; // Có thể mở rộng nếu muốn lồng nhiều cấp hơn
        }

        public interface CommentCallback {
            void onReplyClick(Comment comment);
        }

        private CommentCallback callback;

        public void setCallback(CommentCallback callback) {
            this.callback = callback;
        }
    }
}