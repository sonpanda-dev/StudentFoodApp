package com.example.studentfood.presentation.ui.activity;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.example.studentfood.databinding.DialogRegisterSuccessBinding;

import java.io.OutputStream;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.studentfood.R;
import com.example.studentfood.databinding.ActivityRegisterBinding;
import com.example.studentfood.domain.model.Admin;
import com.example.studentfood.domain.model.Owner;
import com.example.studentfood.domain.model.RegisterData;
import com.example.studentfood.domain.model.Student;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.ui.fragment.RegisterStep1Fragment;
import com.example.studentfood.presentation.ui.fragment.RegisterStep2Fragment;
import com.example.studentfood.presentation.ui.fragment.RegisterStep3Fragment;
import com.example.studentfood.presentation.viewmodel.RegisterViewModel;
import com.example.studentfood.presentation.viewmodel.UserViewModel;
import android.widget.Toast;
import java.util.UUID;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private RegisterViewModel registerViewModel;
    private UserViewModel userViewModel;
    private int currentStep = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        registerViewModel = new ViewModelProvider(this).get(RegisterViewModel.class);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        if (savedInstanceState == null) {
            goToStep(1);
        }

        setupObservers();
    }

    public void goToStep(int step) {
        currentStep = step;
        Fragment fragment;
        switch (step) {
            case 1:
                fragment = new RegisterStep1Fragment();
                break;
            case 2:
                fragment = new RegisterStep2Fragment();
                break;
            case 3:
                fragment = new RegisterStep3Fragment();
                break;
            default:
                return;
        }

        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(
                        R.anim.slide_in_right,
                        R.anim.slide_out_left,
                        R.anim.slide_in_left,
                        R.anim.slide_out_right
                )
                .replace(R.id.fragmentContainer, fragment)
                .commit();

        updateProgressUI(step);
    }

    private void updateProgressUI(int step) {
        // Update Indicators
        binding.step1Indicator.setBackgroundResource(step >= 1 ? R.drawable.circle_indicator_active : R.drawable.circle_indicator_inactive);
        binding.step2Indicator.setBackgroundResource(step >= 2 ? R.drawable.circle_indicator_active : R.drawable.circle_indicator_inactive);
        binding.step3Indicator.setBackgroundResource(step >= 3 ? R.drawable.circle_indicator_active : R.drawable.circle_indicator_inactive);

        // Update Lines
        binding.line1.setBackgroundResource(step >= 2 ? R.color.light_blue_600 : R.color.gray_300);
        binding.line2.setBackgroundResource(step >= 3 ? R.color.light_blue_600 : R.color.gray_300);
    }

    private void setupObservers() {
        userViewModel.getLoginSuccess().observe(this, success -> {
            if (success != null && success) {
                RegisterData data = registerViewModel.getRegisterData().getValue();
                if (data != null) {
                    // Trong setupObservers
                    if (data.getRole() != null && "OWNER".equalsIgnoreCase(data.getRole().name())) {
                        showWaitingDialog(data.getRole().name());
                    } else {
                        showSuccessDialog(data.getUsername(), data.getPassword());
                    }
                }
            }
        });

        userViewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    public void performRegistration() {
        RegisterData data = registerViewModel.getRegisterData().getValue();
        if (data == null || data.getRole() == null) return;

        User newUser;
        String uniqueId = UUID.randomUUID().toString();
        String roleName = data.getRole().name();

        if ("STUDENT".equalsIgnoreCase(roleName)) {
            Student s = new Student();
            s.setUniversity(data.getUniversity());
            s.setRewardPoints(0);
            s.setStatus(User.Status.ACTIVE);
            newUser = s;
        } else if ("OWNER".equalsIgnoreCase(roleName)) {
            Owner o = new Owner();
            o.setBusinessLicense(data.getLicense());
            o.setVerified(false);
            o.setStatus(User.Status.PENDING);
            newUser = o;
        } else {
            newUser = new User();
            newUser.setStatus(User.Status.ACTIVE);
        }

        newUser.setUserId(uniqueId);
        newUser.setRoleId(data.getRole().name()); // Gán RoleId từ enum name
        newUser.setFullName(data.getFullName());
        newUser.setUsername(data.getUsername());
        newUser.setPassword(data.getPassword());
        newUser.setEmail(data.getEmail());
        newUser.setPhoneNumber(data.getPhone());
        newUser.setCreatedAt(System.currentTimeMillis());
        newUser.setUpdatedAt(System.currentTimeMillis());

        userViewModel.registerUser(newUser);

    }

    private void showSuccessDialog(String username, String password) {
        DialogRegisterSuccessBinding dialogBinding = DialogRegisterSuccessBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogBinding.getRoot())
                .setCancelable(false)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dialogBinding.tvRegUsername.setText(username);
        dialogBinding.tvRegPassword.setText(password);

        dialogBinding.btnDone.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        dialogBinding.btnDownload.setOnClickListener(v -> {
            saveDialogAsImage(dialogBinding.layoutCapture);
        });

        dialog.show();
    }

    private void saveDialogAsImage(View view) {
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        view.draw(canvas);

        String fileName = "StudentFood_Account_" + System.currentTimeMillis() + ".jpg";
        OutputStream fos;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES);
                Uri imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
                if (imageUri != null) {
                    fos = getContentResolver().openOutputStream(imageUri);
                } else {
                    throw new Exception("Không thể tạo Uri cho ảnh");
                }
            } else {
                String imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).toString();
                java.io.File image = new java.io.File(imagesDir, fileName);
                fos = new java.io.FileOutputStream(image);
            }

            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            if (fos != null) {
                fos.close();
            }
            Toast.makeText(this, "Đã lưu ảnh vào thư viện!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi lưu ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showWaitingDialog(String role) {
        new AlertDialog.Builder(this)
                .setTitle("Thông báo")
                .setMessage("Tài khoản " + role + " đang chờ xác duyệt.")
                .setCancelable(false)
                .setPositiveButton("Đã hiểu", (d, w) -> finish())
                .show();
    }

    @Override
    public void onBackPressed() {
        if (currentStep > 1) {
            goToStep(currentStep - 1);
        } else {
            super.onBackPressed();
        }
    }
}
