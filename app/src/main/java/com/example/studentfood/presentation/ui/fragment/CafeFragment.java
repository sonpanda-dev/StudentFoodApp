package com.example.studentfood.presentation.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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

/**
 * CafeFragment - Hiển thị danh sách quán cà phê chuẩn Production
 * Sử dụng Multi-View Type RecyclerView để tối ưu performance.
 */
import android.content.Intent;
import com.example.studentfood.presentation.ui.activity.PlaceDetailActivity;

public class CafeFragment extends Fragment {

    private PlaceViewModel placeViewModel;
    private LocationViewModel locationViewModel;
    private FragmentHomePlaceBinding binding;
    private RestaurantMultiAdapter adapter;

    private double currentLat = 0.0;
    private double currentLng = 0.0;

    private void setupRecyclerView() {
        adapter = new RestaurantMultiAdapter(requireContext());
        adapter.setOnPlaceClickListener(place -> {
            Intent intent = new Intent(requireContext(), PlaceDetailActivity.class);
            intent.putExtra(PlaceDetailActivity.DATA_TYPE, PlaceDetailActivity.TYPE_OSM_PLACE);
            intent.putExtra(PlaceDetailActivity.EXTRA_PLACE, (android.os.Parcelable) place);
            intent.putExtra(PlaceDetailActivity.EXTRA_USER_LAT, currentLat);
            intent.putExtra(PlaceDetailActivity.EXTRA_USER_LNG, currentLng);
            startActivity(intent);
        });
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
        // Lắng nghe vị trí
        locationViewModel.getSelectedLatLng().observe(getViewLifecycleOwner(), latLng -> {
            if (latLng != null) {
                currentLat = latLng.latitude;
                currentLng = latLng.longitude;
                adapter.setUserLocation(currentLat, currentLng);
            }
        });

        // Lắng nghe dữ liệu và trạng thái loading đồng thời
        placeViewModel.getCafeLiveData().observe(getViewLifecycleOwner(), this::buildDisplayList);
        placeViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (binding != null && Boolean.FALSE.equals(isLoading)) {
                binding.swipeRefresh.setRefreshing(false);
            }
            buildDisplayList(placeViewModel.getCafeLiveData().getValue());
        });
    }

    /**
     * Data-Driven UI: Build danh sách các item để hiển thị dựa trên trạng thái hiện tại.
     */
    private void buildDisplayList(List<Place> places) {
        if (adapter == null) return;
        List<RestaurantItem> displayItems = new ArrayList<>();
        boolean isLoading = Boolean.TRUE.equals(placeViewModel.getIsLoading().getValue());
        
        // 1. Luôn thêm Stats Header (với số lượng hiện có hoặc 0)
        int count = (places != null) ? places.size() : 0;
        displayItems.add(RestaurantItem.stats(count));
        
        // 2. Tiêu đề phần
        displayItems.add(RestaurantItem.title("Quán nước gần bạn"));

        if (isLoading) {
            // 3. Trạng thái Loading: Thêm Shimmer items
            for (int i = 0; i < 5; i++) {
                displayItems.add(RestaurantItem.shimmer());
            }
        } else if (places == null || places.isEmpty()) {
            // 4. Trạng thái Trống
            displayItems.add(RestaurantItem.empty("Không tìm thấy quán nước nào"));
        } else {
            // 5. Trạng thái có Dữ liệu
            for (Place p : places) {
                displayItems.add(RestaurantItem.place(p));
            }
        }

        adapter.setItems(displayItems);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}