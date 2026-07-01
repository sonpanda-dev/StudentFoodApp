package com.example.studentfood.presentation.ui.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.studentfood.R;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.domain.model.Promotion;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.viewmodel.CreateVoucherViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

public class CreateVoucherActivity extends AppCompatActivity {

    private TextInputEditText edtVoucherName;
    private TextInputEditText edtVoucherCodeInput;
    private TextInputEditText edtDiscountPercent;
    private TextInputEditText edtQuantity;
    private TextInputEditText edtExpiryDate;
    private MaterialButton btnConfirm;
    private CreateVoucherViewModel viewModel;
    private String restaurantId;

    private Calendar selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_voucher);

        viewModel = new ViewModelProvider(this).get(CreateVoucherViewModel.class);
        selectedDate = Calendar.getInstance();
        restaurantId = getIntent().getStringExtra("restaurant_id");

        initViews();
        setupDatePicker();
        observeViewModel();
    }

    private void initViews() {
        // Setup toolbar
        TextView txtTitle = findViewById(R.id.txtTitle);
        if (txtTitle != null) {
            txtTitle.setText("Tạo Voucher");
        }

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Get input fields
        edtVoucherName = findViewById(R.id.edtVoucherName);
        edtVoucherCodeInput = findViewById(R.id.edtVoucherCodeInput);
        edtDiscountPercent = findViewById(R.id.edtDiscountPercent);
        edtQuantity = findViewById(R.id.edtQuantity);
        edtExpiryDate = findViewById(R.id.edtExpiryDate);
        btnConfirm = findViewById(R.id.btnConfirm);

        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> createVoucher());
        }
    }

    private void setupDatePicker() {
        if (edtExpiryDate != null) {
            edtExpiryDate.setOnClickListener(v -> showDatePicker());
            edtExpiryDate.setFocusable(false);
            edtExpiryDate.setClickable(true);
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year1, month1, dayOfMonth) -> {
                    selectedDate.set(year1, month1, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    edtExpiryDate.setText(sdf.format(selectedDate.getTime()));
                },
                year, month, day
        );

        // Set minimum date to today
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void createVoucher() {
        // Validate inputs
        String voucherName = edtVoucherName != null ? edtVoucherName.getText().toString().trim() : "";
        String voucherCode = edtVoucherCodeInput != null ? edtVoucherCodeInput.getText().toString().trim() : "";
        String discountPercentStr = edtDiscountPercent != null ? edtDiscountPercent.getText().toString().trim() : "";
        String quantityStr = edtQuantity != null ? edtQuantity.getText().toString().trim() : "";
        String expiryDateStr = edtExpiryDate != null ? edtExpiryDate.getText().toString().trim() : "";

        if (voucherName.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên chương trình", Toast.LENGTH_SHORT).show();
            return;
        }

        if (voucherCode.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mã code", Toast.LENGTH_SHORT).show();
            return;
        }

        if (discountPercentStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mức giảm", Toast.LENGTH_SHORT).show();
            return;
        }

        if (quantityStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số lượng", Toast.LENGTH_SHORT).show();
            return;
        }

        if (expiryDateStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ngày hết hạn", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double discountValue = Double.parseDouble(discountPercentStr);
            int quantity = Integer.parseInt(quantityStr);

            if (discountValue <= 0 || discountValue > 100) {
                Toast.makeText(this, "Mức giảm phải từ 1% đến 100%", Toast.LENGTH_SHORT).show();
                return;
            }

            if (quantity <= 0) {
                Toast.makeText(this, "Số lượng phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get current user
            User currentUser = UserManager.getUser(this);
            String userId = currentUser != null ? currentUser.getUserId() : "ADMIN";

            // Create Promotion object
            String promoId = "PROMO_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            Promotion promotion = new Promotion();
            promotion.setPromoId(promoId);
            promotion.setRefId(restaurantId != null ? restaurantId : "");
            promotion.setRefType(restaurantId != null ? Promotion.PromoRefType.PLACE : Promotion.PromoRefType.PLACE);
            promotion.setTitle(voucherName);
            promotion.setDescription(voucherName);
            promotion.setDiscountValue(discountValue);
            promotion.setDiscountType(Promotion.DiscountType.PERCENT);
            promotion.setStartDate(System.currentTimeMillis());
            promotion.setEndDate(selectedDate.getTimeInMillis());
            promotion.setActive(true);
            promotion.setPromoCode(voucherCode.toUpperCase());
            promotion.setQuantity(quantity);
            promotion.setCreatedAt(System.currentTimeMillis());
            promotion.setUpdatedAt(System.currentTimeMillis());
            promotion.setCreatedBy(userId);

            // Use ViewModel to save
            viewModel.createVoucher(promotion);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Vui lòng nhập số hợp lệ", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Có lỗi xảy ra: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(this, isLoading -> {
            // Show/hide loading indicator if needed
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getSuccess().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Tạo voucher thành công!", Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }
}
