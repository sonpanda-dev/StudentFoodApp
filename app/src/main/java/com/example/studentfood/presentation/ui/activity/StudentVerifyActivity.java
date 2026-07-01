package com.example.studentfood.presentation.ui.activity;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studentfood.R;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.databinding.ActivityStudentVerifyBinding;

import java.io.IOException;

public class StudentVerifyActivity extends AppCompatActivity {

    private ActivityStudentVerifyBinding binding;
    private Bitmap selectedBitmap;

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    selectedBitmap = (Bitmap) extras.get("data");
                    showPreview();
                }
            }
    );

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    try {
                        selectedBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                        showPreview();
                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Không thể tải ảnh", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentVerifyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initViews();
    }

    private void initViews() {
        TextView txtTitle = findViewById(R.id.txtTitle);
        if (txtTitle != null) {
            txtTitle.setText("Xác minh sinh viên");
        }
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        binding.btnCaptureStudentCard.setOnClickListener(v -> showImageSourceDialog());

        binding.btnSubmitVerify.setOnClickListener(v -> {
            String studentId = binding.edtStudentId.getText().toString().trim();
            if (studentId.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mã số sinh viên", Toast.LENGTH_SHORT).show();
            } else if (selectedBitmap == null) {
                Toast.makeText(this, "Vui lòng cung cấp ảnh thẻ sinh viên", Toast.LENGTH_SHORT).show();
            } else {
                // Giả lập cộng điểm và cấp huy hiệu khi xác minh thành công
                com.example.studentfood.domain.model.User user = UserManager.getUser(this);
                if (user != null) {
                    UserManager.saveUser(this, user);
                }

                Toast.makeText(this, "Xác minh thành công! Bạn nhận được 500 điểm và danh hiệu 'Sinh viên chính hiệu'", Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void showImageSourceDialog() {
        String[] options = {"Chụp ảnh mới", "Chọn từ thư viện"};
        new AlertDialog.Builder(this)
                .setTitle("Chọn ảnh thẻ sinh viên")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraLauncher.launch(takePictureIntent);
                    } else {
                        Intent pickPhotoIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                        galleryLauncher.launch(pickPhotoIntent);
                    }
                })
                .show();
    }

    private void showPreview() {
        if (selectedBitmap != null) {
            binding.imgStudentCardPreview.setImageBitmap(selectedBitmap);
            binding.imgStudentCardPreview.setVisibility(View.VISIBLE);
            binding.layoutCapturePrompt.setVisibility(View.GONE);
        }
    }
}