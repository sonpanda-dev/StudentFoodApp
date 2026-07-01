package com.example.studentfood.presentation.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.studentfood.R;
import com.example.studentfood.data.repository.PostRepository;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.domain.model.Post;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.ui.adapter.community.VideoFeedAdapter;

import java.util.ArrayList;
import java.util.List;

public class SavedVideosFragment extends Fragment {

    private VideoFeedAdapter adapter;
    private PostRepository postRepository;

    public SavedVideosFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_community_video, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        postRepository = PostRepository.getInstance(requireContext());
        
        ViewPager2 vp = view.findViewById(R.id.vpVideos);
        vp.setOffscreenPageLimit(1);
        
        adapter = new VideoFeedAdapter(requireContext(), new ArrayList<>());
        vp.setAdapter(adapter);
        
        loadSavedVideos();
    }

    private void loadSavedVideos() {
        new Thread(() -> {
            try {
                User currentUser = UserManager.getUser(requireContext());
                if (currentUser == null) {
                    requireActivity().runOnUiThread(() -> adapter.setData(new ArrayList<>()));
                    return;
                }

                String userId = currentUser.getUserId();
                
                // Load posts by user and filter those with video URLs
                List<Post> allPosts = postRepository.getByUser(userId);
                List<Post> videoPosts = new ArrayList<>();
                
                for (Post post : allPosts) {
                    if (post.getVideoUrl() != null && !post.getVideoUrl().isEmpty()) {
                        videoPosts.add(post);
                    }
                }
                
                requireActivity().runOnUiThread(() -> {
                    adapter.setData(videoPosts);
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSavedVideos();
    }
}
