package com.example.studentfood.presentation.ui.activity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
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
import com.example.studentfood.domain.model.Message;
import com.example.studentfood.domain.usecase.GetMessagesUseCase;
import com.example.studentfood.domain.usecase.SendMessageUseCase;
import com.example.studentfood.presentation.ui.adapter.MessageAdapter;
import com.example.studentfood.presentation.viewmodel.ChatViewModel;
import com.example.studentfood.utils.SharedPrefsHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * ChatDetailActivity: Màn hình chi tiết cuộc hội thoại.
 * Đã refactor theo mô hình MVVM và Clean Architecture.
 */
public class ChatDetailActivity extends AppCompatActivity {

    private RecyclerView rvMessages;
    private MessageAdapter adapter;
    private final List<Message> messageList = new ArrayList<>();
    private EditText edtMessage;
    private ImageButton btnSend;
    
    private ChatViewModel viewModel;
    private String currentUserId;
    private String receiverId;
    private String receiverName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_detail);

        initData();
        setupDependencies();
        initViews();
        observeViewModel();
    }

    private void initData() {
        com.example.studentfood.domain.model.User user = SharedPrefsHelper.getCurrentUser(this);
        currentUserId = (user != null) ? user.getUserId() : "me";

        receiverId = getIntent().getStringExtra("USER_ID");
        receiverName = getIntent().getStringExtra("USER_NAME");
    }

    private void setupDependencies() {
        AppDatabase db = AppDatabase.getInstance(this);
        ChatRepositoryImpl repository = new ChatRepositoryImpl(
                db.messageDao(),
                db.conversationDao(),
                db.conversationMemberDao(),
                db.userDao()
        );

        GetMessagesUseCase getMessagesUseCase = new GetMessagesUseCase(repository);
        SendMessageUseCase sendMessageUseCase = new SendMessageUseCase(repository);

        viewModel = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new ChatViewModel(getMessagesUseCase, sendMessageUseCase);
            }
        }).get(ChatViewModel.class);
    }

    private void initViews() {
        TextView tvName = findViewById(R.id.tvChatNameToolbar);
        ImageView btnBack = findViewById(R.id.btnBackChat);
        edtMessage = findViewById(R.id.edtChatMessage);
        btnSend = findViewById(R.id.btnSendChat);

        tvName.setText(receiverName != null ? receiverName : "Chat");
        btnBack.setOnClickListener(v -> finish());

        rvMessages = findViewById(R.id.rvMessages);
        adapter = new MessageAdapter(messageList, currentUserId);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvMessages.setLayoutManager(layoutManager);
        rvMessages.setAdapter(adapter);

        btnSend.setOnClickListener(v -> {
            String content = edtMessage.getText().toString().trim();
            if (!content.isEmpty()) {
                viewModel.sendMessage(currentUserId, receiverId, content);
                edtMessage.setText("");
                
                // Giả lập phản hồi tự động sau 1.5s (Mock behavior)
                rvMessages.postDelayed(() -> {
                    viewModel.sendMockReply(receiverId, currentUserId, "Cảm ơn bạn đã liên hệ! Chúng tôi sẽ phản hồi sớm.");
                }, 1500);
            }
        });
    }

    private void observeViewModel() {
        viewModel.getMessages(currentUserId, receiverId).observe(this, messages -> {
            if (messages != null) {
                messageList.clear();
                messageList.addAll(messages);
                adapter.notifyDataSetChanged();
                if (!messageList.isEmpty()) {
                    rvMessages.scrollToPosition(messageList.size() - 1);
                }
            }
        });
    }
}
