package com.example.studentfood.presentation.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.facebook.shimmer.ShimmerFrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentfood.R;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.presentation.ui.activity.PlaceDetailActivity;
import com.example.studentfood.presentation.ui.adapter.FavoritePlaceAdapter;
import com.example.studentfood.presentation.viewmodel.FavoritePlaceViewModel;

import java.util.List;

public class FavoriteFragment extends Fragment {

    private static final String ARG_FAVORITE_TYPE = "favorite_type";
    private static final String ARG_TAB_TITLE = "tab_title";

    private RecyclerView recyclerView;
    private TextView txtEmpty;
    private ProgressBar progressBar;
    private ShimmerFrameLayout shimmerLayout;
    private FavoritePlaceAdapter adapter;
    private FavoritePlaceViewModel viewModel;
    private String favoriteType;

    public static FavoriteFragment newInstance(String type, String title) {
        FavoriteFragment fragment = new FavoriteFragment();
        Bundle args = new Bundle();
        args.putString(ARG_FAVORITE_TYPE, type);
        args.putString(ARG_TAB_TITLE, title);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) favoriteType = getArguments().getString(ARG_FAVORITE_TYPE);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorite_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recyclerView = view.findViewById(R.id.recyclerFavorites);
        txtEmpty = view.findViewById(R.id.txtEmpty);
        progressBar = view.findViewById(R.id.progressBar);
        shimmerLayout = view.findViewById(R.id.shimmerLayout);

        viewModel = new ViewModelProvider(this).get(FavoritePlaceViewModel.class);
        setupRecyclerView();
        setupObservers();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null && favoriteType != null) {
            viewModel.loadFavoritesByType(favoriteType);
        }
    }

    private void setupRecyclerView() {
        adapter = new FavoritePlaceAdapter(null);
        adapter.setOnFavoriteClickListener(new FavoritePlaceAdapter.OnFavoriteClickListener() {
            @Override
            public void onFavoriteClick(Place favorite) {
                openPlaceDetail(favorite);
            }

            @Override
            public void onFavoriteRemove(Place favorite) {
                viewModel.removeFavorite(favorite.getPlaceId());
            }

            @Override
            public void onFavoriteShare(Place favorite) {
                sharePlace(favorite);
            }
        });

        recyclerView.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(getContext(), 2));
        recyclerView.setAdapter(adapter);
    }

    private void setupObservers() {
        viewModel.getFavoritesLiveData().observe(getViewLifecycleOwner(), this::updateUI);
        viewModel.getIsLoadingLiveData().observe(getViewLifecycleOwner(), this::showLoading);
    }

    private void updateUI(List<Place> favorites) {
        if (favorites == null || favorites.isEmpty()) showEmptyState();
        else showFavoritesList(favorites);
    }

    private void showEmptyState() {
        if (recyclerView != null) recyclerView.setVisibility(View.GONE);
        if (txtEmpty != null) {
            txtEmpty.setVisibility(View.VISIBLE);
            txtEmpty.setText("Chưa có địa điểm yêu thích nào trong mục này");
        }
    }

    private void showFavoritesList(List<Place> favorites) {
        if (recyclerView != null) recyclerView.setVisibility(View.VISIBLE);
        if (txtEmpty != null) txtEmpty.setVisibility(View.GONE);
        if (adapter != null) adapter.setFavorites(favorites);
    }

    private void showLoading(boolean isLoading) {
        if (progressBar != null) progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        
        if (shimmerLayout != null) {
            if (isLoading) {
                shimmerLayout.setVisibility(View.VISIBLE);
                shimmerLayout.startShimmer();
            } else {
                shimmerLayout.stopShimmer();
                shimmerLayout.setVisibility(View.GONE);
            }
        }

        if (isLoading) {
            if (recyclerView != null) recyclerView.setVisibility(View.GONE);
            if (txtEmpty != null) txtEmpty.setVisibility(View.GONE);
        }
    }

    private void openPlaceDetail(Place favorite) {
        Intent intent = new Intent(requireContext(), PlaceDetailActivity.class);
        intent.putExtra(PlaceDetailActivity.DATA_TYPE, PlaceDetailActivity.TYPE_OSM_PLACE);
        intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, favorite.getPlaceId());
        intent.putExtra(PlaceDetailActivity.EXTRA_RESTAURANT_ID, favorite.getPlaceId());
        intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_NAME, favorite.getName());
        intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_LAT, favorite.getLatitude());
        intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_LNG, favorite.getLongitude());
        startActivity(intent);
    }

    private void sharePlace(Place favorite) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Gợi ý địa điểm");
        shareIntent.putExtra(Intent.EXTRA_TEXT,
                favorite.getName() + "\n"
                        + favorite.getAddress() + "\n"
                        + "Đánh giá: " + favorite.getRating() + "/5.0");
        startActivity(Intent.createChooser(shareIntent, "Chia sẻ địa điểm"));
    }
}
