package com.example.studentfood.presentation.ui.fragment;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.studentfood.R;
import com.example.studentfood.databinding.FragmentHomePlaceBinding;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.presentation.ui.adapter.restaurant.RestaurantItem;
import com.example.studentfood.presentation.ui.adapter.restaurant.RestaurantMultiAdapter;
import com.example.studentfood.presentation.viewmodel.LocationViewModel;
import com.example.studentfood.presentation.viewmodel.PlaceViewModel;
import com.example.studentfood.utils.ViewStateUtils;

import java.util.ArrayList;
import java.util.List;

public class VendingFragment extends Fragment {

    private PlaceViewModel placeViewModel;
    private LocationViewModel locationViewModel;
    private FragmentHomePlaceBinding binding;
    
    private RestaurantMultiAdapter adapter;
    
    private double currentLat = 0.0;
    private double currentLng = 0.0;

    public VendingFragment() {
        super(R.layout.fragment_home_place);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        placeViewModel = new ViewModelProvider(requireActivity()).get(PlaceViewModel.class);
        locationViewModel = new ViewModelProvider(requireActivity()).get(LocationViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater, @Nullable android.view.ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomePlaceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ViewStateUtils.disableViewStateSaving(binding.getRoot());
        setupRecyclerView();
        setupListeners();
        observeViewModels();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupRecyclerView() {
        adapter = new RestaurantMultiAdapter(requireContext());
        binding.rvPlace.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPlace.setAdapter(adapter);
        binding.rvPlace.setHasFixedSize(false);

        // Kết nối với MainActivity để ẩn/hiện BottomNav khi cuộn
        if (requireActivity() instanceof com.example.studentfood.presentation.ui.activity.MainActivity) {
            ((com.example.studentfood.presentation.ui.activity.MainActivity) requireActivity())
                    .attachBottomNavToRecyclerView(binding.rvPlace);
        }
    }

    private void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(() -> {
            placeViewModel.forceLoadPlaces(currentLat, currentLng);
        });
    }

    private void observeViewModels() {
        locationViewModel.getSelectedLatLng().observe(getViewLifecycleOwner(), latLng -> {
            if (latLng != null) {
                currentLat = latLng.latitude;
                currentLng = latLng.longitude;
                adapter.setUserLocation(currentLat, currentLng);
            }
        });

        placeViewModel.getVendingLiveData().observe(getViewLifecycleOwner(), places -> {
            updateUI(placeViewModel.getIsLoading().getValue(), places);
        });

        placeViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            updateUI(isLoading, placeViewModel.getVendingLiveData().getValue());
            if (binding != null && Boolean.FALSE.equals(isLoading)) {
                binding.swipeRefresh.setRefreshing(false);
            }
        });
    }

    private void updateUI(Boolean isLoading, List<Place> places) {
        List<RestaurantItem> items = new ArrayList<>();
        
        // 1. Stats header
        items.add(RestaurantItem.stats(places != null ? places.size() : 0));
        
        // 2. Title
        items.add(RestaurantItem.title("Máy bán nước gần bạn"));

        if (Boolean.TRUE.equals(isLoading)) {
            // 3. Shimmer loading
            for (int i = 0; i < 5; i++) {
                items.add(RestaurantItem.shimmer());
            }
        } else if (places == null || places.isEmpty()) {
            // 4. Empty state
            items.add(RestaurantItem.empty("Không tìm thấy máy bán nước nào"));
        } else {
            // 5. Place list
            for (Place place : places) {
                items.add(RestaurantItem.place(place));
            }
        }
        
        adapter.setItems(items);
    }
}
