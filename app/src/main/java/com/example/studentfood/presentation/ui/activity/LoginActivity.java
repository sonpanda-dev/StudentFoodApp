package com.example.studentfood.presentation.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.studentfood.R;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.viewmodel.UserViewModel;

public class LoginActivity extends AppCompatActivity {

    private EditText edtUsername, edtPassword;
    private FrameLayout btnLogin, btnGuest;
    private TextView tvRegister, tvLoginTitle, tvForgotPassword;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Kiểm tra xem đã đăng nhập trước đó chưa
        if (UserManager.getUser(this) != null) {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        initViews();
        initViewModel();
        setupObservers();
        setupEvents();
    }

    private void initViews() {
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        btnGuest = findViewById(R.id.btnGuest);
        tvLoginTitle = findViewById(R.id.tvLoginTitle);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
    }

    private void initViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
    }

    private void setupObservers() {
        userViewModel.getLoginSuccess().observe(this, success -> {
            if (success != null && success) {
                User loggedUser = userViewModel.getCurrentUser().getValue();

                if (loggedUser != null) {
                    UserManager.setUser(this, loggedUser);

                    Toast.makeText(this, "Chào mừng " + loggedUser.getFullName(), Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });

        userViewModel.getResetUser().observe(this, user -> {
            if (user != null) {
                showResetSuccessDialog(user);
            }
        });

        userViewModel.getErrorMessage().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupEvents() {
        btnLogin.setOnClickListener(v -> {
            String user = edtUsername.getText().toString().trim();
            String pass = edtPassword.getText().toString().trim();
            userViewModel.login(user, pass);
        });

        btnGuest.setOnClickListener(v -> {
            UserManager.clear(this);

            Toast.makeText(this, "Chào mừng bạn đến với chế độ khách!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("IS_GUEST", true);
            startActivity(intent);
            finish();
        });

        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());

        if (tvLoginTitle != null) {
            tvLoginTitle.setOnClickListener(v ->
                    startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
        }
    }

    private void showForgotPasswordDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        android.view.View view = android.view.LayoutInflater.from(this).inflate(R.layout.dialog_login_forgot_password, null);
        builder.setView(view);

        android.app.AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        EditText edtEmail = view.findViewById(R.id.edtForgotEmail);
        android.widget.Button btnCancel = view.findViewById(R.id.btnCancel);
        android.widget.Button btnSubmit = view.findViewById(R.id.btnSubmit);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSubmit.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            if (email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập email", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }

            userViewModel.findUserByEmail(email);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showResetSuccessDialog(User user) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        android.view.View view = android.view.LayoutInflater.from(this).inflate(R.layout.dialog_login_reset_success, null);
        builder.setView(view);

        android.app.AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextView tvUser = view.findViewById(R.id.tvResultUsername);
        TextView tvPass = view.findViewById(R.id.tvResultPassword);
        android.view.View btnDone = view.findViewById(R.id.btnDone);

        tvUser.setText(user.getUsername());
        tvPass.setText(user.getPassword());

        btnDone.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
}
