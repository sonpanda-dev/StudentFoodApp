package com.example.studentfood.presentation.ui.activity;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.studentfood.R;
import com.example.studentfood.databinding.ActivityFaqBinding;

public class FAQActivity extends AppCompatActivity {

    private ActivityFaqBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFaqBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        TextView txtTitle = findViewById(R.id.txtTitle);
        if (txtTitle != null) {
            txtTitle.setText("FAQ");
        }
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}
