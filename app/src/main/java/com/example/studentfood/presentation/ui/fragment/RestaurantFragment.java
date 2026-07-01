package com.example.studentfood.presentation.ui.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studentfood.R;
import com.example.studentfood.databinding.FragmentHomePlaceBinding;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.presentation.ui.adapter.restaurant.RestaurantItem;
import com.example.studentfood.presentation.ui.adapter.restaurant.RestaurantMultiAdapter;
import com.example.studentfood.presentation.ui.component.WeatherComponent;
import com.example.studentfood.presentation.viewmodel.HomeViewModel;
import com.example.studentfood.presentation.viewmodel.HybridRestaurantViewModel;
import com.example.studentfood.presentation.viewmodel.LocationViewModel;
import com.example.studentfood.presentation.viewmodel.SpendingViewModel;
import com.example.studentfood.presentation.viewmodel.UserViewModel;
import com.example.studentfood.data.repository.WeatherProvider;
import com.example.studentfood.data.manager.LocationManager;
import com.example.studentfood.utils.LoadingStateManager;
import com.example.studentfood.utils.ViewStateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * RestaurantFragment - Hiển thị thông tin nhà hàng
 * Bao gồm: Banner, Category, Weather, Top/Nearby/All Restaurants
 * Sử dụng NestedScrollView và shared ViewModels
 */
public class RestaurantFragment extends Fragment {

    // Shared ViewModels - Dùng requireActivity() để chia sẻ với HomeFragment
    private HomeViewModel homeViewModel;
    private HybridRestaurantViewModel hybridViewModel;
    private LocationViewModel locationViewModel;
    private SpendingViewModel spendingViewModel;
    private UserViewModel userViewModel;
    private LoadingStateManager loadingStateManager;
    
    // WeatherProvider - Single Source of Truth cho weather data
    private WeatherProvider weatherProvider;
    
    // LocationManager for centralized GPS
    private LocationManager locationManager;
    
    // UI Components
    private FragmentHomePlaceBinding binding;
    private WeatherComponent weatherComponent;
    private RestaurantMultiAdapter multiAdapter;

    // Loading & Refresh UI - Removed as using ViewBinding
    
    // Location tracking
    private double currentLat = 0.0;
    private double currentLng = 0.0;

    public RestaurantFragment() {
        super(R.layout.fragment_home_place);
    }

    /**
     * Khởi tạo fragment và thiết lập các ViewModels dùng chung với Activity.
     * Sử dụng requireActivity() để chia sẻ data với HomeFragment và các fragment khác.
     * Khởi tạo WeatherProvider và LocationManager dưới dạng singleton.
     * 
     * @param savedInstanceState Bundle chứa trạng thái đã lưu (nếu có)
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Dùng shared ViewModel scope để chia sẻ data với HomeFragment
        homeViewModel = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);
        hybridViewModel = new ViewModelProvider(requireActivity()).get(HybridRestaurantViewModel.class);
        locationViewModel = new ViewModelProvider(requireActivity()).get(LocationViewModel.class);
        spendingViewModel = new ViewModelProvider(requireActivity()).get(SpendingViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        loadingStateManager = new ViewModelProvider(requireActivity()).get(LoadingStateManager.class);
        
        // Initialize WeatherProvider as singleton
        weatherProvider = WeatherProvider.getInstance();
        
        // Initialize LocationManager
        locationManager = LocationManager.getInstance(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater, @Nullable android.view.ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomePlaceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /**
     * Khởi tạo view sau khi được tạo và thiết lập các observers.
     * Khởi tạo UI components và bắt đầu quá trình load dữ liệu ban đầu.
     * 
     * @param view View của fragment được inflate từ layout
     * @param savedInstanceState Bundle chứa trạng thái đã lưu (nếu có)
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ViewStateUtils.disableViewStateSaving(binding.getRoot());

        initViews(view);
        observeViewModels();
        
        // Consolidate initial data loading to prevent hitting Overpass rate limits
        initializeData();
        
        Log.d("RestaurantFragment", "RestaurantFragment initialized");
    }

    // Flag để tránh load lại data nhiều lần
    private boolean isDataInitialized = false;
    private boolean isWeatherComponentInitialized = false;

    /**
     * Gom nhóm việc tải dữ liệu ban đầu để tránh gọi API Overpass quá nhiều lần.
     * Thực hiện theo thứ tự: Location → Weather → Categories → Restaurants.
     * Sử dụng flag để tránh load lại data nhiều lần không cần thiết.
     */
    private void initializeData() {
        // Tránh load lại data nếu đã được khởi tạo
        if (isDataInitialized) {
            Log.d("RestaurantFragment", "Data already initialized, skipping");
            return;
        }
        Log.d("RestaurantFragment", "initializeData called");
        
        // Categories are handled in HomeFragment - removed from this fragment

        // Get location and fetch data if available
        com.google.android.gms.maps.model.LatLng savedLocation = locationViewModel.getSelectedLatLng().getValue();
        if (savedLocation != null && savedLocation.latitude != 0 && savedLocation.longitude != 0) {
            currentLat = savedLocation.latitude;
            currentLng = savedLocation.longitude;
            multiAdapter.setUserLocation(currentLat, currentLng);
            
            // Check if HybridViewModel already has data, if not load it
            if (hybridViewModel.getAllRestaurants().getValue() == null || hybridViewModel.getAllRestaurants().getValue().isEmpty()) {
                Log.d("RestaurantFragment", "Init: Loading restaurants from saved location");
                hybridViewModel.updateUserLocation(currentLat, currentLng);
                // Weather sẽ được update bởi HomeFragment/HomeViewModel khi location thay đổi
            }
        } else {
            // Wait for LocationViewModel to provide location via observeViewModels
            Log.d("RestaurantFragment", "Init: Waiting for GPS location observer");
        }
        
        isDataInitialized = true;
    }

