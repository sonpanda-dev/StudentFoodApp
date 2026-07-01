package com.example.studentfood.presentation.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentfood.R;
import com.example.studentfood.data.repository.PostRepository;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.domain.model.Post;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.ui.adapter.community.PostAdapter;

import java.util.ArrayList;
import java.util.List;

public class SavedPostsFragment extends Fragment {

    private PostAdapter adapter;
    private PostRepository postRepository;

    public SavedPostsFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_community_post, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        postRepository = PostRepository.getInstance(requireContext());
        
        RecyclerView rv = view.findViewById(R.id.rvPosts);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        
        adapter = new PostAdapter(requireContext(), new ArrayList<>());
        rv.setAdapter(adapter);
        
        loadSavedPosts();
    }

    private void loadSavedPosts() {
        new Thread(() -> {
            try {
                User currentUser = UserManager.getUser(requireContext());
                if (currentUser == null) {
                    requireActivity().runOnUiThread(() -> adapter.setData(new ArrayList<>()));
                    return;
                }

                String userId = currentUser.getUserId();
                List<Post> savedPosts = postRepository.getByUser(userId);
                
                requireActivity().runOnUiThread(() -> {
                    adapter.setData(savedPosts);
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSavedPosts();
    }
}
