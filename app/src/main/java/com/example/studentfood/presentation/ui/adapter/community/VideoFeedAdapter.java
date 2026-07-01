package com.example.studentfood.presentation.ui.adapter.community;

import android.content.Context;
import android.net.Uri;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.domain.model.Post;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter cho Video Feed (TikTok style)
 * Tuân thủ Clean Architecture & MVVM: Logic xử lý đẩy về ViewModel qua Listener
 */
public class VideoFeedAdapter extends RecyclerView.Adapter<VideoFeedAdapter.VideoViewHolder> {

    private final Context context;
    private List<Post> list = new ArrayList<>();
    private OnVideoActionListener listener;

    public interface OnVideoActionListener {
        void onLikeClick(Post post, int position);
        void onCommentClick(Post post);
        void onShareClick(Post post);
        void onAvatarClick(Post post);
        void onFollowClick(Post post);
    }

    public VideoFeedAdapter(Context context) {
        this.context = context;
    }

    public VideoFeedAdapter(Context context, List<Post> posts) {
        this.context = context;
        this.list = new ArrayList<>(posts);
    }

    public void setOnVideoActionListener(OnVideoActionListener listener) {
        this.listener = listener;
    }

    public void setData(List<Post> newList) {
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new VideoDiffCallback(this.list, newList));
        this.list = new ArrayList<>(newList);
        diffResult.dispatchUpdatesTo(this);
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_video_feed, parent, false);
        return new VideoViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        Post post = list.get(position);
        holder.bind(post, listener);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    @Override
    public void onViewRecycled(@NonNull VideoViewHolder holder) {
        super.onViewRecycled(holder);
        holder.videoView.stopPlayback();
    }

    public class VideoViewHolder extends RecyclerView.ViewHolder {
        public VideoView videoView;
        ProgressBar pbVideo;
        ImageView imgAvatar, imgLike, btnFollow, imgMusicDisc, imgUserBadge, imgDoubleTapHeart;
        TextView txtUserName, txtCaption, txtLikeCount, txtCommentCount, txtShareCount, txtVideoLocation;
        LinearLayout btnLike, btnComment, btnShare, layoutLocation;

        public VideoViewHolder(@NonNull View v) {
            super(v);
            videoView = v.findViewById(R.id.videoView);
            pbVideo = v.findViewById(R.id.pbVideo);
            imgAvatar = v.findViewById(R.id.imgAvatar);
            imgLike = v.findViewById(R.id.imgLike);
            btnFollow = v.findViewById(R.id.btnFollow);
            imgMusicDisc = v.findViewById(R.id.imgMusicDisc);
            imgUserBadge = v.findViewById(R.id.imgUserBadge);
            imgDoubleTapHeart = v.findViewById(R.id.imgDoubleTapHeart);
            txtUserName = v.findViewById(R.id.txtUserName);
            txtCaption = v.findViewById(R.id.txtCaption);
            txtLikeCount = v.findViewById(R.id.txtLikeCount);
            txtCommentCount = v.findViewById(R.id.txtCommentCount);
            txtShareCount = v.findViewById(R.id.txtShareCount);
            txtVideoLocation = v.findViewById(R.id.txtVideoLocation);
            btnLike = v.findViewById(R.id.btnLike);
            btnComment = v.findViewById(R.id.btnComment);
            btnShare = v.findViewById(R.id.btnShare);
            layoutLocation = v.findViewById(R.id.layoutLocation);
        }

        void bind(Post post, OnVideoActionListener listener) {
            // User info
            txtUserName.setText(String.format("@%s", post.getUserName()));
            txtCaption.setText(post.getContent());
            
            // Stats
            txtLikeCount.setText(formatCount(post.getLikeCount()));
            txtCommentCount.setText(formatCount(post.getCommentCount()));
            txtShareCount.setText(formatCount(post.getShareCount()));

            // Location
            if (post.getLocation() != null && !post.getLocation().isEmpty()) {
                layoutLocation.setVisibility(View.VISIBLE);
                txtVideoLocation.setText(post.getLocation());
            } else {
                layoutLocation.setVisibility(View.GONE);
            }

            // Avatar & Badge
            Glide.with(context)
                    .load(post.getUserAvatar())
                    .placeholder(R.drawable.ic_user)
                    .circleCrop()
                    .into(imgAvatar);

            imgAvatar.setOnClickListener(v -> {
                if (listener != null) listener.onAvatarClick(post);
            });

            if (post.getUserBadge() != null && !post.getUserBadge().isEmpty()) {
                imgUserBadge.setVisibility(View.VISIBLE);
                // logic hiển thị icon tương ứng với badge name
                if ("Sinh viên chính hiệu".equals(post.getUserBadge())) {
                    imgUserBadge.setImageResource(R.drawable.ic_badge_student);
                }
            } else {
                imgUserBadge.setVisibility(View.GONE);
            }

            // Follow button
            btnFollow.setOnClickListener(v -> {
                if (listener != null) listener.onFollowClick(post);
            });

            // Music Animation
            Animation rotate = AnimationUtils.loadAnimation(context, R.anim.rotate_music_disc);
            imgMusicDisc.startAnimation(rotate);

            // Video Source (Lấy từ bảng Image - logic nằm trong Content.getVideoUrl)
            String videoUrl = post.getVideoUrl();
            if (videoUrl != null) {
                pbVideo.setVisibility(View.VISIBLE);
                videoView.setVideoURI(Uri.parse(videoUrl));
                videoView.setOnPreparedListener(mp -> {
                    pbVideo.setVisibility(View.GONE);
                    mp.setLooping(true);
                    mp.setVolume(1f, 1f);
                });
                videoView.setOnErrorListener((mp, what, extra) -> {
                    pbVideo.setVisibility(View.GONE);
                    return true;
                });
            }

            // Interaction
            updateLikeUI(post.isLiked());

            setupGestures(post, listener);

            btnLike.setOnClickListener(v -> {
                if (listener != null) listener.onLikeClick(post, getBindingAdapterPosition());
            });

            btnComment.setOnClickListener(v -> {
                if (listener != null) listener.onCommentClick(post);
            });

            btnShare.setOnClickListener(v -> {
                if (listener != null) listener.onShareClick(post);
            });
        }

        private void setupGestures(Post post, OnVideoActionListener listener) {
            GestureDetector gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onSingleTapConfirmed(MotionEvent e) {
                    if (videoView.isPlaying()) videoView.pause();
                    else videoView.start();
                    return true;
                }

                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    if (!post.isLiked() && listener != null) {
                        listener.onLikeClick(post, getBindingAdapterPosition());
                    }
                    showHeartAnimation(imgDoubleTapHeart);
                    return true;
                }
            });

            videoView.setOnTouchListener((v, event) -> {
                gestureDetector.onTouchEvent(event);
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    v.performClick();
                }
                return true;
            });
        }

        private void updateLikeUI(boolean isLiked) {
            if (isLiked) {
                imgLike.setImageResource(R.drawable.ic_like_filled);
                imgLike.setColorFilter(ContextCompat.getColor(context, R.color.red));
            } else {
                imgLike.setImageResource(R.drawable.ic_like);
                imgLike.clearColorFilter();
            }
        }
    }

    private void showHeartAnimation(ImageView imgHeart) {
        imgHeart.setVisibility(View.VISIBLE);
        imgHeart.setScaleX(0.5f);
        imgHeart.setScaleY(0.5f);
        imgHeart.setAlpha(1f);

        imgHeart.animate()
                .scaleX(1.2f)
                .scaleY(1.2f)
                .setDuration(200)
                .withEndAction(() -> imgHeart.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .alpha(0f)
                        .setDuration(300)
                        .setStartDelay(300)
                        .withEndAction(() -> imgHeart.setVisibility(View.GONE))
                        .start()).start();
    }

    private String formatCount(int count) {
        if (count >= 1000000) return String.format(Locale.getDefault(), "%.1fM", count / 1000000.0);
        if (count >= 1000) return String.format(Locale.getDefault(), "%.1fK", count / 1000.0);
        return String.valueOf(count);
    }

    private static class VideoDiffCallback extends DiffUtil.Callback {
        private final List<Post> oldList;
        private final List<Post> newList;

        public VideoDiffCallback(List<Post> oldList, List<Post> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override
        public int getOldListSize() { return oldList.size(); }
        @Override
        public int getNewListSize() { return newList.size(); }

        @Override
        public boolean areItemsTheSame(int oldPos, int newPos) {
            return oldList.get(oldPos).getId().equals(newList.get(newPos).getId());
        }

        @Override
        public boolean areContentsTheSame(int oldPos, int newPos) {
            Post oldPost = oldList.get(oldPos);
            Post newPost = newList.get(newPos);
            return oldPost.getLikeCount() == newPost.getLikeCount() &&
                   oldPost.isLiked() == newPost.isLiked() &&
                   oldPost.getCommentCount() == newPost.getCommentCount();
        }
    }
}
