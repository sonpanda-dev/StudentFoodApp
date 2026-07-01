package com.example.studentfood.presentation.ui.activity;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.domain.model.Location;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.domain.usecase.UpdateProfileUseCase;
import com.example.studentfood.presentation.viewmodel.EditProfileViewModel;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class EditProfileActivity extends AppCompatActivity {

    private enum PendingImageAction {
        NONE,
        OPEN_CAMERA,
        OPEN_GALLERY
    }

    private ImageView imgAvatar;
    private ImageView btnBack;
    private EditText edtName;
    private EditText edtEmail;
    private EditText edtPhone;
    private EditText edtBirth;
    private EditText edtAddress;
    private TextView btnSave;

    private EditProfileViewModel viewModel;
    private User user;
    private Uri cameraImageUri;
    private String selectedAvatarUri;
    private long selectedBirthTimestamp;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<String> permissionLauncher;
    private PendingImageAction pendingImageAction = PendingImageAction.NONE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        viewModel = new ViewModelProvider(this).get(EditProfileViewModel.class);

        initView();
        initLaunchers();
        initData();
        observeViewModel();
        setClick();
    }

    private void initView() {
        imgAvatar = findViewById(R.id.imgAvatar);
        btnBack = findViewById(R.id.btnBack);

        View layoutName = findViewById(R.id.layoutName);
        edtName = layoutName.findViewById(R.id.edtInput);
        ((ImageView) layoutName.findViewById(R.id.imgIcon)).setImageResource(R.drawable.ic_user);
        edtName.setHint("Ho va ten");

        View layoutEmail = findViewById(R.id.layoutEmail);
        edtEmail = layoutEmail.findViewById(R.id.edtInput);
        ((ImageView) layoutEmail.findViewById(R.id.imgIcon)).setImageResource(R.drawable.ic_email);
        edtEmail.setHint("Email");

        View layoutPhone = findViewById(R.id.layoutPhone);
        edtPhone = layoutPhone.findViewById(R.id.edtInput);
        ((ImageView) layoutPhone.findViewById(R.id.imgIcon)).setImageResource(R.drawable.ic_phone);
        edtPhone.setHint("So dien thoai");

        View layoutBirth = findViewById(R.id.layoutBirth);
        edtBirth = layoutBirth.findViewById(R.id.edtInput);
        ((ImageView) layoutBirth.findViewById(R.id.imgIcon)).setImageResource(R.drawable.ic_calendar);
        edtBirth.setHint("Ngay sinh");
        edtBirth.setFocusable(false);
        edtBirth.setClickable(true);

        View layoutAddress = findViewById(R.id.layoutAddress);
        edtAddress = layoutAddress.findViewById(R.id.edtInput);
        ((ImageView) layoutAddress.findViewById(R.id.imgIcon)).setImageResource(R.drawable.ic_location);
        edtAddress.setHint("Dia chi");

        btnSave = findViewById(R.id.btnConfirm);
    }

    private void initData() {
        user = (User) getIntent().getSerializableExtra("user");
        if (user == null) {
            user = UserManager.getUser(this);
        }

        if (user == null) {
            Toast.makeText(this, "Ban can dang nhap de cap nhat ho so", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        edtName.setText(user.getFullName());
        edtEmail.setText(user.getEmail());
        edtPhone.setText(user.getPhoneNumber());

        Location location = user.getLocation();
        if (location != null) {
            edtAddress.setText(location.getAddress());
        }

        selectedAvatarUri = user.getAvatarUrl();
        Glide.with(this)
                .load(selectedAvatarUri)
                .placeholder(R.drawable.ic_user)
                .error(R.drawable.ic_user)
                .circleCrop()
                .into(imgAvatar);
    }

    private void observeViewModel() {
        viewModel.getLoading().observe(this, isLoading -> {
            if (btnSave != null) {
                btnSave.setEnabled(!Boolean.TRUE.equals(isLoading));
            }
        });

        viewModel.getUpdateResult().observe(this, this::handleUpdateResult);
    }

    private void initLaunchers() {
        galleryLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                updateAvatarUI(result.getData().getData());
            }
        });

        cameraLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                updateAvatarUI(cameraImageUri);
            }
        });

        permissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                if (pendingImageAction == PendingImageAction.OPEN_CAMERA) {
                    pendingImageAction = PendingImageAction.NONE;
                    openCamera();
                    return;
                }

                if (pendingImageAction == PendingImageAction.OPEN_GALLERY) {
                    pendingImageAction = PendingImageAction.NONE;
                    openGallery();
                    return;
                }
            } else {
                Toast.makeText(this, "Ban can cap quyen de thuc hien tinh nang nay", Toast.LENGTH_SHORT).show();
            }
            pendingImageAction = PendingImageAction.NONE;
        });
    }

    private void setClick() {
        btnBack.setOnClickListener(v -> finish());
        imgAvatar.setOnClickListener(v -> showImageSourceDialog());
        edtBirth.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> validateAndSave());
    }

    private void updateAvatarUI(Uri uri) {
        if (uri == null) return;

        selectedAvatarUri = uri.toString();
        Glide.with(this).load(uri).circleCrop().into(imgAvatar);
    }

    private void showImageSourceDialog() {
        String[] options = {"Chup anh moi", "Chon tu thu vien"};
        new AlertDialog.Builder(this)
                .setTitle("Thay doi anh dai dien")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        openCamera();
                    } else {
                        openGallery();
                    }
                }).show();
    }

    private void openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            pendingImageAction = PendingImageAction.OPEN_CAMERA;
            permissionLauncher.launch(Manifest.permission.CAMERA);
            return;
        }

        try {
            File photoFile = File.createTempFile("IMG_", ".jpg", getExternalFilesDir(Environment.DIRECTORY_PICTURES));
            cameraImageUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);

            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
            cameraLauncher.launch(intent);
        } catch (IOException e) {
            Toast.makeText(this, "Khong the mo camera", Toast.LENGTH_SHORT).show();
        }
    }

    private void openGallery() {
        String permission = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            pendingImageAction = PendingImageAction.OPEN_GALLERY;
            permissionLauncher.launch(permission);
            return;
        }

        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        if (selectedBirthTimestamp > 0) {
            cal.setTimeInMillis(selectedBirthTimestamp);
        }

        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar selectedCalendar = Calendar.getInstance();
            selectedCalendar.set(year, month, dayOfMonth);
            selectedBirthTimestamp = selectedCalendar.getTimeInMillis();
            edtBirth.setText(dateFormat.format(selectedCalendar.getTime()));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));

        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void validateAndSave() {
        String name = getText(edtName);
        String email = getText(edtEmail);
        String phone = getText(edtPhone);

        if (name.isEmpty()) {
            edtName.setError("Vui long nhap ho ten");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Email khong hop le");
            return;
        }

        if (phone.length() < 10) {
            edtPhone.setError("So dien thoai khong hop le");
            return;
        }

        viewModel.updateProfile(
                user,
                name,
                email,
                phone,
                getText(edtAddress),
                selectedAvatarUri
        );
    }

    private void handleUpdateResult(UpdateProfileUseCase.Result result) {
        if (result == null) return;

        Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();

        if (!result.isSuccess()) return;

        User updatedUser = result.getUser();
        UserManager.setUser(this, updatedUser);

        Intent resultIntent = new Intent();
        resultIntent.putExtra("updated_user", (android.os.Parcelable) updatedUser);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    private String getText(EditText editText) {
        return editText != null && editText.getText() != null
                ? editText.getText().toString().trim()
                : "";
    }
}
