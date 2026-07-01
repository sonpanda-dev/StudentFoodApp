package com.example.studentfood.presentation.ui.activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.studentfood.R;
import com.example.studentfood.domain.model.CategoryGroup;
import com.example.studentfood.presentation.state.UIState;
import com.example.studentfood.presentation.ui.adapter.AllCategoriesPagerAdapter;
import com.example.studentfood.presentation.viewmodel.AllCategoriesViewModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class AllCategoriesActivity extends AppCompatActivity {

    public static final String EXTRA_TAB = "extra_tab";

    private static final String[] TAB_LABELS = {
            "Nha hang",
            "Cho & Sieu thi",
            "May ban hang",
            "Quan nuoc",
            "Do an nhanh"
    };

    private AllCategoriesViewModel viewModel;
    private AllCategoriesPagerAdapter pagerAdapter;
    private TabLayoutMediator tabLayoutMediator;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_categories);

        tabLayout = findViewById(R.id.tabLayoutAllCategories);
        viewPager = findViewById(R.id.viewPagerAllCategories);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(AllCategoriesViewModel.class);

        setupPager(createEmptyGroups());
        observeViewModel();
        selectInitialTab();
        viewModel.loadCategoryGroups();
    }

    private void observeViewModel() {
        viewModel.getCategoryGroupsState().observe(this, state -> {
            if (state == null) return;

            if (state.status == UIState.Status.SUCCESS && state.data != null) {
                setupPager(state.data);
                selectInitialTab();
                return;
            }

            if (state.status == UIState.Status.EMPTY || state.status == UIState.Status.ERROR) {
                setupPager(createEmptyGroups());
                selectInitialTab();
            }
        });
    }

    private void setupPager(List<CategoryGroup> groups) {
        if (tabLayoutMediator != null) {
            tabLayoutMediator.detach();
        }

        pagerAdapter = new AllCategoriesPagerAdapter(this, groups);
        viewPager.setAdapter(pagerAdapter);
        viewPager.setOffscreenPageLimit(2);

        tabLayoutMediator = new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(getTabLabel(groups, position)));
        tabLayoutMediator.attach();
    }

    private String getTabLabel(List<CategoryGroup> groups, int position) {
        if (groups != null && position >= 0 && position < groups.size()) {
            String title = groups.get(position).getTitle();
            if (title != null && !title.trim().isEmpty()) return title;
        }
        return position >= 0 && position < TAB_LABELS.length ? TAB_LABELS[position] : "";
    }

    private void selectInitialTab() {
        String extraTab = getIntent().getStringExtra(EXTRA_TAB);
        if (extraTab == null) return;

        viewPager.setCurrentItem(mapGroupKeyToTabIndex(extraTab), false);
    }

    private int mapGroupKeyToTabIndex(String groupKey) {
        if (groupKey == null) return 0;
        switch (groupKey) {
            case "restaurant":
                return 0;
            case "market":
                return 1;
            case "vending":
                return 2;
            case "drink":
                return 3;
            case "fastfood":
            case "fast_food":
                return 4;
            default:
                return 0;
        }
    }

    private List<CategoryGroup> createEmptyGroups() {
        List<CategoryGroup> groups = new ArrayList<>();
        groups.add(new CategoryGroup(CategoryGroup.GroupType.RESTAURANT, TAB_LABELS[0], new ArrayList<>()));
        groups.add(new CategoryGroup(CategoryGroup.GroupType.MARKET, TAB_LABELS[1], new ArrayList<>()));
        groups.add(new CategoryGroup(CategoryGroup.GroupType.VENDING, TAB_LABELS[2], new ArrayList<>()));
        groups.add(new CategoryGroup(CategoryGroup.GroupType.CAFE, TAB_LABELS[3], new ArrayList<>()));
        groups.add(new CategoryGroup(CategoryGroup.GroupType.FAST_FOOD, TAB_LABELS[4], new ArrayList<>()));
        return groups;
    }

    @Override
    protected void onDestroy() {
        if (tabLayoutMediator != null) {
            tabLayoutMediator.detach();
        }
        super.onDestroy();
    }
}
