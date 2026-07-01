package com.example.studentfood.presentation.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.studentfood.R;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.presentation.ui.adapter.FavoritePagerAdapter;
import com.example.studentfood.presentation.viewmodel.FavoritePlaceViewModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class FavoriteActivity extends AppCompatActivity {

    private ViewPager2 viewPagerFavorites;
    private TabLayout tabLayoutFavorites;
    private ImageView btnBack;
    private ProgressBar progressBar;

    private FavoritePlaceViewModel viewModel;
    private FavoritePagerAdapter pagerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_favorite);

        initViews();
        setupViewModel();
        setupViewPager();
        setupObservers();
        setupClickListeners();
        viewModel.loadUserFavorites();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);
        viewPagerFavorites = findViewById(R.id.viewPagerFavorites);
        tabLayoutFavorites = findViewById(R.id.tabLayoutFavorites);

        TextView txtTitle = findViewById(R.id.txtTitle);
        if (txtTitle != null) txtTitle.setText("Địa điểm yêu thích");

        TextView txtEmpty = findViewById(R.id.txtEmpty);
        if (txtEmpty != null) txtEmpty.setVisibility(View.GONE);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(FavoritePlaceViewModel.class);
    }

    private void setupViewPager() {
        pagerAdapter = new FavoritePagerAdapter(this);
        viewPagerFavorites.setAdapter(pagerAdapter);
        new TabLayoutMediator(tabLayoutFavorites, viewPagerFavorites,
                (tab, position) -> tab.setText(FavoritePagerAdapter.TAB_TITLES[position])).attach();
        viewPagerFavorites.setOffscreenPageLimit(3);
    }

    private void setupObservers() {
        viewModel.getIsLoadingLiveData().observe(this, this::showLoading);
        viewModel.getErrorMessageLiveData().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                viewModel.clearErrorMessage();
            }
        });
    }

    private void setupClickListeners() {
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
    }

    private void showLoading(boolean isLoading) {
        if (progressBar != null) progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }


    private void removeFavorite(Place favorite) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Xóa địa điểm yêu thích")
                .setMessage("Bạn có chắc muốn xóa \"" + favorite.getName() + "\" khỏi danh sách yêu thích?")
                .setPositiveButton("Xóa", (dialog, which) -> viewModel.removeFavorite(favorite.getId()))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void sharePlace(Place favorite) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Gợi ý địa điểm");
        shareIntent.putExtra(Intent.EXTRA_TEXT,
                "Mình thấy địa điểm \"" + favorite.getName() + "\" khá ổn.\n"
                        + "Địa chỉ: " + favorite.getAddress() + "\n"
                        + "Đánh giá: " + favorite.getRating() + "/5.0");
        startActivity(Intent.createChooser(shareIntent, "Chia sẻ địa điểm"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.refreshFavorites();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    public void refreshFavorites() { viewModel.refreshFavorites(); }
    public void searchFavorites(String query) { viewModel.searchFavorites(query); }
    public void sortFavorites(String sortBy) { viewModel.sortFavorites(sortBy); }
}
