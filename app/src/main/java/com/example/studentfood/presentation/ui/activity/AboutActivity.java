package com.example.studentfood.presentation.ui.activity;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.studentfood.R;
import com.example.studentfood.databinding.ActivityAboutBinding;

public class AboutActivity extends AppCompatActivity {

    private ActivityAboutBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAboutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
        displayAppVersion();
        setupMenuItems();
    }

    private void setupToolbar() {
        if (binding.layoutToolbar.txtTitle != null) {
            binding.layoutToolbar.txtTitle.setText(getString(R.string.menu_about));
        }
        binding.layoutToolbar.btnBack.setOnClickListener(v -> finish());
    }

    private void displayAppVersion() {
        try {
            String versionName = getPackageManager()
                    .getPackageInfo(getPackageName(), 0).versionName;
            binding.txtVersion.setText(getString(R.string.about_version, versionName));
        } catch (Exception e) {
            binding.txtVersion.setText(getString(R.string.about_version, "1.0.0"));
        }
    }

    private void setupMenuItems() {
        // Cấu hình Điều khoản sử dụng
        binding.menuTerms.tvMenuTitle.setText(getString(R.string.title_terms));
        binding.menuTerms.imgMenuIcon.setImageResource(R.drawable.ic_policy);
        binding.menuTerms.getRoot().setOnClickListener(v -> {
            startActivity(new android.content.Intent(this, TermsPolicyActivity.class));
        });

        // Cấu hình Chính sách bảo mật
        binding.menuPolicyDetail.tvMenuTitle.setText(getString(R.string.menu_privacy_policy));
        binding.menuPolicyDetail.imgMenuIcon.setImageResource(R.drawable.ic_lock);
        binding.menuPolicyDetail.getRoot().setOnClickListener(v -> {
            startActivity(new android.content.Intent(this, TermsPolicyActivity.class));
        });

        // Cấu hình Trang web
        binding.menuWebsite.tvMenuTitle.setText(getString(R.string.title_website));
        binding.menuWebsite.imgMenuIcon.setImageResource(R.drawable.ic_global);
        binding.menuWebsite.getRoot().setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW);
            intent.setData(android.net.Uri.parse("https://studentfood-ptithcm.web.app"));
            startActivity(intent);
        });
    }
}
