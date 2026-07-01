package com.example.studentfood.presentation.ui.activity;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.domain.model.Category;
import com.example.studentfood.domain.model.Image;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.presentation.ui.adapter.BannerAdapter;
import com.example.studentfood.presentation.ui.adapter.BannerGridAdapter;
import com.example.studentfood.presentation.ui.adapter.ImageEditAdapter;
import com.example.studentfood.presentation.viewmodel.EditPlaceViewModel;
import com.example.studentfood.presentation.viewmodel.ViewModelFactory;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * EditPlaceActivity handles the UI for creating or editing a Place (Restaurant, Cafe, etc.).
 * Following MVVM/Clean Architecture:
 * - Activity manages UI and user input.
 * - ViewModel manages state and business logic via UseCases.
 */
public class EditPlaceActivity extends AppCompatActivity {

    private EditText etRestaurantName, etDescription, etPhone, etEmail, etWebsite, etAddress;
    private EditText etPriceRange, etWifi, etDelivery, etCapacity, etPayment;
    private Spinner spCuisine;
    private ImageView imgAvatarPreview;
    private ViewPager2 vpBannerGallery;
    private TextView tvOpenTime, tvCloseTime, tvBannerCount, tvMediaCount;
    private View btnSelectOpenTime, btnSelectCloseTime, btnChooseFromMap;
    private MaterialButton btnSave, btnChangeBanner, btnAddIntroductionMedia;
    private View btnChangeAvatar;
    private RecyclerView rvIntroductionMedia;
    
    private ImageEditAdapter imageAdapter;
    private BannerAdapter bannerAdapter;
    private BannerGridAdapter bannerGridAdapter;
    
    private Handler autoScrollHandler;
    private Runnable autoScrollRunnable;
    private boolean isAutoScrolling = false;
    
    private List<Category> categoryList = new ArrayList<>();
    private AlertDialog bannerDialog;
    private List<String> tempBannerUris;

    // Location services
    private FusedLocationProviderClient fusedLocationClient;
    private GoogleMap googleMap;
    private LatLng selectedLocation;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private android.location.Geocoder geocoder;

    private EditPlaceViewModel viewModel;
    private boolean isCreateMode = false;

