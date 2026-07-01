package com.example.studentfood.presentation.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentfood.R;
import com.example.studentfood.domain.model.Notification;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.ui.adapter.community.NotificationAdapter;
import com.example.studentfood.presentation.viewmodel.NotificationViewModel;
import com.example.studentfood.utils.SharedPrefsHelper;

import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    private RecyclerView rvNotification;
    private View layoutEmpty;

    private NotificationAdapter adapter;
    private NotificationViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        viewModel = new ViewModelProvider(this).get(NotificationViewModel.class);

        initView();
        setupHeader();
        setupRecycler();
        observeViewModel();
        viewModel.init(resolveCurrentUserId());
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.refresh();
    }

    private void initView() {
        ImageView btnBack = findViewById(R.id.btnBack);
        TextView txtTitle = findViewById(R.id.txtTitle);
        rvNotification = findViewById(R.id.rvNotification);
        layoutEmpty = findViewById(R.id.layoutEmpty);

        if (txtTitle != null) txtTitle.setText("Thông báo");
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        rvNotification.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupHeader() {
        // Header handled in initView
    }

    private void setupRecycler() {
        adapter = new NotificationAdapter(this, new ArrayList<>());

        adapter.setOnItemClickListener(new NotificationAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Notification noti) {
                viewModel.markAsRead(noti.getNotificationId());
                openDetail(noti);
            }

            @Override
            public void onArrowClick(Notification noti) {
                viewModel.markAsRead(noti.getNotificationId());
                openDetail(noti);
            }

            @Override
            public void onLongClick(Notification noti) {
                showDeleteConfirmDialog(noti);
            }
        });

        rvNotification.setAdapter(adapter);

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) return;
                List<Notification> current = adapter.getCurrentList();
                if (position < 0 || position >= current.size()) {
                    adapter.notifyItemChanged(position);
                    return;
                }
                viewModel.deleteNotification(current.get(position).getNotificationId());
            }
        });
        itemTouchHelper.attachToRecyclerView(rvNotification);
    }

    private void observeViewModel() {
        viewModel.getNotifications().observe(this, this::renderNotifications);

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderNotifications(List<Notification> notifications) {
        List<Notification> data = notifications != null ? notifications : new ArrayList<>();
        adapter.updateData(data);

        if (data.isEmpty()) {
            if (layoutEmpty != null) layoutEmpty.setVisibility(View.VISIBLE);
            rvNotification.setVisibility(View.GONE);
        } else {
            if (layoutEmpty != null) layoutEmpty.setVisibility(View.GONE);
            rvNotification.setVisibility(View.VISIBLE);
        }
    }

    private String resolveCurrentUserId() {
        User user = SharedPrefsHelper.getCurrentUser(this);
        if (user != null && user.getUserId() != null && !user.getUserId().isEmpty()) {
            return user.getUserId();
        }
        return "USER_SON_PANDA";
    }

    private void openDetail(Notification noti) {
        Intent intent = new Intent(this, DetailNotificationActivity.class);
        intent.putExtra("notification_id", noti.getNotificationId());
        intent.putExtra("title", noti.getTitle());
        intent.putExtra("content", noti.getContent());
        intent.putExtra("time", noti.getSendDate());
        startActivity(intent);
    }

    private void showDeleteConfirmDialog(Notification noti) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa thông báo")
                .setMessage("Bạn có chắc chắn muốn xóa thông báo này?")
                .setPositiveButton("Xóa", (dialog, which) ->
                        viewModel.deleteNotification(noti.getNotificationId()))
                .setNegativeButton("Hủy", null)
                .show();
    }
}
