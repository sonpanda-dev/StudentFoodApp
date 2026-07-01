package com.example.studentfood.presentation.ui.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.studentfood.R;
import com.example.studentfood.presentation.ui.activity.CategoryActivity;
import com.example.studentfood.presentation.ui.activity.SpendingDetailActivity;
import com.example.studentfood.presentation.ui.component.CategoryComponent;
import com.example.studentfood.presentation.ui.component.HomeBannerComponent;
import com.example.studentfood.presentation.ui.component.HomeHeaderComponent;
import com.example.studentfood.presentation.ui.component.WeatherComponent;
import com.example.studentfood.presentation.viewmodel.HomeViewModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.List;

public class HomeMainAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final Fragment fragment;
    private final List<HomeSection> sections;
    private final ViewPager2.OnPageChangeCallback pageChangeCallback;
    private final HomePagerAdapter homePagerAdapter;
    private final HomeViewModel homeViewModel;
    private final HomeHeaderComponent headerComponent;

    private final String[] tabTitles;
    private ViewPager2 sharedViewPager;

    public interface OnViewPagerReadyListener {
        void onViewPagerReady(ViewPager2 viewPager);
    }

    private OnViewPagerReadyListener viewPagerReadyListener;

    public void setOnViewPagerReadyListener(OnViewPagerReadyListener listener) {
        this.viewPagerReadyListener = listener;
    }

    public ViewPager2 getSharedViewPager() {
        return sharedViewPager;
    }

    public HomeMainAdapter(Fragment fragment, List<HomeSection> sections, HomePagerAdapter homePagerAdapter, HomeViewModel homeViewModel, HomeHeaderComponent headerComponent, ViewPager2.OnPageChangeCallback pageChangeCallback, String[] tabTitles) {
        this.fragment = fragment;
        this.sections = sections;
        this.homePagerAdapter = homePagerAdapter;
        this.homeViewModel = homeViewModel;
        this.headerComponent = headerComponent;
        this.pageChangeCallback = pageChangeCallback;
        this.tabTitles = tabTitles;
    }

    @Override
    public int getItemViewType(int position) {
        return sections.get(position).getType().ordinal();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view;
        HomeSection.Type type = HomeSection.Type.values()[viewType];

        switch (type) {
            case HEADER:
                view = inflater.inflate(R.layout.layout_home_header, parent, false);
                return new HeaderViewHolder(view, headerComponent);
            case BANNER:
                view = inflater.inflate(R.layout.layout_home_banner, parent, false);
                return new BannerViewHolder(view, fragment);
            case CATEGORY:
                view = inflater.inflate(R.layout.layout_home_category, parent, false);
                return new CategoryViewHolder(view, fragment, homeViewModel);
            case WEATHER:
                view = inflater.inflate(R.layout.layout_home_weather, parent, false);
                return new WeatherViewHolder(view, fragment, homeViewModel);
            case SPENDING:
                view = inflater.inflate(R.layout.layout_home_spending, parent, false);
                return new SpendingViewHolder(view, fragment);
            case TABS:
                view = inflater.inflate(R.layout.layout_tabs, parent, false);
                return new TabsViewHolder(view);
            case CONTENT:
                view = inflater.inflate(R.layout.layout_viewpager_content, parent, false);
                return new ContentViewHolder(view, homePagerAdapter, pageChangeCallback);
            default:
                throw new IllegalArgumentException("Invalid view type");
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof TabsViewHolder) {
            ((TabsViewHolder) holder).bind(tabTitles, sharedViewPager);
        } else if (holder instanceof ContentViewHolder) {
            if (this.sharedViewPager == null) {
                this.sharedViewPager = ((ContentViewHolder) holder).viewPager;
                if (viewPagerReadyListener != null) {
                    viewPagerReadyListener.onViewPagerReady(sharedViewPager);
                }
                // Update tabs if they were bound before ViewPager was ready
                holder.itemView.post(() -> updateTabsViewHolder(holder.itemView));
            }
        }
    }

    private void updateTabsViewHolder(View itemView) {
        if (itemView.getParent() instanceof RecyclerView) {
            RecyclerView rv = (RecyclerView) itemView.getParent();
            int tabsPos = findTabsPosition();
            if (tabsPos != -1) {
                RecyclerView.ViewHolder vh = rv.findViewHolderForAdapterPosition(tabsPos);
                if (vh instanceof TabsViewHolder) {
                    ((TabsViewHolder) vh).bind(tabTitles, sharedViewPager);
                }
            }
        }
    }

    private int findTabsPosition() {
        for (int i = 0; i < sections.size(); i++) {
            if (sections.get(i).getType() == HomeSection.Type.TABS) return i;
        }
        return -1;
    }

    @Override
    public int getItemCount() {
        return sections.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        public HeaderViewHolder(@NonNull View itemView, HomeHeaderComponent headerComponent) {
            super(itemView);
            headerComponent.bindView(itemView);
        }
    }

    static class BannerViewHolder extends RecyclerView.ViewHolder {
        public BannerViewHolder(@NonNull View itemView, Fragment fragment) {
            super(itemView);
            new HomeBannerComponent(itemView).init();
        }
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        public CategoryViewHolder(@NonNull View itemView, Fragment fragment, HomeViewModel viewModel) {
            super(itemView);
            CategoryComponent component = new CategoryComponent(itemView, fragment.getViewLifecycleOwner(), viewModel);
            component.init();
            // Đảm bảo listener được set sau khi init
            component.setOnCategoryClickListener(category -> {
                if (fragment.getContext() != null) {
                    Intent intent = new Intent(fragment.requireContext(), CategoryActivity.class);
                    intent.putExtra("category_id", category.getCategoryId());
                    intent.putExtra("category_name", category.getCategoryName());
                    fragment.startActivity(intent);
                }
            });
        }
    }

    static class WeatherViewHolder extends RecyclerView.ViewHolder {
        public WeatherViewHolder(@NonNull View itemView, Fragment fragment, HomeViewModel viewModel) {
            super(itemView);
            new WeatherComponent(itemView.getContext(), itemView, fragment.getViewLifecycleOwner(), viewModel, fragment);
        }
    }

    static class SpendingViewHolder extends RecyclerView.ViewHolder {
        public SpendingViewHolder(@NonNull View itemView, Fragment fragment) {
            super(itemView);
            View btnDetail = itemView.findViewById(R.id.btnViewSpendingDetail);

            View.OnClickListener openStatistic = v -> {
                if (fragment.getContext() != null) {
                    Intent intent = new Intent(fragment.requireContext(), SpendingDetailActivity.class);
                    fragment.startActivity(intent);
                }
            };

            if (btnDetail != null) {
                btnDetail.setOnClickListener(openStatistic);
            }

            // Click vào card cũng mở
            View card = itemView.findViewById(R.id.pbSpending); // Tìm một view bên trong card nếu cần
            if (card != null && card.getParent() instanceof View) {
                ((View) card.getParent()).setOnClickListener(openStatistic);
            }

            itemView.setOnClickListener(openStatistic);
        }
    }

    static class TabsViewHolder extends RecyclerView.ViewHolder {
        TabLayout tabLayout;
        private TabLayoutMediator mediator;

        public TabsViewHolder(@NonNull View itemView) {
            super(itemView);
            tabLayout = itemView.findViewById(R.id.tabLayout);
        }

        void bind(String[] titles, ViewPager2 viewPager) {
            if (titles == null || viewPager == null) return;

            if (mediator != null) {
                mediator.detach();
            }

            mediator = new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
                tab.setText(titles[position]);
            });
            mediator.attach();
        }
    }

    static class ContentViewHolder extends RecyclerView.ViewHolder {
        ViewPager2 viewPager;
        public ContentViewHolder(@NonNull View itemView, HomePagerAdapter adapter, ViewPager2.OnPageChangeCallback callback) {
            super(itemView);
            viewPager = itemView.findViewById(R.id.viewPager2);
            viewPager.setAdapter(adapter);
            if (callback != null) {
                viewPager.registerOnPageChangeCallback(callback);
            }
        }
    }
}
