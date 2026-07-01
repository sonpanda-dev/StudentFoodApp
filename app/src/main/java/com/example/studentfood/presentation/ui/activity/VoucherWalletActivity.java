package com.example.studentfood.presentation.ui.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentfood.R;
import com.example.studentfood.databinding.ActivityVoucherWalletBinding;
import com.google.android.material.textfield.TextInputEditText;

public class VoucherWalletActivity extends AppCompatActivity {

    private ActivityVoucherWalletBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVoucherWalletBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
        setupRecyclerView();
        setupListeners();
    }

    private void setupToolbar() {
        if (binding.includeToolbar != null) {
            binding.includeToolbar.txtTitle.setText("Ví Voucher");
            binding.includeToolbar.btnBack.setOnClickListener(v -> finish());
        }
    }

    private void setupRecyclerView() {
        // To be implemented: set adapter for rvVouchers
    }

    private void setupListeners() {
        binding.btnApplyVoucher.setOnClickListener(v -> {
            String code = binding.edtVoucherCode.getText() != null ? 
                    binding.edtVoucherCode.getText().toString() : "";
            // To be implemented: logic to apply voucher
        });
    }
}
