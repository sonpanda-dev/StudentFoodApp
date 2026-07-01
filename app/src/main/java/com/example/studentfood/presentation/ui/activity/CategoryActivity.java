package com.example.studentfood.presentation.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentfood.R;
import com.example.studentfood.domain.model.CategoryFilter;
import com.example.studentfood.presentation.state.CategoryUiState;
import com.example.studentfood.presentation.ui.adapter.PlaceAdapter;
import com.example.studentfood.presentation.viewmodel.CategoryViewModel;
import com.example.studentfood.presentation.viewmodel.LocationViewModel;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.maps.model.LatLng;

public class CategoryActivity extends AppCompatActivity {

    private RecyclerView rvRestaurant;
    private PlaceAdapter adapter;
    private TextView txtTitle;
    private TextView txtEmpty;
    private TextView txtRating;
    private TextView txtPartner;
    private TextView txtDistance;
    private TextView txt30K;
    private TextView txtOpen;
    private TextView txtUnder20k;
    private TextView txtUnder50k;
    private TextView txtRating4;
    private TextView txtTopRated;
    private TextView txtOpenNow;
    private TextView txtBusy;
    private TextView txtWifi;
    private TextView txtDelivery;
    private TextView txtParking;
    private TextView txtStudentFav;
    private TextView txtNightFood;
    private ShimmerFrameLayout shimmerLayout;

    private CategoryViewModel categoryViewModel;
    private LocationViewModel locationViewModel;

    private final ActivityResultLauncher<Intent> filterLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    CategoryFilter filter = (CategoryFilter) result.getData().getSerializableExtra("FILTER_DATA");
                    if (filter != null) {
                        categoryViewModel.updateFilters(filter);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        initViews();
        initViewModels();
        setupQuickFilters();

        // Khởi tạo data từ Intent
        String categoryId = getIntent().getStringExtra("category_id");
        if (categoryId == null) categoryId = getIntent().getStringExtra("CATEGORY_ID");
        String categoryName = getIntent().getStringExtra("category_name");
        if (categoryName == null) categoryName = getIntent().getStringExtra("CATEGORY_NAME");
        String searchQuery = getIntent().getStringExtra("search_query");
        if (searchQuery == null) searchQuery = "";

        categoryViewModel.init(categoryId, categoryName, searchQuery);
    }

    private void initViews() {
        rvRestaurant = findViewById(R.id.rvVertical);
        txtRating = findViewById(R.id.txtRating);
        txt30K = findViewById(R.id.txt30K);
        txtPartner = findViewById(R.id.txtPartner);
        txtDistance = findViewById(R.id.txtDistance);
        txtTitle = findViewById(R.id.txtTitle);
        txtEmpty = findViewById(R.id.tvEmptyMessage);
        shimmerLayout = findViewById(R.id.shimmerSection);

        txtOpen = findViewById(R.id.txtOpen);
        txtUnder20k = findViewById(R.id.txtUnder20k);
        txtUnder50k = findViewById(R.id.txtUnder50k);
        txtRating4 = findViewById(R.id.txtRating4);
        txtTopRated = findViewById(R.id.txtTopRated);
        txtOpenNow = findViewById(R.id.txtOpenNow);
        txtBusy = findViewById(R.id.txtBusy);
        txtWifi = findViewById(R.id.txtWifi);
        txtDelivery = findViewById(R.id.txtDelivery);
        txtParking = findViewById(R.id.txtParking);
        txtStudentFav = findViewById(R.id.txtStudentFav);
        txtNightFood = findViewById(R.id.txtNightFood);

        TextView tvSectionTitle = findViewById(R.id.tvSectionTitle);
        if (tvSectionTitle != null) tvSectionTitle.setText("Kết quả tìm kiếm");

        rvRestaurant.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PlaceAdapter(this, PlaceAdapter.TYPE_VERTICAL);
        rvRestaurant.setAdapter(adapter);

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        View filterCategory = findViewById(R.id.filterCategory);
        if (filterCategory != null) filterCategory.setOnClickListener(v -> openAdvancedFilter());
    }

    private void initViewModels() {
        categoryViewModel = new ViewModelProvider(this).get(CategoryViewModel.class);
        locationViewModel = new ViewModelProvider(this).get(LocationViewModel.class);

        // Observe UI State
        categoryViewModel.getUiState().observe(this, this::renderUi);

        // Observe Vị trí
        locationViewModel.getSelectedLatLng().observe(this, latLng -> {
            if (latLng != null) {
                adapter.setUserLocation(latLng.latitude, latLng.longitude);
                categoryViewModel.updateLocation(latLng);
            }
        });

        // Tự động start location nếu chưa có
        if (locationViewModel.getCurrentLatLng() == null) {
            locationViewModel.startLocationUpdates();
        }
    }

    private void renderUi(CategoryUiState state) {
        if (state == null) return;

        // 1. Tiêu đề
        if (txtTitle != null) txtTitle.setText(state.getCategoryName());

        // 2. Trạng thái Loading / Empty / Error
        if (shimmerLayout != null) {
            shimmerLayout.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
            if (state.isLoading()) shimmerLayout.startShimmer();
            else shimmerLayout.stopShimmer();
        }

        if (rvRestaurant != null) {
            rvRestaurant.setVisibility(!state.isLoading() && !state.isEmpty() ? View.VISIBLE : View.GONE);
        }

        if (txtEmpty != null) {
            txtEmpty.setVisibility(state.isEmpty() || state.getError() != null ? View.VISIBLE : View.GONE);
            if (state.getError() != null) {
                txtEmpty.setText(String.format("Lỗi: %s", state.getError()));
            } else if (state.isEmpty()) {
                txtEmpty.setText(getEmptyMessage(state.getSearchQuery()));
            }
        }

        // 3. Cập nhật danh sách
        adapter.updateData(state.getPlaces());

        // 4. Đồng bộ UI của các Filter Chips
        updateChipsUI(state.getFilter());
    }

