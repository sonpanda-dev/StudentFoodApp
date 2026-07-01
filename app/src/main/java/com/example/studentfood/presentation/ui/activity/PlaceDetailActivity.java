package com.example.studentfood.presentation.ui.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import android.graphics.Color;

import com.example.studentfood.utils.OSMMapper;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.example.studentfood.R;
import com.example.studentfood.data.remote.api.MapLinksApi;
import com.example.studentfood.domain.model.MenuItem;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.model.Image;
import com.example.studentfood.presentation.ui.adapter.PlaceMenuAdapter;
import com.example.studentfood.presentation.ui.adapter.ImageUrlAdapter;
import com.example.studentfood.presentation.ui.component.BannerHelper;
import com.example.studentfood.presentation.ui.fragment.AddExpenseDialogFragment;
import com.example.studentfood.presentation.viewmodel.PlaceDetailViewModel;
import com.example.studentfood.utils.AppConstants;
import com.example.studentfood.utils.SharedPrefsHelper;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class PlaceDetailActivity extends AppCompatActivity implements OnMapReadyCallback {

    private MapView miniMapView;
    private GoogleMap miniMap;
    private BannerHelper bannerHelper;
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private View bannerContainer;

    private TextView txtRating, txtReviewCount, txtPlaceName, txtDistance, txtTypeBadge, txtTitle;
    private TextView txtStatus, txtCuisine, txtPhone, txtWebsite, txtDescription, txtOpeningHours, txtPreviewDescription;
    private TextView txtPriceRange, txtWifi, txtDelivery, txtCapacity, txtPayment;
    private ImageView btnFavorite;
    private ImageUrlAdapter imageAdapter;
    private PlaceMenuAdapter menuAdapter;
    private TabLayout tabLayoutMenu;
    private Map<String, List<MenuItem>> menuGrouped;

    private PlaceDetailViewModel viewModel;
    private Place currentPlace;

    public static final String EXTRA_PLACE = "extra_place";
    public static final String EXTRA_PLACE_ID = "extra_place_id";
    public static final String EXTRA_RESTAURANT_ID = "extra_restaurant_id";
    public static final String EXTRA_PLACE_NAME = "extra_place_name";
    public static final String EXTRA_PLACE_LAT = "extra_place_lat";
    public static final String EXTRA_PLACE_LNG = "extra_place_lng";
    public static final String EXTRA_USER_LAT = "extra_user_lat";
    public static final String EXTRA_USER_LNG = "extra_user_lng";
    public static final String DATA_TYPE = "data_type";
    
    public static final int TYPE_RESTAURANT = 1;
    public static final int TYPE_OSM_PLACE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        setContentView(R.layout.activity_place_detail);

        initViews();
        setupBottomSheet();
        setupMapView();
        
        viewModel = new ViewModelProvider(this).get(PlaceDetailViewModel.class);
        observeViewModel();
        
        viewModel.initFromIntent(getIntent());
    }

    private void initViews() {
        txtPlaceName = findViewById(R.id.txtPlaceName);
        txtTitle = findViewById(R.id.txtTitle);
        txtDistance = findViewById(R.id.txtDistance);
        txtTypeBadge = findViewById(R.id.txtTypeBadge);
        txtRating = findViewById(R.id.txtRating);
        txtReviewCount = findViewById(R.id.txtReviewCount);
        btnFavorite = findViewById(R.id.btnFavorite);
        txtStatus = findViewById(R.id.txtStatus);
        txtCuisine = findViewById(R.id.txtCuisine);
        txtPhone = findViewById(R.id.txtOsmPhone);
        txtWebsite = findViewById(R.id.txtOsmWebsite);
        txtDescription = findViewById(R.id.txtOsmDescription);
        txtPreviewDescription = findViewById(R.id.txtDescription);
        txtOpeningHours = findViewById(R.id.txtOpeningHours);
        txtPriceRange = findViewById(R.id.txtPriceRange);
        txtWifi = findViewById(R.id.txtWifi);
        txtDelivery = findViewById(R.id.txtDelivery);
        txtCapacity = findViewById(R.id.txtCapacity);
        txtPayment = findViewById(R.id.txtPayment);
        bannerContainer = findViewById(R.id.bannerContainer);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnDirection).setOnClickListener(v -> openDirections());
        findViewById(R.id.btnShare).setOnClickListener(v -> sharePlace());
        findViewById(R.id.btnOpenMaps).setOnClickListener(v -> openDirections());
        
        btnFavorite.setOnClickListener(v -> {
            if (currentPlace == null) return;
            String userId = SharedPrefsHelper.isLoggedIn(this) ? 
                    SharedPrefsHelper.getCurrentUser(this).getUserId() : "guest";
            viewModel.toggleFavorite(userId, currentPlace.getId());
            v.animate().scaleX(1.2f).scaleY(1.2f).setDuration(100).withEndAction(() -> 
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100));
        });

        findViewById(R.id.layoutReview).setOnClickListener(v -> openReviewActivity());
        
        View descOverlay = findViewById(R.id.viewClickOverlay);
        if (descOverlay != null) descOverlay.setOnClickListener(v -> showDescriptionDialog());

        RecyclerView rvMenu = findViewById(R.id.recyclerPlaceMenu);
        menuAdapter = new PlaceMenuAdapter();
        rvMenu.setLayoutManager(new LinearLayoutManager(this));
        rvMenu.setNestedScrollingEnabled(false);
        rvMenu.setAdapter(menuAdapter);

        tabLayoutMenu = findViewById(R.id.tabLayoutMenu);
        tabLayoutMenu.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (menuGrouped == null) return;
                String cat = tab.getText() != null ? tab.getText().toString() : "";
                List<MenuItem> items = menuGrouped.get(cat);
                menuAdapter.setData(items != null ? items : new ArrayList<>());
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        ViewPager2 viewPager = findViewById(R.id.viewPagerImages);
        LinearLayout dots = findViewById(R.id.layoutDots);
        bannerHelper = new BannerHelper(this, viewPager, dots);
    }

    private void observeViewModel() {
        viewModel.getPlaceState().observe(this, place -> {
            this.currentPlace = place;
            updateUI(place);
            updateMapMarker();
            setupDescriptionImages(place);
        });

        viewModel.getMenuGrouped().observe(this, grouped -> {
            this.menuGrouped = grouped;
            tabLayoutMenu.removeAllTabs();
            if (grouped != null && !grouped.isEmpty()) {
                findViewById(R.id.layoutMenuSection).setVisibility(View.VISIBLE);
                for (String cat : grouped.keySet()) {
                    tabLayoutMenu.addTab(tabLayoutMenu.newTab().setText(cat));
                }
                String first = grouped.keySet().iterator().next();
                menuAdapter.setData(grouped.get(first));
            } else {
                findViewById(R.id.layoutMenuSection).setVisibility(View.GONE);
            }
        });

        viewModel.getRatingStats().observe(this, stats -> {
            txtRating.setText(String.format(java.util.Locale.getDefault(), "%.1f", stats.average));
            txtReviewCount.setText(String.format(java.util.Locale.getDefault(), "(%d)", stats.count));
        });

        viewModel.getFavorite().observe(this, isFav -> {
            btnFavorite.setImageResource(Boolean.TRUE.equals(isFav) ? R.drawable.ic_favorite_done : R.drawable.ic_favorite);
        });

        viewModel.getOsmData().observe(this, this::updateOSMUI);
        
        viewModel.getIsLoading().observe(this, loading -> {
            findViewById(R.id.progressBar).setVisibility(loading ? View.VISIBLE : View.GONE);
        });
    }

    private void updateUI(Place place) {
        txtPlaceName.setText(place.getName());
        txtTitle.setText(place.getName());
        txtDistance.setText(place.getDistanceDisplay());
        
        String typeStr = place.getType() != null ? place.getType().getDisplayName() : "Địa điểm";
        txtTypeBadge.setText(typeStr);
        
        showRow(R.id.rowAddress, R.id.txtAddress, place.getAddress());
        showRow(R.id.rowHours, R.id.txtOpeningHours, place.getOpeningHours());
        showRow(R.id.layoutPhone, R.id.txtOsmPhone, place.getPhone());
        showRow(R.id.layoutWebsite, R.id.txtOsmWebsite, place.getWebsite());
        
        String desc = place.getDescription();
        if (desc == null || desc.isEmpty()) desc = "Khám phá " + place.getName() + " với nhiều trải nghiệm thú vị.";
        txtPreviewDescription.setText(desc);
        showRow(R.id.layoutDescription, R.id.txtOsmDescription, desc);

        if (bannerHelper != null) {
            List<String> urls = place.getImageUrls();
            if (urls == null || urls.isEmpty()) {
                urls = Arrays.asList(getPlaceholderImages());
            }
            bannerHelper.setup(urls);
        }
    }

    private void updateOSMUI(OSMMapper.OSMData data) {
        if (data == null) return;
        txtStatus.setText(data.statusText);
        showRow(R.id.layoutCuisine, R.id.txtCuisine, data.cuisineLabel);
        showRow(R.id.layoutWifi, R.id.txtWifi, data.hasWifi() ? "WiFi: " + data.wifiLabel : null);
        showRow(R.id.layoutDelivery, R.id.txtDelivery, data.hasDelivery() ? "Giao hàng: " + data.deliveryLabel : null);
        showRow(R.id.layoutCapacity, R.id.txtCapacity, data.hasCapacity() ? "Sức chứa: " + data.capacity : null);
        showRow(R.id.layoutPriceRange, R.id.txtPriceRange, data.osmTags.get("price_range"));
        showRow(R.id.layoutPayment, R.id.txtPayment, data.osmTags.get("payment"));
    }

    private void showRow(int rowId, int textId, String value) {
        View row = findViewById(rowId);
        TextView txt = findViewById(textId);
        if (row != null && txt != null) {
            if (value != null && !value.isEmpty()) {
                row.setVisibility(View.VISIBLE);
                txt.setText(value);
            } else {
                row.setVisibility(View.GONE);
            }
        }
    }

    private void setupDescriptionImages(Place place) {
        RecyclerView rv = findViewById(R.id.recyclerImages);
        if (rv == null) return;
        List<Image> images = new ArrayList<>();
        List<String> urls = place.getImageUrls();
        if (urls == null || urls.isEmpty()) urls = Arrays.asList(getPlaceholderImages());
        
        for (int i = 0; i < Math.min(urls.size(), 3); i++) {
            Image img = new Image();
            img.setImageValue(urls.get(i));
            img.setSource(Image.ImageSource.URL);
            images.add(img);
        }
        imageAdapter = new ImageUrlAdapter(images, false);
        rv.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(this, 3));
        rv.setAdapter(imageAdapter);
    }

    private String[] getPlaceholderImages() {
        return new String[]{
            "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT0MWoVq7eRi4Y7rHQ09ym5ohw3Tb0xl4vqpw&s",
            "https://ipos.vn/wp-content/uploads/2025/08/CHUP-ANH-DO-AN-4.png",
            "https://mediawinwin.vn/cosy/admin/upload/images/d%E1%BB%8Bch%20v%E1%BB%A5/ch%E1%BB%A5p%20%E1%BA%A3nh%20%C4%91%E1%BB%93%20%C4%83n/chup-anh-san-pham-do-an-6.webp"
        };
    }

    private void setupBottomSheet() {
        View bottomSheet = findViewById(R.id.bottomSheet);
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
        bottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {}
            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                if (bannerContainer != null) bannerContainer.setTranslationY(-(slideOffset * (bannerContainer.getHeight() / 2f)));
                float alpha = Math.max(0, (slideOffset - 0.5f) * 2);
                txtTitle.setAlpha(alpha);
            }
        });
    }

    private void setupMapView() {
        miniMapView = findViewById(R.id.miniMapView);
        if (miniMapView != null) {
            miniMapView.onCreate(null);
            miniMapView.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        miniMap = map;
        miniMap.getUiSettings().setAllGesturesEnabled(false);
        updateMapMarker();
    }

    private void updateMapMarker() {
        if (miniMap == null || currentPlace == null) return;
        miniMap.clear();
        LatLng pos = new LatLng(currentPlace.getLatitude(), currentPlace.getLongitude());
        miniMap.addMarker(new MarkerOptions().position(pos).title(currentPlace.getName()));
        miniMap.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 15f));
    }

    private void openDirections() {
        if (currentPlace == null) return;
        Uri uri = MapLinksApi.googleNavigationUri(currentPlace.getLatitude(), currentPlace.getLongitude());
        startActivity(new Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.apps.maps"));
    }

    private void sharePlace() {
        if (currentPlace == null) return;
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, currentPlace.getName() + "\n" + currentPlace.getAddress());
        startActivity(Intent.createChooser(share, "Chia sẻ"));
    }

    private void openReviewActivity() {
        if (currentPlace == null) return;
        Intent intent = new Intent(this, ReviewActivity.class);
        intent.putExtra("place_id", currentPlace.getId());
        intent.putExtra("place_name", currentPlace.getName());
        startActivity(intent);
    }

    private void showDescriptionDialog() {
        // Implementation for full description dialog...
    }

    @Override protected void onResume() { super.onResume(); if (miniMapView != null) miniMapView.onResume(); }
    @Override protected void onPause() { super.onPause(); if (miniMapView != null) miniMapView.onPause(); }
    @Override protected void onDestroy() { super.onDestroy(); if (miniMapView != null) miniMapView.onDestroy(); if (bannerHelper != null) bannerHelper.stop(); }
}
