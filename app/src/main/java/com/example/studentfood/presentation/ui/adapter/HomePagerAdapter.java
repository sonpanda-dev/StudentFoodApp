package com.example.studentfood.presentation.ui.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.studentfood.presentation.ui.fragment.MarketFragment;
import com.example.studentfood.presentation.ui.fragment.RestaurantFragment;
import com.example.studentfood.presentation.ui.fragment.VendingFragment;
import com.example.studentfood.presentation.ui.fragment.CafeFragment;
import com.example.studentfood.presentation.ui.fragment.FastFoodFragment;

/**
 * ViewPager2 Adapter cho HomeFragment
 * Quan lý 5 fragment: Nhà hàng, Chô & Siêu thi, Máy bán nuoc, Quán nuoc, Do an nhanh
 * Fix fragment reuse để tránh recreate khi chuyển tab
 */
public class HomePagerAdapter extends FragmentStateAdapter {

    private static final int FRAGMENT_COUNT = 5;

  /** Phải dùng parent Fragment (HomeFragment), không dùng Activity — tránh lỗi restore state. */
    public HomePagerAdapter(@NonNull Fragment parentFragment) {
        super(parentFragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: return new RestaurantFragment();
            case 1: return new MarketFragment();
            case 2: return new VendingFragment();
            case 3: return new CafeFragment();
            case 4: return new FastFoodFragment();
            default: return new RestaurantFragment();
        }
    }

    @Override
    public int getItemCount() {
        return FRAGMENT_COUNT;
    }
    
    // Thêm getItemId để ViewPager2 có thể cache fragment đúng cách
    @Override
    public long getItemId(int position) {
        return position;
    }
    
    // Thêm containsItem để ViewPager2 biết fragment nào đã tồn tại
    @Override
    public boolean containsItem(long itemId) {
        return itemId >= 0 && itemId < FRAGMENT_COUNT;
    }
}
