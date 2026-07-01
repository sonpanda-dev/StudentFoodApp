package com.example.studentfood.presentation.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.transition.TransitionManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.studentfood.R;
import com.example.studentfood.presentation.ui.activity.LoginActivity;
import com.example.studentfood.presentation.ui.delegate.CommunityDrawerDelegate;
import com.example.studentfood.presentation.ui.delegate.CommunitySearchDelegate;
import com.example.studentfood.presentation.viewmodel.CommunityViewModel;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * CommunityFragment - Refactored to Modern Android Architecture (2025 Production Standard)
 * - Uses CoordinatorLayout Behavior for scroll interactions.
 * - State-driven UI toggles.
 * - Clean Fragment-based ViewPager management.
 */
public class CommunityFragment extends Fragment {

    private CommunityViewModel viewModel;
    
    // UI Components
    private DrawerLayout drawerLayout;
    private AppBarLayout appBarLayout;
    private Toolbar toolbar;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private FloatingActionButton fabScrollTop;
    private View layoutGuest;
    private View layoutSearchBar;
    private View btnGoToLogin;

    // Delegates
    private CommunitySearchDelegate searchDelegate;
    private CommunityDrawerDelegate drawerDelegate;
    
    private PostFeedFragment postFeedFragment;

    public CommunityFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_community, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(CommunityViewModel.class);
        
        bindViews(view);
        setupObservers();
        
        viewModel.checkLoginStatus();

        ViewCompat.setOnApplyWindowInsetsListener(
                view.findViewById(R.id.fragmentCommunity),
                (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return insets;
                });
    }

    private void bindViews(View view) {
        drawerLayout    = view.findViewById(R.id.drawerLayout);
        appBarLayout    = view.findViewById(R.id.appBarLayout);
        toolbar         = view.findViewById(R.id.toolbar);
        tabLayout       = view.findViewById(R.id.tabLayout);
        viewPager       = view.findViewById(R.id.viewPager);
        fabScrollTop    = view.findViewById(R.id.fabScrollTop);
        layoutGuest     = view.findViewById(R.id.layoutGuest);
        layoutSearchBar = view.findViewById(R.id.layoutSearchBar);
        btnGoToLogin    = view.findViewById(R.id.btnGoToLogin);

        // Init delegates with new structure
        searchDelegate = new CommunitySearchDelegate(
            this, 
            viewModel, 
            layoutSearchBar,
            view.findViewById(R.id.edtSearch)
        );
        
        drawerDelegate = new CommunityDrawerDelegate(
            this,
            viewModel,
            drawerLayout,
            view.findViewById(R.id.navigationView)
        );
    }

    private void setupObservers() {
        // Observe login status to switch UI states
        viewModel.getIsLoggedIn().observe(getViewLifecycleOwner(), isLoggedIn -> {
            if (isLoggedIn) {
                layoutGuest.setVisibility(View.GONE);
                setupLoggedInContent();
            } else {
                layoutGuest.setVisibility(View.VISIBLE);
                setupGuestContent();
            }
        });

        // Observe search state for animated transition
        viewModel.getIsSearchVisible().observe(getViewLifecycleOwner(), isVisible -> {
            TransitionManager.beginDelayedTransition(appBarLayout);
            layoutSearchBar.setVisibility(isVisible ? View.VISIBLE : View.GONE);
        });
    }

    private void setupLoggedInContent() {
        setupViewPager();
        searchDelegate.setupSearch(requireView());
        drawerDelegate.setupDrawer(requireView());

        View btnChat = requireView().findViewById(R.id.btnChat);
        if (btnChat != null) {
            btnChat.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), com.example.studentfood.presentation.ui.activity.ChatListActivity.class);
                startActivity(intent);
            });
        }
        
        fabScrollTop.setOnClickListener(v -> {
            if (postFeedFragment != null) {
                postFeedFragment.scrollToTopAndRefresh();
                appBarLayout.setExpanded(true, true);
            }
        });
    }

    private void setupGuestContent() {
        btnGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            startActivity(intent);
            requireActivity().finish();
        });
    }

    private void setupViewPager() {
        // Disable swipe to avoid conflict with nested scrolls if needed, 
        // but enabled is usually better for UX.
        viewPager.setUserInputEnabled(true);
        viewPager.setAdapter(new CommunityPagerAdapter(this));

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0: tab.setText("Bài viết"); break;
                case 1: tab.setText("Video"); break;
                case 2: tab.setText("Hội nhóm"); break;
            }
        }).attach();

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                handleTabStyleChange(position);
            }
        });
    }

    private void handleTabStyleChange(int position) {
        View bottomNav = requireActivity().findViewById(R.id.bottomNavigation);
        
        if (position == 1) { // Video Tab (TikTok Style)
            tabLayout.setBackgroundColor(0xCC000000);
            tabLayout.setTabTextColors(0xAAFFFFFF, 0xFFFFFFFF);
            tabLayout.setSelectedTabIndicatorColor(0xFFFFFFFF);
            if (bottomNav != null) bottomNav.setVisibility(View.GONE);
        } else { // Normal Tabs
            tabLayout.setBackgroundColor(0xFFFFFFFF);
            tabLayout.setTabTextColors(0xFF888888, getResources().getColor(R.color.light_blue_600));
            tabLayout.setSelectedTabIndicatorColor(getResources().getColor(R.color.light_blue_600));
            if (bottomNav != null) bottomNav.setVisibility(View.VISIBLE);
        }
    }

    public void hideHeaderAndNav() {
        // Gọi lên MainActivity để ẩn BottomNav
        if (requireActivity() instanceof com.example.studentfood.presentation.ui.activity.MainActivity) {
            ((com.example.studentfood.presentation.ui.activity.MainActivity) requireActivity())
                    .slideBottomNav(true);
        }
    }

    public void showHeaderAndNav() {
        // Gọi lên MainActivity để hiện BottomNav
        if (requireActivity() instanceof com.example.studentfood.presentation.ui.activity.MainActivity) {
            ((com.example.studentfood.presentation.ui.activity.MainActivity) requireActivity())
                    .slideBottomNav(false);
        }
    }

    /**
     * Inner Adapter for ViewPager2
     */
    private class CommunityPagerAdapter extends FragmentStateAdapter {
        CommunityPagerAdapter(Fragment f) { super(f); }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    postFeedFragment = new PostFeedFragment();
                    return postFeedFragment;
                case 1: return new VideoFeedFragment();
                case 2: return new GroupFeedFragment();
                default: return new PostFeedFragment();
            }
        }

        @Override
        public int getItemCount() { return 3; }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (searchDelegate != null) searchDelegate.cleanup();
        if (drawerDelegate != null) drawerDelegate.cleanup();
        postFeedFragment = null;
    }
}