    /**
     * Khởi tạo các UI components và thiết lập các listeners.
     * @param view View chính của fragment chứa các UI components
     */
    private void initViews(View view) {
        setupRecyclerView();

        // Setup SwipeRefresh
        binding.swipeRefresh.setOnRefreshListener(this::fetchData);

        // Hiển thị loading ban đầu
        updateUI();
    }

    private void setupRecyclerView() {
        multiAdapter = new RestaurantMultiAdapter(requireContext());
        multiAdapter.setOnPlaceClickListener(place -> {
            // Handle place click
        });
        binding.rvPlace.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPlace.setAdapter(multiAdapter);
        binding.rvPlace.setHasFixedSize(false);

        // Kết nối với MainActivity để ẩn/hiện BottomNav khi cuộn
        if (requireActivity() instanceof com.example.studentfood.presentation.ui.activity.MainActivity) {
            ((com.example.studentfood.presentation.ui.activity.MainActivity) requireActivity())
                .attachBottomNavToRecyclerView(binding.rvPlace);
        }
    }
    

    /**
     * Theo dõi các LiveData từ ViewModels và cập nhật UI tương ứng.
     */
    private void observeViewModels() {
        hybridViewModel.getIsLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
            if (binding != null && isLoading != null && !isLoading) {
                binding.swipeRefresh.setRefreshing(false);
            }
            updateUI();
        });
        
        hybridViewModel.getTopRatedRestaurants().observe(getViewLifecycleOwner(), restaurants -> updateUI());
        hybridViewModel.getRestaurantsLiveData().observe(getViewLifecycleOwner(), restaurants -> updateUI());
        hybridViewModel.getAllRestaurants().observe(getViewLifecycleOwner(), restaurants -> updateUI());

        if (!isWeatherComponentInitialized) {
            weatherComponent = new WeatherComponent(requireContext(), requireView(), getViewLifecycleOwner(), homeViewModel, this);
            isWeatherComponentInitialized = true;
        }
        
        locationViewModel.getSelectedLatLng().observe(getViewLifecycleOwner(), latLng -> {
            if (latLng != null && latLng.latitude != 0 && latLng.longitude != 0) {
                currentLat = latLng.latitude;
                currentLng = latLng.longitude;
                multiAdapter.setUserLocation(currentLat, currentLng);
                
                Boolean significant = locationViewModel.getLocationChangedSignificantly().getValue();
                if (significant != null && significant) {
                    hybridViewModel.updateUserLocation(currentLat, currentLng);
                } else if (hybridViewModel.getAllRestaurants().getValue() == null || hybridViewModel.getAllRestaurants().getValue().isEmpty()) {
                    hybridViewModel.updateUserLocation(currentLat, currentLng);
                }
            }
        });
        
        hybridViewModel.getErrorMessageLiveData().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) Log.e("RestaurantFragment", "Error: " + msg);
        });

        userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) spendingViewModel.loadSpendingData(user.getUserId());
        });
    }

    private void updateUI() {
        if (binding == null || multiAdapter == null) return;
        List<RestaurantItem> items = new ArrayList<>();
        boolean isLoading = Boolean.TRUE.equals(hybridViewModel.getIsLoadingLiveData().getValue());

        List<Place> topRated = hybridViewModel.getTopRatedRestaurants().getValue();
        List<Place> nearby = hybridViewModel.getRestaurantsLiveData().getValue();
        List<Place> all = hybridViewModel.getAllRestaurants().getValue();

        if (isLoading && (topRated == null || topRated.isEmpty()) && (nearby == null || nearby.isEmpty()) && (all == null || all.isEmpty())) {
            // Initial loading state
            addShimmerSection(items, "Top nhà hàng", true);
            addShimmerSection(items, "Nhà hàng gần bạn", true);
            addShimmerSection(items, "Tất cả nhà hàng", false);
            multiAdapter.setItems(items);
            return;
        }

        // 1. Top Rated Section -> Horizontal
        if (topRated != null && !topRated.isEmpty()) {
            items.add(new RestaurantItem(RestaurantItem.Type.HORIZONTAL_LIST, topRated, "Top nhà hàng"));
        } else if (isLoading) {
            List<Place> dummy = new ArrayList<>();
            dummy.add(null); // Signal for shimmer
            items.add(new RestaurantItem(RestaurantItem.Type.HORIZONTAL_LIST, dummy, "Top nhà hàng"));
        }

        // 2. Nearby Section -> Horizontal
        if (nearby != null && !nearby.isEmpty()) {
            items.add(new RestaurantItem(RestaurantItem.Type.HORIZONTAL_LIST, nearby, "Nhà hàng gần bạn"));
        } else if (isLoading) {
            List<Place> dummy = new ArrayList<>();
            dummy.add(null); // Signal for shimmer
            items.add(new RestaurantItem(RestaurantItem.Type.HORIZONTAL_LIST, dummy, "Nhà hàng gần bạn"));
        }

        // 3. All Restaurants Section -> Vertical
        if (all != null && !all.isEmpty()) {
            items.add(new RestaurantItem(RestaurantItem.Type.VERTICAL_LIST, all, "Tất cả nhà hàng"));
        } else if (isLoading) {
            List<Place> dummy = new ArrayList<>();
            dummy.add(null); // Signal for shimmer
            items.add(new RestaurantItem(RestaurantItem.Type.VERTICAL_LIST, dummy, "Tất cả nhà hàng"));
        } else if (items.isEmpty()) {
            items.add(new RestaurantItem(RestaurantItem.Type.EMPTY_STATE, null, "Không tìm thấy nhà hàng nào quanh đây"));
        }

        multiAdapter.setItems(items);
    }

    private void addShimmerSection(List<RestaurantItem> items, String title, boolean isHorizontal) {
        if (!isHorizontal) {
            List<Place> dummy = new ArrayList<>();
            dummy.add(null);
            items.add(new RestaurantItem(RestaurantItem.Type.VERTICAL_LIST, dummy, title));
        } else {
            List<Place> dummy = new ArrayList<>();
            dummy.add(null);
            items.add(new RestaurantItem(RestaurantItem.Type.HORIZONTAL_LIST, dummy, title));
        }
    }

    /**
     * Thực hiện tải lại dữ liệu khi người dùng pull-to-refresh.
     */
    private void fetchData() {
        if (currentLat != 0 && currentLng != 0) {
            hybridViewModel.updateUserLocation(currentLat, currentLng);
        } else {
            binding.swipeRefresh.setRefreshing(false);
        }
    }

    @Override
    public void onDestroyView() {
        isWeatherComponentInitialized = false;
        super.onDestroyView();
        binding = null;
        Log.d("RestaurantFragment", "RestaurantFragment destroyed");
    }
}
