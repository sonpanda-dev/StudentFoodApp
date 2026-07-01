package com.example.studentfood.presentation.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.studentfood.R;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.databinding.FragmentHomeBinding;
import com.example.studentfood.domain.model.Budget;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.ui.activity.CategoryActivity;
import com.example.studentfood.presentation.ui.activity.SpendingDetailActivity;
import com.example.studentfood.presentation.ui.adapter.HomePagerAdapter;
import com.example.studentfood.presentation.ui.component.CategoryComponent;
import com.example.studentfood.presentation.ui.component.HomeBannerComponent;
import com.example.studentfood.presentation.ui.component.HomeHeaderComponent;
import com.example.studentfood.presentation.ui.component.WeatherComponent;
import com.example.studentfood.presentation.viewmodel.HomeViewModel;
import com.example.studentfood.presentation.viewmodel.LocationViewModel;
import com.example.studentfood.presentation.viewmodel.PlaceViewModel;
import com.example.studentfood.presentation.viewmodel.SpendingViewModel;
import com.google.android.material.tabs.TabLayoutMediator;
import com.example.studentfood.utils.ViewStateUtils;

import java.util.Locale;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomePagerAdapter pagerAdapter;

    private LocationViewModel locationViewModel;
    private PlaceViewModel placeViewModel;
    private HomeViewModel homeViewModel;
    private SpendingViewModel spendingViewModel;

    private HomeHeaderComponent headerComponent;
    private HomeBannerComponent bannerComponent;
    private CategoryComponent categoryComponent;
    private WeatherComponent weatherComponent;

    private final String[] TAB_TITLES = {"Nhà hàng", "Chợ & Siêu thị", "Máy bán hàng", "Quán nước", "Đồ ăn nhanh"};
    private boolean hasFirstLoad = true;
    private ViewPager2.OnPageChangeCallback mainPageChangeCallback;
    private TabLayoutMediator homeTabLayoutMediator;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        headerComponent = new HomeHeaderComponent(this);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentHomeBinding.bind(view);
        ViewStateUtils.disableViewStateSaving(binding.getRoot());

        initViewModels();
        setupComponents(view);
        setupSpendingView(view);
        setupViewPager();
        observeLocation();

        new Handler().postDelayed(() -> {
            if (hasFirstLoad) loadFallbackData();
        }, 15000);
    }

    private void initViewModels() {
        locationViewModel = new ViewModelProvider(requireActivity()).get(LocationViewModel.class);
        placeViewModel = new ViewModelProvider(requireActivity()).get(PlaceViewModel.class);
        homeViewModel = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);
        spendingViewModel = new ViewModelProvider(requireActivity()).get(SpendingViewModel.class);
    }

    private void setupComponents(View view) {
        headerComponent.bindView(view);

        bannerComponent = new HomeBannerComponent(view);
        bannerComponent.init();

        categoryComponent = new CategoryComponent(view, getViewLifecycleOwner(), homeViewModel);
        categoryComponent.init();
        categoryComponent.setOnCategoryClickListener(category -> {
            Intent intent = new Intent(requireContext(), CategoryActivity.class);
            intent.putExtra("category_id", category.getCategoryId());
            intent.putExtra("category_name", category.getCategoryName());
            startActivity(intent);
        });

        weatherComponent = new WeatherComponent(requireContext(), view, getViewLifecycleOwner(), homeViewModel, this);
    }

    private void setupSpendingView(View view) {
        User user = UserManager.getUser(requireContext());
        if (user != null) {
            spendingViewModel.loadSpendingData(user.getUserId());
        }

        View.OnClickListener openSpendingDetail =
                v -> startActivity(new Intent(requireContext(), SpendingDetailActivity.class));

        binding.includeSpending.btnViewSpendingDetail.setOnClickListener(openSpendingDetail);
        binding.includeSpending.getRoot().setOnClickListener(openSpendingDetail);

        spendingViewModel.getCurrentSpending().observe(getViewLifecycleOwner(), spending -> {
            binding.includeSpending.tvSpentAmount.setText(formatMoney(spending != null ? spending : 0));
            updateHomeSpendingSummary();
        });
        spendingViewModel.getCurrentBudget().observe(getViewLifecycleOwner(),
                budget -> updateHomeSpendingSummary());
        spendingViewModel.getBudgetProgress().observe(getViewLifecycleOwner(), progress -> {
            binding.includeSpending.pbSpending.setProgress(progress != null ? progress : 0);
            updateHomeSpendingSummary();
        });
    }

    private void updateHomeSpendingSummary() {
        if (binding == null) return;
        Double spendingValue = spendingViewModel.getCurrentSpending().getValue();
        Budget budget = spendingViewModel.getCurrentBudget().getValue();
        double spending = spendingValue != null ? spendingValue : 0;

        if (budget != null && budget.getLimitAmount() > 0) {
            double remaining = budget.getLimitAmount() - spending;
            binding.includeSpending.tvRemainingAmount.setText(formatMoney(Math.max(0, remaining)));
            if (remaining < 0) {
                binding.includeSpending.tvSpendingStatus.setText("Bạn đã vượt ngân sách " + formatMoney(Math.abs(remaining)));
            } else {
                Integer progress = spendingViewModel.getBudgetProgress().getValue();
                binding.includeSpending.tvSpendingStatus.setText("Đã dùng " + (progress != null ? progress : 0) + "% ngân sách tháng này.");
            }
        } else {
            binding.includeSpending.tvRemainingAmount.setText("0đ");
            binding.includeSpending.tvSpendingStatus.setText("Hãy thiết lập ngân sách tháng này.");
        }
    }

    private void setupViewPager() {
        binding.mainViewPager.setSaveEnabled(false);
        binding.mainViewPager.setOffscreenPageLimit(1);
        binding.mainViewPager.setUserInputEnabled(true);

        pagerAdapter = new HomePagerAdapter(this);
        binding.mainViewPager.setAdapter(pagerAdapter);

        View child = binding.mainViewPager.getChildAt(0);
        if (child instanceof androidx.recyclerview.widget.RecyclerView) {
            child.setNestedScrollingEnabled(true);
        }

        if (mainPageChangeCallback == null) {
            mainPageChangeCallback = new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int position) {
                    if (requireActivity() instanceof com.example.studentfood.presentation.ui.activity.MainActivity) {
                        ((com.example.studentfood.presentation.ui.activity.MainActivity) requireActivity())
                                .slideBottomNav(false);
                    }
                }
            };
        }
        binding.mainViewPager.unregisterOnPageChangeCallback(mainPageChangeCallback);
        binding.mainViewPager.registerOnPageChangeCallback(mainPageChangeCallback);

        if (homeTabLayoutMediator != null) {
            homeTabLayoutMediator.detach();
        }
        homeTabLayoutMediator = new TabLayoutMediator(
                binding.mainTabLayout, binding.mainViewPager,
                (tab, position) -> tab.setText(TAB_TITLES[position]));
        homeTabLayoutMediator.attach();
    }

    private void observeLocation() {
        locationViewModel.getSelectedLatLng().observe(getViewLifecycleOwner(), latLng -> {
            if (latLng != null) {
                hasFirstLoad = false;
                homeViewModel.loadHomeDataWithLocation(latLng.latitude, latLng.longitude);
                placeViewModel.loadPlaces(latLng.latitude, latLng.longitude);
            }
        });
    }

    private void loadFallbackData() {
        if (!hasFirstLoad) return;
        double lat = 21.0285;
        double lng = 105.8542;
        homeViewModel.loadHomeDataWithLocation(lat, lng);
        placeViewModel.loadPlaces(lat, lng);
        hasFirstLoad = false;
    }

    private String formatMoney(double amount) {
        return String.format(Locale.getDefault(), "%,.0fđ", amount);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (bannerComponent != null) {
            bannerComponent.resumeAutoSlide();
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (bannerComponent != null) {
            bannerComponent.stop();
        }
    }

    @Override
    public void onDestroyView() {
        if (homeTabLayoutMediator != null) {
            homeTabLayoutMediator.detach();
            homeTabLayoutMediator = null;
        }
        if (binding != null) {
            if (mainPageChangeCallback != null) {
                binding.mainViewPager.unregisterOnPageChangeCallback(mainPageChangeCallback);
            }
            binding.mainViewPager.setAdapter(null);
        }
        pagerAdapter = null;
        if (headerComponent != null) {
            headerComponent.release();
        }
        super.onDestroyView();
        binding = null;
    }
}
