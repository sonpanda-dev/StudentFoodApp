package com.example.studentfood.presentation.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentfood.R;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.repository.ChatRepositoryImpl;
import com.example.studentfood.domain.model.ChatPreview;
import com.example.studentfood.domain.usecase.GetChatPreviewsUseCase;
import com.example.studentfood.presentation.ui.adapter.ChatListAdapter;
import com.example.studentfood.presentation.viewmodel.ChatListViewModel;
import com.example.studentfood.utils.SharedPrefsHelper;

import java.util.ArrayList;
import java.util.List;

public class ChatListActivity extends AppCompatActivity {

    private RecyclerView rvChatList;
    private ChatListAdapter adapter;
    private final List<ChatPreview> chatPreviewList = new ArrayList<>();
    private ChatListViewModel viewModel;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        setupDependencies();
        initData();
        initToolbar();
        initRecyclerView();
        observeViewModel();
    }

    private void setupDependencies() {
        AppDatabase db = AppDatabase.getInstance(this);
        ChatRepositoryImpl repository = new ChatRepositoryImpl(
                db.messageDao(),
                db.conversationDao(),
                db.conversationMemberDao(),
                db.userDao()
        );
        GetChatPreviewsUseCase getChatPreviewsUseCase = new GetChatPreviewsUseCase(repository);

        viewModel = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new ChatListViewModel(getChatPreviewsUseCase);
            }
        }).get(ChatListViewModel.class);
    }

    private void initData() {
        com.example.studentfood.domain.model.User user = SharedPrefsHelper.getCurrentUser(this);
        currentUserId = (user != null) ? user.getUserId() : "me";
    }

    private void initToolbar() {
        TextView tvTitle = findViewById(R.id.txtTitle);
        ImageView btnBack = findViewById(R.id.btnBack);

        if (tvTitle != null) tvTitle.setText("Tin nhắn");
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
    }

    private void initRecyclerView() {
        rvChatList = findViewById(R.id.rvChatList);
        adapter = new ChatListAdapter(chatPreviewList, chat -> {
            Intent intent = new Intent(this, ChatDetailActivity.class);
            intent.putExtra("USER_ID", chat.getUserId());
            intent.putExtra("USER_NAME", chat.getUserName());
            startActivity(intent);
        });
        rvChatList.setLayoutManager(new LinearLayoutManager(this));
        rvChatList.setAdapter(adapter);
    }

    private void observeViewModel() {
        viewModel.getChatPreviews(currentUserId).observe(this, previews -> {
            chatPreviewList.clear();
            if (previews == null || previews.isEmpty()) {
                chatPreviewList.add(new ChatPreview(
                        "admin_01",
                        "Hệ thống Student Food",
                        "",
                        "Chào mừng bạn đến với ứng dụng!",
                        System.currentTimeMillis(),
                        1
                ));
            } else {
                chatPreviewList.addAll(previews);
            }
            adapter.notifyDataSetChanged();
        });
    }
}
