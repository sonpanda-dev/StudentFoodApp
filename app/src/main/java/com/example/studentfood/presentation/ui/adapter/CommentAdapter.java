package com.example.studentfood.presentation.ui.adapter;

import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.domain.model.Comment;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * CommentAdapter được refactor theo chuẩn Clean Architecture & MVVM.
 * Dùng chung cho cả Post và Review.
 */
public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentVH> {

    private List<Comment> items = new ArrayList<>();
    private CommentCallback callback;

    public CommentAdapter() {}

    public CommentAdapter(List<Comment> comments) {
        this.items = new ArrayList<>(comments);
    }

    public interface CommentCallback {
        void onReplyClick(Comment comment);
        void onLikeClick(Comment comment);
    }

    public void setCallback(CommentCallback callback) {
        this.callback = callback;
    }

    public void setItems(List<Comment> newItems) {
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new CommentDiffCallback(this.items, newItems));
        this.items = new ArrayList<>(newItems);
        diffResult.dispatchUpdatesTo(this);
    }

    @NonNull
    @Override
    public CommentVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comment_reply, parent, false);
        return new CommentVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentVH holder, int position) {
        holder.bind(items.get(position), callback);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CommentVH extends RecyclerView.ViewHolder {
        private final TextView txtUserName, txtContent, txtTime, btnLike, btnReply, txtReplyInfo;
        private final ImageView imgAvatar, imgComment;
        private final View indentationSpace;

        CommentVH(View v) {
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

        void bind(Comment comment, CommentCallback callback) {
            // Logic thụt lề (48dp mỗi cấp)
            int indentLevel = (comment.getParentId() == null || comment.getParentId().isEmpty()) ? 0 : 1;
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) indentationSpace.getLayoutParams();
            float density = itemView.getResources().getDisplayMetrics().density;
            params.width = (int) (indentLevel * 48 * density);
            indentationSpace.setLayoutParams(params);

            // Thông tin người dùng
            txtUserName.setText(comment.getUserName() != null ? comment.getUserName() : "Người dùng");

            // Xử lý nội dung và thông tin phản hồi
            if (comment.getReplyToUserName() != null && !comment.getReplyToUserName().isEmpty()) {
                txtReplyInfo.setVisibility(View.VISIBLE);
                txtReplyInfo.setText(String.format("Trả lời %s", comment.getReplyToUserName()));

                SpannableString spannable = new SpannableString(comment.getReplyToUserName() + " " + comment.getContent());
                spannable.setSpan(new StyleSpan(Typeface.BOLD), 0, comment.getReplyToUserName().length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                txtContent.setText(spannable);
            } else {
                txtReplyInfo.setVisibility(View.GONE);
                txtContent.setText(comment.getContent());
            }

            // Thời gian (Sử dụng getCreatedAt() từ Content model)
            txtTime.setText(formatTime(comment.getCreatedAt()));

            // Trạng thái nút Like
            updateLikeState(comment);

            // Avatar
            Glide.with(imgAvatar.getContext())
                    .load(comment.getUserAvatar())
                    .placeholder(R.drawable.ic_user)
                    .circleCrop()
                    .into(imgAvatar);

            // Sự kiện - Ủy thác cho ViewModel thông qua listener
            btnLike.setOnClickListener(v -> {
                if (callback != null) callback.onLikeClick(comment);
            });

            btnReply.setOnClickListener(v -> {
                if (callback != null) callback.onReplyClick(comment);
            });
        }

        private void updateLikeState(Comment comment) {
            String likeText = comment.isLiked() ? "Đã thích" : "Thích";
            if (comment.getLikeCount() > 0) {
                likeText += " (" + comment.getLikeCount() + ")";
            }
            btnLike.setText(likeText);
            
            int colorRes = comment.isLiked() ? android.R.color.holo_blue_dark : android.R.color.darker_gray;
            btnLike.setTextColor(ContextCompat.getColor(itemView.getContext(), colorRes));
        }

        private String formatTime(long timestamp) {
            long now = System.currentTimeMillis();
            long diff = now - timestamp;
            if (diff < 60000) return "Vừa xong";
            if (diff < 3600000) return (diff / 60000) + " phút trước";
            if (diff < 86400000) return (diff / 3600000) + " giờ trước";
            return (diff / 86400000) + " ngày trước";
        }
    }

    /**
     * DiffUtil Callback để tối ưu hóa việc cập nhật danh sách bình luận.
     */
    private static class CommentDiffCallback extends DiffUtil.Callback {
        private final List<Comment> oldList;
        private final List<Comment> newList;

        CommentDiffCallback(List<Comment> oldList, List<Comment> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override public int getOldListSize() { return oldList.size(); }
        @Override public int getNewListSize() { return newList.size(); }

        @Override
        public boolean areItemsTheSame(int oldPos, int newPos) {
            return Objects.equals(oldList.get(oldPos).getId(), newList.get(newPos).getId());
        }

        @Override
        public boolean areContentsTheSame(int oldPos, int newPos) {
            Comment oldItem = oldList.get(oldPos);
            Comment newItem = newList.get(newPos);
            return oldItem.isLiked() == newItem.isLiked() &&
                    oldItem.getLikeCount() == newItem.getLikeCount() &&
                    Objects.equals(oldItem.getContent(), newItem.getContent());
        }
    }
}
