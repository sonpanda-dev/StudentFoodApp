package com.example.studentfood.presentation.ui.component;

import android.Manifest;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.studentfood.R;
import com.example.studentfood.data.repository.LocationRepository;
import com.example.studentfood.data.repository.NotificationRepositoryImpl;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.presentation.ui.activity.FoodRouletteActivity;
import com.example.studentfood.presentation.ui.activity.LocationActivity;
import com.example.studentfood.presentation.ui.activity.NotificationActivity;
import com.example.studentfood.presentation.ui.activity.SearchActivity;
import com.example.studentfood.presentation.ui.dialog.LocationPermissionDialog;
import com.example.studentfood.presentation.viewmodel.HomeViewModel;
import com.example.studentfood.presentation.viewmodel.LocationViewModel;
import com.example.studentfood.utils.LocationHelper;
import com.google.android.gms.maps.model.LatLng;

public class HomeHeaderComponent {

    private final Fragment fragment;
    private View rootView;
    private final LocationViewModel locationViewModel;
    private final HomeViewModel homeViewModel;
    private final LocationHelper locationHelper;
    private final LocationRepository locationRepo;
    private final NotificationRepositoryImpl notificationRepo;

    private ActivityResultLauncher<Intent> locationLauncher;
    private ActivityResultLauncher<Intent> notificationLauncher;
    private ActivityResultLauncher<String> permissionLauncher;
    private ActivityResultLauncher<IntentSenderRequest> gpsLauncher;
    private boolean isLocationSelected = false;
    private boolean isUpdating = false;

    public HomeHeaderComponent(Fragment fragment) {
        this.fragment = fragment;
        this.locationViewModel = new ViewModelProvider(fragment.requireActivity()).get(LocationViewModel.class);
        this.homeViewModel = new ViewModelProvider(fragment).get(HomeViewModel.class);
        this.locationHelper = new LocationHelper(fragment.requireActivity());
        this.locationRepo = LocationRepository.getInstance(fragment.requireContext());
        this.notificationRepo = new NotificationRepositoryImpl(AppDatabase.getInstance(fragment.requireContext()).notificationDao());
        initLaunchers();
    }

