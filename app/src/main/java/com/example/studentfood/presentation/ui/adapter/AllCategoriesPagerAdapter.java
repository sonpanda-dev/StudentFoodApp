package com.example.studentfood.presentation.ui.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.studentfood.presentation.ui.fragment.CategoryTabFragment;
import com.example.studentfood.domain.model.CategoryGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewPager2 Adapter cho AllCategoriesActivity.
 * Quản lý 5 tab ứng với 5 nhóm danh mục.
 */
public class AllCategoriesPagerAdapter extends FragmentStateAdapter {

    private final List<CategoryGroup> groups;

    public AllCategoriesPagerAdapter(@NonNull FragmentActivity activity, List<CategoryGroup> groups) {
        super(activity);
        this.groups = groups != null ? groups : new ArrayList<>();
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        CategoryGroup group = groups.get(position);
        return CategoryTabFragment.newInstance(group.getGroupType(), group.getCategories());
    }

    @Override
    public int getItemCount() {
        return groups.size();
    }

    public String getTabTitle(int position) {
        if (position < 0 || position >= groups.size()) return "";
        return groups.get(position).getGroupLabel();
    }
}