    private String getEmptyMessage(String query) {
        if (query != null && !query.trim().isEmpty()) {
            return "Không tìm thấy kết quả cho \"" + query + "\"";
        }
        return "Không tìm thấy kết quả nào";
    }

    private void updateChipsUI(CategoryFilter filter) {
        setChipActive(txtRating, filter.getMinRating() == 4.5f);
        setChipActive(txtRating4, filter.getMinRating() == 4.0f);
        setChipActive(txtTopRated, filter.getMinRating() == 4.8f);
        setChipActive(txtPartner, filter.isPartner());
        setChipActive(txtDistance, filter.getSortMode() == 3);
        setChipActive(txtUnder20k, filter.getMaxPrice() == 20000);
        setChipActive(txt30K, filter.getMaxPrice() == 30000);
        setChipActive(txtUnder50k, filter.getMaxPrice() == 50000);
        setChipActive(txtOpen, filter.isOpenOnly());
        setChipActive(txtOpenNow, filter.isOpenOnly());
        setChipActive(txtWifi, filter.isWifiOnly());
        setChipActive(txtParking, filter.isParkingOnly());
        setChipActive(txtDelivery, filter.isDeliveryOnly());
        setChipActive(txtStudentFav, filter.isStudentFavOnly());
        setChipActive(txtNightFood, filter.isNightFoodOnly());
    }

    private void setupQuickFilters() {
        if (txtRating != null) txtRating.setOnClickListener(v -> toggleFilter(f -> f.setMinRating(f.getMinRating() == 4.5f ? 0 : 4.5f)));
        if (txtRating4 != null) txtRating4.setOnClickListener(v -> toggleFilter(f -> f.setMinRating(f.getMinRating() == 4.0f ? 0 : 4.0f)));
        if (txtTopRated != null) txtTopRated.setOnClickListener(v -> toggleFilter(f -> f.setMinRating(f.getMinRating() == 4.8f ? 0 : 4.8f)));
        if (txtPartner != null) txtPartner.setOnClickListener(v -> toggleFilter(f -> f.setPartner(!f.isPartner())));
        if (txtDistance != null) txtDistance.setOnClickListener(v -> toggleFilter(f -> f.setSortMode(f.getSortMode() == 3 ? 0 : 3)));
        if (txtUnder20k != null) txtUnder20k.setOnClickListener(v -> toggleFilter(f -> f.setMaxPrice(f.getMaxPrice() == 20000 ? Float.MAX_VALUE : 20000)));
        if (txt30K != null) txt30K.setOnClickListener(v -> toggleFilter(f -> f.setMaxPrice(f.getMaxPrice() == 30000 ? Float.MAX_VALUE : 30000)));
        if (txtUnder50k != null) txtUnder50k.setOnClickListener(v -> toggleFilter(f -> f.setMaxPrice(f.getMaxPrice() == 50000 ? Float.MAX_VALUE : 50000)));

        View.OnClickListener openClick = v -> toggleFilter(f -> f.setOpenOnly(!f.isOpenOnly()));
        if (txtOpen != null) txtOpen.setOnClickListener(openClick);
        if (txtOpenNow != null) txtOpenNow.setOnClickListener(openClick);
        
        if (txtWifi != null) txtWifi.setOnClickListener(v -> toggleFilter(f -> f.setWifiOnly(!f.isWifiOnly())));
        if (txtParking != null) txtParking.setOnClickListener(v -> toggleFilter(f -> f.setParkingOnly(!f.isParkingOnly())));
        if (txtDelivery != null) txtDelivery.setOnClickListener(v -> toggleFilter(f -> f.setDeliveryOnly(!f.isDeliveryOnly())));
        if (txtStudentFav != null) txtStudentFav.setOnClickListener(v -> toggleFilter(f -> f.setStudentFavOnly(!f.isStudentFavOnly())));
        if (txtNightFood != null) txtNightFood.setOnClickListener(v -> toggleFilter(f -> f.setNightFoodOnly(!f.isNightFoodOnly())));
    }

    private void toggleFilter(FilterAction action) {
        CategoryUiState state = categoryViewModel.getUiState().getValue();
        if (state != null) {
            CategoryFilter f = state.getFilter();
            action.apply(f);
            categoryViewModel.updateFilters(f);
        }
    }

    private interface FilterAction {
        void apply(CategoryFilter filter);
    }

    private void openAdvancedFilter() {
        CategoryUiState state = categoryViewModel.getUiState().getValue();
        if (state != null) {
            Intent intent = new Intent(this, FilterCategoryActivity.class);
            intent.putExtra("FILTER_DATA", state.getFilter());
            filterLauncher.launch(intent);
        }
    }

    private void setChipActive(TextView chip, boolean active) {
        if (chip == null) return;
        chip.setSelected(active);
        int color = active ? android.R.color.white : android.R.color.black;
        chip.setTextColor(ContextCompat.getColor(this, color));
    }
}