    public void bindView(View rootView) {
        this.rootView = rootView;
        applyStatusBarPadding(rootView);
        initClickEvents();
        observeLocation();
        updateNotificationBadge();

        boolean hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                fragment.requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == android.content.pm.PackageManager.PERMISSION_GRANTED;

        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        } else {
            android.location.LocationManager lm = (android.location.LocationManager)
                    fragment.requireContext().getSystemService(android.content.Context.LOCATION_SERVICE);
            boolean gpsEnabled = false;
            try {
                gpsEnabled = lm.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER);
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (gpsEnabled) {
                autoGetLocation();
            } else {
                if (!locationViewModel.hasLocation()) {
                    showLocationDialog();
                }
            }
        }
    }

    /**
     * Set paddingTop = chieu cao status bar truc tiep len view.
     * Khong dung WindowInsetsListener vi RecyclerView item khong nhan duoc insets dispatch.
     */
    private void applyStatusBarPadding(View view) {
        int statusBarHeight = 0;
        int resourceId = view.getContext().getResources()
                .getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            statusBarHeight = view.getContext().getResources().getDimensionPixelSize(resourceId);
        }
        if (statusBarHeight <= 0) {
            statusBarHeight = Math.round(24 * view.getContext().getResources().getDisplayMetrics().density);
        }
        Log.d("HEADER_INSETS", "statusBarHeight=" + statusBarHeight);
        view.setPadding(
                view.getPaddingLeft(),
                statusBarHeight,
                view.getPaddingRight(),
                view.getPaddingBottom()
        );
    }

    private void updateNotificationBadge() {
        if (rootView == null) return;
        View dot = rootView.findViewById(R.id.notification_dot);
        if (dot == null) return;

        String userId = "USER_SON_PANDA";
        notificationRepo.getUnreadCount(userId)
                .subscribeOn(io.reactivex.rxjava3.schedulers.Schedulers.io())
                .observeOn(io.reactivex.rxjava3.android.schedulers.AndroidSchedulers.mainThread())
                .subscribe(unreadCount -> {
                    if (unreadCount > 0) {
                        dot.setVisibility(View.VISIBLE);
                    } else {
                        dot.setVisibility(View.GONE);
                    }
                }, throwable -> Log.e("HomeHeader", "Error updating notification badge", throwable));
    }

    private void initLaunchers() {
        notificationLauncher = fragment.registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> updateNotificationBadge()
        );

        locationLauncher = fragment.registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                        isLocationSelected = true;
                        Intent data = result.getData();
                        String address = data.getStringExtra("address");
                        double lat = data.getDoubleExtra("lat", 0);
                        if (lat == 0) lat = data.getDoubleExtra("latitude", 0);
                        double lng = data.getDoubleExtra("lng", 0);
                        if (lng == 0) lng = data.getDoubleExtra("longitude", 0);
                        Log.d("PANDA_HEADER", "Received Result: " + address + " (" + lat + "," + lng + ")");
                        if (lat != 0 && lng != 0 && address != null) {
                            updateAllLocationSystems(new LatLng(lat, lng), address);
                        } else if (address != null) {
                            updateAllLocationSystems(null, address);
                        }
                    } else {
                        if (!locationViewModel.hasLocation()) {
                            showLocationDialog();
                        }
                    }
                }
        );

        permissionLauncher = fragment.registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        autoGetLocation();
                    } else {
                        showLocationDialog();
                    }
                }
        );

        gpsLauncher = fragment.registerForActivityResult(
                new ActivityResultContracts.StartIntentSenderForResult(),
                result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK) {
                        autoGetLocation();
                    } else {
                        showLocationDialog();
                    }
                }
        );
    }

    private void showLocationDialog() {
        LocationPermissionDialog dialog = new LocationPermissionDialog();
        dialog.setCancelable(false);
        dialog.setActions(
                this::openLocationPicker,
                () -> {
                    boolean hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                            fragment.requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                            == android.content.pm.PackageManager.PERMISSION_GRANTED;
                    if (!hasPermission) {
                        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
                    } else {
                        locationHelper.checkGpsSettings(gpsLauncher, new LocationHelper.LocationListener() {
                            @Override
                            public void onLocationUpdated(LatLng latLng, String address) {
                                updateAllLocationSystems(latLng, address);
                            }
                            @Override
                            public void onPermissionDenied() {
                                showLocationDialog();
                            }
                        });
                    }
                },
                this::autoGetLocation
        );
        if (!fragment.isStateSaved()) {
            dialog.show(fragment.getParentFragmentManager(), "LocationDialog");
        }
    }

    private void autoGetLocation() {
        android.location.LocationManager lm = (android.location.LocationManager)
                fragment.requireContext().getSystemService(android.content.Context.LOCATION_SERVICE);
        if (!lm.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)) {
            showLocationDialog();
            return;
        }
        locationHelper.startLocationUpdates(new LocationHelper.LocationListener() {
            @Override
            public void onLocationUpdated(LatLng latLng, String address) {
                updateAllLocationSystems(latLng, address);
                locationHelper.stop();
            }
            @Override
            public void onPermissionDenied() {
                locationHelper.stop();
                showLocationDialog();
            }
        });
    }

    private void updateAllLocationSystems(LatLng latLng, String address) {
        if (latLng == null || address == null) return;
        locationRepo.updateUserLocation(latLng);
        locationViewModel.setLocation(latLng, address);
        Log.d("PANDA_HEADER", "Location Updated: " + address);
    }

    private void initClickEvents() {
        rootView.findViewById(R.id.location_bar).setOnClickListener(v -> openLocationPicker());
        rootView.findViewById(R.id.btn_edit_location).setOnClickListener(v -> openLocationPicker());
        rootView.findViewById(R.id.btn_search).setOnClickListener(v ->
                fragment.startActivity(new Intent(fragment.getContext(), SearchActivity.class)));
        rootView.findViewById(R.id.btn_notification).setOnClickListener(v ->
                notificationLauncher.launch(new Intent(fragment.getContext(), NotificationActivity.class)));
        rootView.findViewById(R.id.btn_roulette).setOnClickListener(v ->
                fragment.startActivity(new Intent(fragment.getContext(), FoodRouletteActivity.class)));
    }

    private void observeLocation() {
        TextView txtLocation = rootView.findViewById(R.id.txt_location);
        locationViewModel.getSelectedAddress().observe(fragment.getViewLifecycleOwner(), address -> {
            if (address != null) {
                txtLocation.setText(address);
                if (locationViewModel.hasLocation()) {
                    LatLng currentPos = locationViewModel.getCurrentLatLng();
                    homeViewModel.loadHomeDataWithLocation(currentPos.latitude, currentPos.longitude);
                }
            }
        });
    }

    private void openLocationPicker() {
        Intent intent = new Intent(fragment.getContext(), LocationActivity.class);
        locationLauncher.launch(intent);
    }

    /** Dừng GPS khi HomeFragment destroy view — tránh leak kênh GMS. */
    public void release() {
        locationHelper.stop();
    }
}
