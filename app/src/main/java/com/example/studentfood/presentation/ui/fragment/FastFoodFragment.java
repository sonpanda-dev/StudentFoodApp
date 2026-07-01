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
import com.example.studentfood.presentation.ui.adapter.fastfood.FastFoodItem;
import com.example.studentfood.presentation.ui.adapter.fastfood.FastFoodMultiAdapter;
import com.example.studentfood.presentation.viewmodel.LocationViewModel;
import com.example.studentfood.presentation.viewmodel.PlaceViewModel;
import com.example.studentfood.utils.ViewStateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * FastFoodFragment - Hiển thị danh sách quán ăn nhanh chuẩn Production
 * Sử dụng Multi-View Type RecyclerView để tối ưu performance.
 */
public class FastFoodFragment extends Fragment {

    private PlaceViewModel placeViewModel;
    private LocationViewModel locationViewModel;
    private FragmentHomePlaceBinding binding;
    
    private FastFoodMultiAdapter adapter;
    
    private double currentLat = 0.0;
    private double currentLng = 0.0;

    public FastFoodFragment() {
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
        adapter = new FastFoodMultiAdapter(requireContext());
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

        placeViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (Boolean.TRUE.equals(isLoading)) {
                showLoadingState();
            } else {
                if (binding != null) {
                    binding.swipeRefresh.setRefreshing(false);
                }
                updateUI(placeViewModel.getFastFoodLiveData().getValue());
            }
        });

        placeViewModel.getFastFoodLiveData().observe(getViewLifecycleOwner(), this::updateUI);
    }

    private void showLoadingState() {
        List<FastFoodItem> loadingItems = new ArrayList<>();
        loadingItems.add(FastFoodItem.stats(0));
        loadingItems.add(FastFoodItem.title("Đang tìm quán..."));
        for (int i = 0; i < 5; i++) {
            loadingItems.add(FastFoodItem.shimmer());
        }
        adapter.setItems(loadingItems);
    }

    private void updateUI(List<Place> places) {
        if (Boolean.TRUE.equals(placeViewModel.getIsLoading().getValue())) return;

        List<FastFoodItem> uiItems = new ArrayList<>();
        int count = (places != null) ? places.size() : 0;

        // 1. Header Stats
        uiItems.add(FastFoodItem.stats(count));

        // 2. Section Title
        uiItems.add(FastFoodItem.title("Danh sách quán ăn nhanh"));

        // 3. Data or Empty
        if (places == null || places.isEmpty()) {
            uiItems.add(FastFoodItem.empty());
        } else {
            for (Place place : places) {
                uiItems.add(FastFoodItem.item(place));
            }
        }

        adapter.setItems(uiItems);
    }
}