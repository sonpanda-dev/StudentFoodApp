package com.example.studentfood.presentation.ui.activity;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.studentfood.R;
import com.example.studentfood.databinding.ActivityTermsPolicyBinding;

public class TermsPolicyActivity extends AppCompatActivity {

    private ActivityTermsPolicyBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTermsPolicyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
    }

    private void setupToolbar() {
        if (binding.layoutToolbar.txtTitle != null) {
            binding.layoutToolbar.txtTitle.setText(getString(R.string.title_terms));
        }
        binding.layoutToolbar.btnBack.setOnClickListener(v -> finish());
    }
}
