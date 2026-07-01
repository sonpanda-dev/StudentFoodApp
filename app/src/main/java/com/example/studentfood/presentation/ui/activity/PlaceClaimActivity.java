package com.example.studentfood.presentation.ui.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.studentfood.R;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.model.PlaceClaim;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.viewmodel.PlaceClaimViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class PlaceClaimActivity extends AppCompatActivity {
    public static final String EXTRA_PLACE = "extra_place";
    private static final int PICK_IMAGE_REQUEST = 1;

    private Place targetPlace;
    private Uri selectedImageUri;
    
    private ImageView imgLicensePreview;
    private View layoutUploadHint;
    private TextInputEditText etNote;
    private MaterialButton btnSubmit;
    private PlaceClaimViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_claim_restaurant);

        targetPlace = (Place) getIntent().getSerializableExtra(EXTRA_PLACE);
        if (targetPlace == null) {
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(PlaceClaimViewModel.class);
        initViews();
        observeViewModel();
    }

    private void initViews() {
        TextView tvToolbarTitle = findViewById(R.id.txtTitle);
        if (tvToolbarTitle != null) {
            tvToolbarTitle.setText("Xác thực chủ sở hữu");
        }
        
        View ivBack = findViewById(R.id.btnBack);
        if (ivBack != null) {
            ivBack.setOnClickListener(v -> finish());
        }

        TextView tvName = findViewById(R.id.tvRestaurantName);
        TextView tvAddress = findViewById(R.id.tvRestaurantAddress);
        if (tvName != null) tvName.setText(targetPlace.getName());
        if (tvAddress != null) tvAddress.setText(targetPlace.getAddress());

        imgLicensePreview = findViewById(R.id.imgLicensePreview);
        layoutUploadHint = findViewById(R.id.layoutUploadHint);
        etNote = findViewById(R.id.etNote);
        btnSubmit = findViewById(R.id.btnConfirm);

        View btnUpload = findViewById(R.id.btnUploadLicense);
        if (btnUpload != null) {
            btnUpload.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, PICK_IMAGE_REQUEST);
            });
        }

        if (btnSubmit != null) {
            btnSubmit.setOnClickListener(v -> submitClaim());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            if (imgLicensePreview != null) {
                imgLicensePreview.setImageURI(selectedImageUri);
                imgLicensePreview.setVisibility(View.VISIBLE);
            }
            if (layoutUploadHint != null) {
                layoutUploadHint.setVisibility(View.GONE);
            }
        }
    }

    private void submitClaim() {
        if (selectedImageUri == null) {
            Toast.makeText(this, "Vui lòng tải lên minh chứng", Toast.LENGTH_SHORT).show();
            return;
        }

        User currentUser = UserManager.getUser(this);
        String userId = currentUser != null ? currentUser.getUserId() : "";

        PlaceClaim claim = new PlaceClaim();
        claim.setOwnerId(userId);
        claim.setPlaceId(targetPlace.getId());
        claim.setProofImage(selectedImageUri.toString());
        claim.setNote(etNote != null ? etNote.getText().toString() : "");
        claim.setStatus("PENDING");
        claim.setCreatedAt(System.currentTimeMillis());
        claim.setUpdatedAt(System.currentTimeMillis());

        viewModel.submitClaim(claim);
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
                Toast.makeText(this, "Yêu cầu đã được gửi, vui lòng chờ Admin xác nhận", Toast.LENGTH_LONG).show();
                setResult(RESULT_OK);
                finish();
            }
        });
    }
}
