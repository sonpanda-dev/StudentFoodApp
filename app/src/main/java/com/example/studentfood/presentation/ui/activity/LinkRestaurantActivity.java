package com.example.studentfood.presentation.ui.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentfood.R;
import com.example.studentfood.data.local.dao.PlaceDao;
import com.example.studentfood.data.local.dao.UserDao;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.domain.model.Owner;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.ui.adapter.PlaceAdapter;
import com.facebook.shimmer.ShimmerFrameLayout;

import java.util.List;

public class LinkRestaurantActivity extends AppCompatActivity {

    private EditText etSearch;
    private ImageView btnClear, btnBack;
    private RecyclerView rvResults;
    private TextView tvEmptyMessage;
    private ShimmerFrameLayout shimmerSection;
    
    private PlaceAdapter adapter;
    private PlaceDao placeDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_link_place);

        AppDatabase database = AppDatabase.getInstance(this);
        placeDAO = database.placeDao();
        
        initViews();
        setupRecyclerView();
        setupSearchLogic();
        
        // Load initial data
        search("");
    }

    private void initViews() {
        etSearch = findViewById(R.id.etSearch);
        btnClear = findViewById(R.id.btnClear);
        btnBack = findViewById(R.id.btnBack);
        rvResults = findViewById(R.id.rvVertical);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        shimmerSection = findViewById(R.id.shimmerSection);

        TextView txtTitle = findViewById(R.id.txtTitle);
        if (txtTitle != null) txtTitle.setText("Liên kết nhà hàng");
        if (tvEmptyMessage != null) tvEmptyMessage.setText("Không tìm thấy nhà hàng phù hợp");
        if (shimmerSection != null) shimmerSection.setVisibility(View.GONE);

        btnBack.setOnClickListener(v -> finish());
        btnClear.setOnClickListener(v -> {
            etSearch.setText("");
            search("");
        });
    }

    private void setupRecyclerView() {
        adapter = new PlaceAdapter(this, PlaceAdapter.TYPE_VERTICAL);
        adapter.setOnItemClickListener(this::showConfirmLinkDialog);
        rvResults.setLayoutManager(new LinearLayoutManager(this));
        rvResults.setAdapter(adapter);
    }

    private void setupSearchLogic() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {}
            @Override public void onTextChanged(CharSequence s, int i, int i1, int i2) {}
            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                btnClear.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                search(query);
            }
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                search(etSearch.getText().toString().trim());
                hideKeyboard();
                return true;
            }
            return false;
        });
    }

    private void search(String query) {
        if (shimmerSection != null) {
            shimmerSection.stopShimmer();
            shimmerSection.setVisibility(View.GONE);
        }

        List<Place> results;
        if (query.isEmpty()) {
            results = (List<Place>) placeDAO.getAll();
        } else {
            results = (List<Place>) placeDAO.search(query);
        }
        
        adapter.updateData(results);
        tvEmptyMessage.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
        rvResults.setVisibility(results.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void showConfirmLinkDialog(Place place) {
        new AlertDialog.Builder(this)
                .setTitle("Yêu cầu xác thực")
                .setMessage("Để quản lý nhà hàng \"" + place.getName() + "\", bạn cần gửi minh chứng sở hữu cho Admin.")
                .setPositiveButton("Tiếp tục", (dialog, which) -> {
                    Intent intent = new Intent(this, PlaceClaimActivity.class);
                    intent.putExtra(PlaceClaimActivity.EXTRA_PLACE, (android.os.Parcelable) place);
                    startActivityForResult(intent, 100);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK) {
            finish(); // Đóng màn hình tìm kiếm sau khi gửi yêu cầu thành công
        }
    }

    private void linkPlace(Place place) {
        User user = UserManager.getUser(this);
        if (user instanceof Owner) {
            Owner owner = (Owner) user;
            owner.setPlaceId(place.getId());
            
            // Update DB using Room
            AppDatabase database = AppDatabase.getInstance(this);
            UserDao userDAO = database.userDao();
            userDAO.update(com.example.studentfood.data.local.mapper.UserMapper.toEntity(owner));
            
            // Update Session
            UserManager.saveUser(this, owner);
            
            Toast.makeText(this, "Đã liên kết nhà hàng thành công", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Lỗi: Bạn không có quyền chủ quán", Toast.LENGTH_SHORT).show();
        }
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
    }
}
