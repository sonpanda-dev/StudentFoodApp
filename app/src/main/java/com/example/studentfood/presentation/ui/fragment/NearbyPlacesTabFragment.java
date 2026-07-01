package com.example.studentfood.presentation.ui.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.example.studentfood.R;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.presentation.ui.adapter.PlaceAdapter;
import com.example.studentfood.presentation.viewmodel.PlaceViewModel;
import com.example.studentfood.utils.LoadingStateManager;

public class NearbyPlacesTabFragment extends Fragment {

    public static final int TYPE_MARKET  = 0; // Ch? & Siêu thi?
    public static final int TYPE_VENDING = 1; // Máy bán n??c
    public static final int TYPE_CAFE    = 2; // Cafe
    public static final int TYPE_FASTFOOD = 3; // Fast Food
    public static final int TYPE_RESTAURANT = 4; // Restaurant

    private static final String ARG_TYPE = "type";

    private int tabType;
    private PlaceViewModel placeViewModel;
    private PlaceAdapter adapter;
    private double userLat = 0, userLng = 0;
    private LoadingStateManager loadingStateManager;

    public interface OnPlaceSelectedListener {
        void onPlaceSelected(Place place);
    }
    private OnPlaceSelectedListener routeListener;

    public static NearbyPlacesTabFragment newInstance(int type) {
        NearbyPlacesTabFragment f = new NearbyPlacesTabFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_TYPE, type);
        f.setArguments(args);
        return f;
    }

    public void setOnPlaceSelectedListener(OnPlaceSelectedListener l) { this.routeListener = l; }

    public void setUserLocation(double lat, double lng) {
        this.userLat = lat;
        this.userLng = lng;
        if (adapter != null) adapter.setUserLocation(lat, lng);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tabType = getArguments() != null ? getArguments().getInt(ARG_TYPE, TYPE_MARKET) : TYPE_MARKET;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_nearby_places, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        placeViewModel = new ViewModelProvider(requireActivity()).get(PlaceViewModel.class);
        loadingStateManager = new ViewModelProvider(requireActivity()).get(LoadingStateManager.class);

        TextView txtTitle = view.findViewById(R.id.txtPlaceTitle);
        ProgressBar progress = view.findViewById(R.id.progressPlaces);
        View layoutEmpty = view.findViewById(R.id.layoutEmpty);
        TextView txtEmpty = view.findViewById(R.id.txtEmptyPlaces);
        RecyclerView rv = view.findViewById(R.id.rvPlaces);

        String title;
        switch (tabType) {
            case TYPE_VENDING: title = "Máy bán nước gần đây"; break;
            case TYPE_CAFE: title = "Quán cà phê gần đây"; break;
            case TYPE_FASTFOOD: title = "Đồ ăn nhanh gần đây"; break;
            case TYPE_RESTAURANT: title = "Nhà hàng gần đây"; break;
            default: title = "Chợ & Siêu thị gần đây"; break;
        }
        txtTitle.setText(title);

        adapter = new PlaceAdapter(requireContext(), PlaceAdapter.TYPE_VERTICAL);
        adapter.setUserLocation(userLat, userLng);
        adapter.setOnItemClickListener(place -> {
            if (routeListener != null) {
                routeListener.onPlaceSelected(place);
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);
        rv.setHasFixedSize(false);

        // Kết nối với MainActivity để ẩn/hiện BottomNav khi cuộn
        if (requireActivity() instanceof com.example.studentfood.presentation.ui.activity.MainActivity) {
            ((com.example.studentfood.presentation.ui.activity.MainActivity) requireActivity())
                    .attachBottomNavToRecyclerView(rv);
        }

        com.facebook.shimmer.ShimmerFrameLayout shimmerNearby = view.findViewById(R.id.shimmerNearby);
        
        // Register shimmer với LoadingStateManager
        String loadingType = getLoadingTypeForTab(tabType);
        if (shimmerNearby != null) {
            loadingStateManager.registerShimmer(loadingType, shimmerNearby);
            Log.d("NearbyTab" + tabType, "Shimmer registered successfully for type: " + loadingType);
        } else {
            Log.e("NearbyTab" + tabType, "ShimmerNearby is NULL! Check layout ID: shimmerNearby");
        }
        if (rv != null) {
            loadingStateManager.registerContentView(loadingType, rv);
            Log.d("NearbyTab" + tabType, "RecyclerView registered successfully for type: " + loadingType);
        } else {
            Log.e("NearbyTab" + tabType, "RecyclerView is NULL! Check layout ID: rvPlaces");
        }

        // Chỉ load dữ liệu nếu chưa có data nào
        // Không refresh khi chuyển tab - giữ nguyên state
        if (userLat != 0 && userLng != 0) {
            if (!placeViewModel.hasAnyData()) {
                placeViewModel.loadPlaces(userLat, userLng);
            }
        }

        if (tabType == TYPE_VENDING) {
            placeViewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
                if (loading) {
                    loadingStateManager.startLoading(loadingType);
                } else {
                    loadingStateManager.stopLoading(loadingType);
                }
            });
            placeViewModel.getVendingLiveData().observe(getViewLifecycleOwner(), places -> {
                if (adapter != null) adapter.updateData(places);
                updateEmptyState(placeViewModel.getIsLoading().getValue(), places, layoutEmpty, rv);
            });
        } else if (tabType == TYPE_CAFE) {
            placeViewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
                if (loading) {
                    loadingStateManager.startLoading(loadingType);
                } else {
                    loadingStateManager.stopLoading(loadingType);
                }
            });
            placeViewModel.getCafeLiveData().observe(getViewLifecycleOwner(), places -> {
                if (adapter != null) adapter.updateData(places);
                updateEmptyState(placeViewModel.getIsLoading().getValue(), places, layoutEmpty, rv);
            });
        } else if (tabType == TYPE_FASTFOOD) {
            placeViewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
                if (loading) {
                    loadingStateManager.startLoading(loadingType);
                } else {
                    loadingStateManager.stopLoading(loadingType);
                }
            });
            placeViewModel.getFastFoodLiveData().observe(getViewLifecycleOwner(), places -> {
                if (adapter != null) adapter.updateData(places);
                updateEmptyState(placeViewModel.getIsLoading().getValue(), places, layoutEmpty, rv);
            });
        } else if (tabType == TYPE_RESTAURANT) {
            placeViewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
                if (loading) {
                    loadingStateManager.startLoading(loadingType);
                } else {
                    loadingStateManager.stopLoading(loadingType);
                }
            });
            placeViewModel.getRestaurantLiveData().observe(getViewLifecycleOwner(), places -> {
                if (adapter != null) adapter.updateData(places);
                updateEmptyState(placeViewModel.getIsLoading().getValue(), places, layoutEmpty, rv);
            });
        } else {
            placeViewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
                if (loading) {
                    loadingStateManager.startLoading(loadingType);
                } else {
                    loadingStateManager.stopLoading(loadingType);
                }
            });
            placeViewModel.getMarketsLiveData().observe(getViewLifecycleOwner(), places -> {
                if (adapter != null) adapter.updateData(places);
                updateEmptyState(placeViewModel.getIsLoading().getValue(), places, layoutEmpty, rv);
            });
        }
    }

    private void updateLoadingState(Boolean isLoading, com.facebook.shimmer.ShimmerFrameLayout shimmer, ProgressBar progress, TextView txtEmpty, RecyclerView rv) {
        boolean loading = Boolean.TRUE.equals(isLoading);
        if (loading) {
            if (shimmer != null) {
                shimmer.setVisibility(View.VISIBLE);
                shimmer.startShimmer();
            }
            if (progress != null) progress.setVisibility(View.GONE); // Dùng Shimmer thay ProgressBar
            if (rv != null) rv.setVisibility(View.GONE);
            if (txtEmpty != null) txtEmpty.setVisibility(View.GONE);
        } else {
            if (shimmer != null) {
                shimmer.stopShimmer();
                shimmer.setVisibility(View.GONE);
            }
        }
    }

    private void updateEmptyState(Boolean isLoading, List<Place> places, View layoutEmpty, RecyclerView rv) {
        boolean loading = Boolean.TRUE.equals(isLoading);
        boolean empty = (places == null || places.isEmpty());
        
        // Fix: Add RecyclerView visibility management
        if (!loading) {
            if (rv != null) {
                rv.setVisibility(empty ? View.GONE : View.VISIBLE);
            }
            if (layoutEmpty != null) {
                layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            }
        } else {
            if (rv != null) {
                rv.setVisibility(View.GONE);
            }
            if (layoutEmpty != null) {
                layoutEmpty.setVisibility(View.GONE);
            }
        }
    }

    /**
     * Map tab type với loading type cho LoadingStateManager
     */
    private String getLoadingTypeForTab(int tabType) {
        switch (tabType) {
            case TYPE_VENDING: return LoadingStateManager.LOADING_VENDING;
            case TYPE_CAFE: return LoadingStateManager.LOADING_CAFE;
            case TYPE_FASTFOOD: return LoadingStateManager.LOADING_FASTFOOD;
            case TYPE_RESTAURANT: return LoadingStateManager.LOADING_RESTAURANTS;
            default: return LoadingStateManager.LOADING_MARKET;
        }
    }
}