    private final ActivityResultLauncher<String> pickAvatarLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> { if (uri != null) viewModel.setAvatarUri(uri.toString()); }
    );

    private final ActivityResultLauncher<String> pickBannerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetMultipleContents(),
            uris -> {
                if (uris != null && !uris.isEmpty()) {
                    List<String> uriStrings = new ArrayList<>();
                    for (android.net.Uri uri : uris) uriStrings.add(uri.toString());
                    viewModel.addBanners(uriStrings);
                }
            }
    );

    private final ActivityResultLauncher<String> pickDescriptionMediaLauncher = registerForActivityResult(
            new ActivityResultContracts.GetMultipleContents(),
            uris -> { if (uris != null && !uris.isEmpty()) viewModel.addDescriptionMedia(uris, getContentResolver()); }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_restaurant);

        geocoder = new android.location.Geocoder(this, Locale.getDefault());
        isCreateMode = getIntent().getBooleanExtra("is_create_mode", false);
        String placeId = getIntent().getStringExtra("restaurant_id");

        viewModel = new ViewModelProvider(this, new ViewModelFactory(this)).get(EditPlaceViewModel.class);

        initToolbar();
        initViews();
        setupRecyclerView();
        setupObservers();
        setClickListeners();

        viewModel.loadPlace(placeId, isCreateMode);
    }

    private void setupObservers() {
        viewModel.getPlaceLiveData().observe(this, this::displayData);
        viewModel.getCategoriesLiveData().observe(this, this::updateCategories);
        viewModel.getAvatarUri().observe(this, uri -> updateImagePreview(imgAvatarPreview, uri, R.drawable.ic_restaurant));
        viewModel.getBannerUris().observe(this, this::updateBanners);
        viewModel.getDescriptionImages().observe(this, this::updateDescriptionMedia);
        
        viewModel.getSaveSuccess().observe(this, success -> {
            if (success) {
                Toast.makeText(this, isCreateMode ? "Đã tạo địa điểm thành công" : "Đã cập nhật thông tin thành công", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            }
        });
        
        viewModel.getError().observe(this, error -> {
            if (error != null) Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
        });
        
        viewModel.getIsLoading().observe(this, isLoading -> {
            if (btnSave != null) btnSave.setEnabled(!isLoading);
        });
    }

    private void initToolbar() {
        View toolbar = findViewById(R.id.layout_toolbar);
        if (toolbar != null) {
            ImageView btnBack = toolbar.findViewById(R.id.btnBack);
            TextView txtTitle = toolbar.findViewById(R.id.txtTitle);
            if (txtTitle != null) {
                txtTitle.setText(isCreateMode ? "Thêm địa điểm mới" : "Chỉnh sửa thông tin");
            }
            if (btnBack != null) btnBack.setOnClickListener(v -> finish());
        }
    }

    private void initViews() {
        etRestaurantName = setupInput(R.id.layoutRestaurantNameInput, R.drawable.ic_restaurant, getString(R.string.hint_restaurant_name), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        etDescription = findViewById(R.id.etDescription);
        etPhone = setupInput(R.id.layoutPhoneInput, R.drawable.ic_phone, getString(R.string.hint_phone), InputType.TYPE_CLASS_PHONE);
        etEmail = setupInput(R.id.layoutEmailInput, R.drawable.ic_email, getString(R.string.hint_email), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        etWebsite = setupInput(R.id.layoutWebsiteInput, R.drawable.ic_global, getString(R.string.hint_website), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        etAddress = findViewById(R.id.etAddress);
        
        setupServiceInputs();

        imgAvatarPreview = findViewById(R.id.imgAvatarPreview);
        vpBannerGallery = findViewById(R.id.vpBannerGallery);
        tvOpenTime = findViewById(R.id.tvOpenTime);
        tvCloseTime = findViewById(R.id.tvCloseTime);
        tvBannerCount = findViewById(R.id.tvBannerCount);
        tvMediaCount = findViewById(R.id.tvMediaCount);
        btnSelectOpenTime = findViewById(R.id.btnSelectOpenTime);
        btnSelectCloseTime = findViewById(R.id.btnSelectCloseTime);
        btnChooseFromMap = findViewById(R.id.btnChooseFromMap);
        
        View layoutSave = findViewById(R.id.layoutSave);
        btnSave = layoutSave.findViewById(R.id.btnConfirm);
        btnSave.setText(R.string.btn_save);
        
        btnChangeBanner = findViewById(R.id.btnManageBanner);
        btnChangeAvatar = findViewById(R.id.btnChangeAvatar);
        btnAddIntroductionMedia = findViewById(R.id.btnAddIntroductionMedia);
        rvIntroductionMedia = findViewById(R.id.rvIntroductionMedia);
        spCuisine = findViewById(R.id.spCuisine);
    }

    private EditText setupInput(int layoutId, int iconRes, String hint, int inputType) {
        View inputLayout = findViewById(layoutId);
        if (inputLayout == null) return null;
        ImageView icon = inputLayout.findViewById(R.id.imgIcon);
        EditText input = inputLayout.findViewById(R.id.edtInput);
        if (icon != null) icon.setImageResource(iconRes);
        if (input != null) {
            input.setHint(hint);
            input.setInputType(inputType);
        }
        return input;
    }

    private void setupServiceInputs() {
        etPriceRange = setupInput(R.id.layoutPriceRangeInput, R.drawable.ic_money, getString(R.string.hint_price_range), InputType.TYPE_CLASS_TEXT);
        etWifi = setupInput(R.id.layoutWifiInput, R.drawable.ic_global, getString(R.string.hint_wifi), InputType.TYPE_CLASS_TEXT);
        etDelivery = setupInput(R.id.layoutDeliveryInput, R.drawable.ic_bag, getString(R.string.hint_delivery), InputType.TYPE_CLASS_TEXT);
        etCapacity = setupInput(R.id.layoutCapacityInput, R.drawable.ic_user, getString(R.string.hint_capacity), InputType.TYPE_CLASS_TEXT);
        etPayment = setupInput(R.id.layoutPaymentInput, R.drawable.ic_money, getString(R.string.hint_payment), InputType.TYPE_CLASS_TEXT);
    }

    private void setupRecyclerView() {
        imageAdapter = new ImageEditAdapter(new ArrayList<>(), position -> viewModel.removeDescriptionMedia(position));
        rvIntroductionMedia.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvIntroductionMedia.setAdapter(imageAdapter);
    }

    private void displayData(Place place) {
        if (place == null) return;
        etRestaurantName.setText(safeText(place.getPlaceName()));
        etDescription.setText(safeText(place.getDescription()));
        etPhone.setText(safeText(place.getPhone()));
        etEmail.setText(safeText(place.getEmail()));
        etWebsite.setText(safeText(place.getWebsite()));

        if (place.getLocation() != null) {
            etAddress.setText(safeText(place.getLocation().getAddress()));
        }

        selectCategoryInSpinner(place);
        tvOpenTime.setText(formatTime(place.getOpenTimeMillis()));
        tvCloseTime.setText(formatTime(place.getCloseTimeMillis()));
    }

    private void updateCategories(List<Category> categories) {
        categoryList.clear();
        categoryList.addAll(categories);
        ArrayAdapter<Category> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCuisine.setAdapter(adapter);

        Place place = viewModel.getPlaceLiveData().getValue();
        if (place != null) selectCategoryInSpinner(place);
    }

    private void selectCategoryInSpinner(Place place) {
        if (place == null || categoryList == null || place.getCuisine() == null) return;
        for (int i = 0; i < categoryList.size(); i++) {
            if (place.getCuisine().equalsIgnoreCase(categoryList.get(i).getCategoryName())) {
                spCuisine.setSelection(i);
                break;
            }
        }
    }

    private void updateBanners(List<String> uris) {
        if (uris == null) uris = new ArrayList<>();
        if (bannerAdapter == null) {
            bannerAdapter = new BannerAdapter(this, uris);
            vpBannerGallery.setAdapter(bannerAdapter);
            bannerAdapter.setOnBannerClickListener(new BannerAdapter.OnBannerClickListener() {
                @Override public void onBannerClick(int position) {}
                @Override public void onBannerLongClick(int position) { showDeleteBannerDialog(position); }
            });
            setupAutoScroll();
        } else {
            bannerAdapter.updateData(uris);
        }
        if (uris.size() > 1) startAutoScroll(); else stopAutoScroll();
        updateBannerCount(uris.size());
    }

    private void updateDescriptionMedia(List<Image> images) {
        imageAdapter.updateData(images != null ? images : new ArrayList<>());
        updateMediaCount(images);
    }

    private void setClickListeners() {
        btnSelectOpenTime.setOnClickListener(v -> showTimePicker(true));
        btnSelectCloseTime.setOnClickListener(v -> showTimePicker(false));
        btnSave.setOnClickListener(v -> saveChanges());
        btnChangeAvatar.setOnClickListener(v -> pickAvatarLauncher.launch("image/*"));
        btnChangeBanner.setOnClickListener(v -> showBannerManagementDialog());
        btnAddIntroductionMedia.setOnClickListener(v -> pickDescriptionMediaLauncher.launch("image/*"));
        btnChooseFromMap.setOnClickListener(v -> showLocationPickerDialog());
    }

    private void saveChanges() {
        String name = etRestaurantName.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String web = etWebsite.getText().toString().trim();
        String addr = etAddress.getText().toString().trim();

        Category selectedCategory = null;
        if (spCuisine.getSelectedItem() instanceof Category) {
            selectedCategory = (Category) spCuisine.getSelectedItem();
        }

        Place place = viewModel.getPlaceLiveData().getValue();
        if (place == null) return;

        viewModel.savePlace(name, desc, phone, email, web, addr, selectedCategory, place.getOpenTimeMillis(), place.getCloseTimeMillis());
    }

    private void showTimePicker(boolean isOpenTime) {
        Place place = viewModel.getPlaceLiveData().getValue();
        if (place == null) return;

        long currentMillis = isOpenTime ? place.getOpenTimeMillis() : place.getCloseTimeMillis();
        if (currentMillis <= 0) currentMillis = isOpenTime ? toMillis(8, 0) : toMillis(22, 0);

        int minutes = (int) (currentMillis / (60 * 1000));
        int hour = (minutes / 60) % 24;
        int minute = minutes % 60;

        new TimePickerDialog(this, (view, hourOfDay, minuteOfHour) -> {
            long millis = toMillis(hourOfDay, minuteOfHour);
            if (isOpenTime) {
                place.setOpenTimeMillis(millis);
                tvOpenTime.setText(formatTime(millis));
            } else {
                place.setCloseTimeMillis(millis);
                tvCloseTime.setText(formatTime(millis));
            }
        }, hour, minute, true).show();
    }

    private void showBannerManagementDialog() {
        List<String> currentBanners = viewModel.getBannerUris().getValue();
        tempBannerUris = new ArrayList<>(currentBanners != null ? currentBanners : new ArrayList<>());

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_banner_management, null);
        builder.setView(dialogView);

        TextView tvBannerCountDialog = dialogView.findViewById(R.id.tvBannerCountDialog);
        RecyclerView rvBannerGrid = dialogView.findViewById(R.id.rvBannerGrid);
        LinearLayout llEmptyBanner = dialogView.findViewById(R.id.llEmptyBanner);
        
        bannerGridAdapter = new BannerGridAdapter(this, tempBannerUris);
        bannerGridAdapter.setOnBannerItemClickListener(new BannerGridAdapter.OnBannerItemClickListener() {
            @Override
            public void onDeleteClick(int position) {
                tempBannerUris.remove(position);
                bannerGridAdapter.updateData(tempBannerUris);
                updateDialogBannerCount(tvBannerCountDialog);
                updateDialogEmptyState(llEmptyBanner, rvBannerGrid);
            }
        });

        rvBannerGrid.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvBannerGrid.setAdapter(bannerGridAdapter);

        updateDialogBannerCount(tvBannerCountDialog);
        updateDialogEmptyState(llEmptyBanner, rvBannerGrid);

        dialogView.findViewById(R.id.btnChoosePhoto).setOnClickListener(v -> pickBannerLauncher.launch("image/*"));
        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> bannerDialog.dismiss());
        dialogView.findViewById(R.id.btnConfirm).setOnClickListener(v -> {
            viewModel.getBannerUris().setValue(tempBannerUris);
            bannerDialog.dismiss();
        });

        bannerDialog = builder.create();
        if (bannerDialog.getWindow() != null) bannerDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        bannerDialog.show();
    }

    private void showLocationPickerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_location_picker, null);
        builder.setView(dialogView);

        TextView tvSelectedAddress = dialogView.findViewById(R.id.tvSelectedAddress);
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        String currentAddress = etAddress.getText().toString().trim();
        if (!currentAddress.isEmpty()) tvSelectedAddress.setText(currentAddress);

        AlertDialog locationDialog = builder.create();

        mapFragment.getMapAsync(map -> {
            googleMap = map;
            if (checkLocationPermission()) {
                map.setMyLocationEnabled(true);
                map.getUiSettings().setMyLocationButtonEnabled(true);
            }
            LatLng defaultLoc = new LatLng(21.0285, 105.8542);
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLoc, 12f));
            map.setOnMapClickListener(latLng -> {
                selectedLocation = latLng;
                map.clear();
                map.addMarker(new MarkerOptions().position(latLng).title("Vị trí đã chọn"));
                getAddressFromLocation(latLng, tvSelectedAddress);
            });
        });

        dialogView.findViewById(R.id.btnCurrentLocation).setOnClickListener(v -> {
            if (checkLocationPermission()) getCurrentLocation(dialogView.findViewById(R.id.progressCurrentLocation), tvSelectedAddress);
            else requestLocationPermission();
        });

        dialogView.findViewById(R.id.btnConfirm).setOnClickListener(v -> {
            String addr = tvSelectedAddress.getText().toString().trim();
            if (!addr.isEmpty() && !addr.equals("Chưa chọn địa chỉ")) {
                etAddress.setText(addr);
                if (selectedLocation != null) viewModel.updateLocation(selectedLocation.latitude, selectedLocation.longitude, addr);
                locationDialog.dismiss();
            } else Toast.makeText(this, "Vui lòng chọn địa điểm", Toast.LENGTH_SHORT).show();
        });

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> locationDialog.dismiss());
        if (locationDialog.getWindow() != null) locationDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        locationDialog.show();
    }

    private void setupAutoScroll() {
        autoScrollHandler = new Handler();
        autoScrollRunnable = new Runnable() {
            @Override
            public void run() {
                List<String> uris = viewModel.getBannerUris().getValue();
                if (uris != null && uris.size() > 1 && isAutoScrolling) {
                    vpBannerGallery.setCurrentItem((vpBannerGallery.getCurrentItem() + 1) % uris.size(), true);
                    autoScrollHandler.postDelayed(this, 3000);
                }
            }
        };
    }

    private void startAutoScroll() {
        if (!isAutoScrolling) { isAutoScrolling = true; autoScrollHandler.postDelayed(autoScrollRunnable, 3000); }
    }

    private void stopAutoScroll() {
        isAutoScrolling = false; if (autoScrollHandler != null) autoScrollHandler.removeCallbacks(autoScrollRunnable);
    }

    private void updateBannerCount(int size) { if (tvBannerCount != null) tvBannerCount.setText(size + "/5"); }

    private void updateMediaCount(List<Image> images) {
        if (tvMediaCount == null) return;
        int imgCount = 0, vidCount = 0;
        if (images != null) {
            for (Image img : images) {
                if (img.getType() == Image.ImageType.DESCRIPTION) imgCount++;
                else if (img.getType() == Image.ImageType.VIDEO) vidCount++;
            }
        }
        tvMediaCount.setText(imgCount > 0 || vidCount > 0 ? imgCount + " ảnh & " + vidCount + " video" : "0/6 (Ảnh & Video)");
    }

    private void updateDialogBannerCount(TextView tv) { if (tv != null) tv.setText(tempBannerUris.size() + "/5"); }
    private void updateDialogEmptyState(View empty, View grid) {
        if (empty != null && grid != null) {
            empty.setVisibility(tempBannerUris.isEmpty() ? View.VISIBLE : View.GONE);
            grid.setVisibility(tempBannerUris.isEmpty() ? View.GONE : View.VISIBLE);
        }
    }

    private boolean checkLocationPermission() { return ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED; }
    private void requestLocationPermission() { ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE); }

    private void getCurrentLocation(ProgressBar progress, TextView tvAddr) {
        progress.setVisibility(View.VISIBLE);
        LocationRequest req = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000).build();
        LocationCallback cb = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult res) {
                if (res.getLastLocation() != null) {
                    LatLng current = new LatLng(res.getLastLocation().getLatitude(), res.getLastLocation().getLongitude());
                    selectedLocation = current;
                    if (googleMap != null) {
                        googleMap.clear();
                        googleMap.addMarker(new MarkerOptions().position(current).title("Vị trí hiện tại"));
                        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(current, 15f));
                    }
                    getAddressFromLocation(current, tvAddr);
                    progress.setVisibility(View.GONE);
                    fusedLocationClient.removeLocationUpdates(this);
                }
            }
        };
        if (checkLocationPermission()) fusedLocationClient.requestLocationUpdates(req, cb, getMainLooper());
    }

    private void getAddressFromLocation(LatLng latLng, TextView tvAddr) {
        new Thread(() -> {
            try {
                List<android.location.Address> addrs = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
                if (addrs != null && !addrs.isEmpty()) {
                    String formatted = formatAddress(addrs.get(0));
                    runOnUiThread(() -> tvAddr.setText(formatted));
                }
            } catch (Exception ignored) {}
        }).start();
    }

    private String formatAddress(android.location.Address address) {
        StringBuilder sb = new StringBuilder();
        if (address.getThoroughfare() != null) sb.append(address.getThoroughfare());
        if (address.getSubLocality() != null) { if (sb.length() > 0) sb.append(", "); sb.append(address.getSubLocality()); }
        if (address.getAdminArea() != null) { if (sb.length() > 0) sb.append(", "); sb.append(address.getAdminArea()); }
        return sb.length() > 0 ? sb.toString() : "Địa chỉ không xác định";
    }

    private void showDeleteBannerDialog(int pos) {
        new AlertDialog.Builder(this).setTitle("Xóa ảnh banner").setMessage("Bạn có muốn xóa ảnh banner này?")
                .setPositiveButton("Xóa", (d, w) -> viewModel.removeBanner(pos)).setNegativeButton("Hủy", null).show();
    }

    private void updateImagePreview(ImageView view, String url, int placeholder) {
        if (view == null) return;
        if (url == null || url.trim().isEmpty()) { view.setImageResource(placeholder); return; }
        Glide.with(this).load(url.trim()).placeholder(placeholder).error(placeholder).into(view);
    }

    private String safeText(String s) { return s != null ? s : ""; }
    private long toMillis(int h, int m) { return (long) (h * 60 + m) * 60 * 1000; }
    private String formatTime(long ms) {
        int minutes = (int) (ms / (60 * 1000));
        return String.format(Locale.getDefault(), "%02d:%02d", (minutes / 60) % 24, minutes % 60);
    }

    @Override protected void onPause() { super.onPause(); stopAutoScroll(); }
    @Override protected void onResume() { super.onResume(); if (viewModel.getBannerUris().getValue() != null && viewModel.getBannerUris().getValue().size() > 1) startAutoScroll(); }
}
