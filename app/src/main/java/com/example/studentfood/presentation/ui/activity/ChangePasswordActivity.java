package com.example.studentfood.presentation.ui.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.studentfood.R;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.domain.usecase.ChangePasswordUseCase;
import com.example.studentfood.presentation.viewmodel.ChangePasswordViewModel;
import com.google.android.material.textfield.TextInputEditText;

public class ChangePasswordActivity extends AppCompatActivity {

    private TextInputEditText edtCurrentPassword;
    private TextInputEditText edtNewPassword;
    private TextInputEditText edtConfirmPassword;
    private View btnUpdatePassword;
    private ChangePasswordViewModel viewModel;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        currentUser = UserManager.getUser(this);
        viewModel = new ViewModelProvider(this).get(ChangePasswordViewModel.class);

        initViews();
        observeViewModel();
    }

    private void initViews() {
        TextView txtTitle = findViewById(R.id.txtTitle);
        if (txtTitle != null) txtTitle.setText("Doi mat khau");

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        edtCurrentPassword = findViewById(R.id.edtCurrentPassword);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);

        btnUpdatePassword = findViewById(R.id.btnUpdatePassword);
        btnUpdatePassword.setOnClickListener(v -> updatePassword());
    }

    private void observeViewModel() {
        viewModel.getLoading().observe(this, isLoading -> {
            if (btnUpdatePassword != null) {
                btnUpdatePassword.setEnabled(!Boolean.TRUE.equals(isLoading));
            }
        });

        viewModel.getChangePasswordResult().observe(this, this::handleChangePasswordResult);
    }

    private void updatePassword() {
        if (currentUser == null || UserManager.isGuest()) {
            Toast.makeText(this, "Ban can dang nhap de doi mat khau", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentPassword = getText(edtCurrentPassword);
        String newPassword = getText(edtNewPassword);
        String confirmPassword = getText(edtConfirmPassword);

        viewModel.changePassword(
                currentUser.getUserId(),
                currentPassword,
                newPassword,
                confirmPassword
        );
    }

    private void handleChangePasswordResult(ChangePasswordUseCase.Result result) {
        if (result == null) return;

        Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();

        if (result.isSuccess()) {
            currentUser.setPassword(getText(edtNewPassword));
            UserManager.setUser(this, currentUser);
            finish();
        }
    }

    private String getText(TextInputEditText editText) {
        return editText != null && editText.getText() != null
                ? editText.getText().toString().trim()
                : "";
    }
}
