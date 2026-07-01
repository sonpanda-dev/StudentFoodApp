package com.example.studentfood.presentation.ui.activity;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentfood.R;
import com.example.studentfood.databinding.ActivityActivityHistoryBinding;
import com.google.android.material.tabs.TabLayoutMediator;

public class ActivityHistoryActivity extends AppCompatActivity {

    private ActivityActivityHistoryBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
        setupTabs();
    }

    private void setupToolbar() {
        TextView txtTitle = findViewById(R.id.txtTitle);
        if (txtTitle != null) {
            txtTitle.setText(R.string.menu_activity_history);
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void setupTabs() {
        String[] titles = {
                "Bài đăng",
                "Bình luận",
                "Đã lưu"
        };

        new TabLayoutMediator(
                binding.tabHistory.tabLayout,
                binding.viewPagerHistory,
                (tab, position) -> tab.setText(titles[position])
        ).attach();
    }
}