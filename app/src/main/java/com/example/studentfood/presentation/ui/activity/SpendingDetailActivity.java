package com.example.studentfood.presentation.ui.activity;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.studentfood.R;

public class SpendingDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spending_detail);
        
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}
