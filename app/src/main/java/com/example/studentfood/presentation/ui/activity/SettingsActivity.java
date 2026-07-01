package com.example.studentfood.presentation.ui.activity;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.studentfood.R;
import com.example.studentfood.databinding.ActivitySettingsBinding;

public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initViews();
    }

    private void initViews() {
        // Toolbar setup
        TextView txtTitle = findViewById(R.id.txtTitle);
        if (txtTitle != null) {
            txtTitle.setText(getString(R.string.title_settings));
        }
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Setup menu items
        setupMenuItem(binding.menuChangePassword.getRoot(), R.drawable.ic_lock, getString(R.string.menu_change_password));
        setupMenuItem(binding.menuPrivacy.getRoot(), R.drawable.ic_policy, getString(R.string.menu_privacy_policy));
        setupMenuItem(binding.menuFeedback.getRoot(), R.drawable.ic_feedback, getString(R.string.menu_feedback));
        setupMenuItem(binding.menuAbout.getRoot(), R.drawable.ic_info, getString(R.string.menu_about));

        binding.menuChangePassword.getRoot().setOnClickListener(v -> {
            startActivity(new android.content.Intent(this, ChangePasswordActivity.class));
        });

        binding.menuPrivacy.getRoot().setOnClickListener(v -> {
            startActivity(new android.content.Intent(this, TermsPolicyActivity.class));
        });

        binding.menuFeedback.getRoot().setOnClickListener(v -> {
            startActivity(new android.content.Intent(this, FeedbackActivity.class));
        });

        binding.menuAbout.getRoot().setOnClickListener(v -> {
            startActivity(new android.content.Intent(this, AboutActivity.class));
        });
    }

    private void setupMenuItem(android.view.View view, int iconRes, String title) {
        android.widget.ImageView icon = view.findViewById(R.id.imgMenuIcon);
        android.widget.TextView txtTitle = view.findViewById(R.id.tvMenuTitle);
        if (icon != null) icon.setImageResource(iconRes);
        if (txtTitle != null) txtTitle.setText(title);
    }
}
