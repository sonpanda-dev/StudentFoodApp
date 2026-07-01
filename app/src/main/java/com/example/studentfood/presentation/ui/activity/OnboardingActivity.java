package com.example.studentfood.presentation.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.studentfood.R;
import com.example.studentfood.databinding.ActivityOnboardingBinding;
import com.example.studentfood.utils.SharedPrefsHelper;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ActivityOnboardingBinding binding;
    private OnboardingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        List<OnboardingItem> items = new ArrayList<>();
        items.add(new OnboardingItem(getString(R.string.onboarding_title_1), getString(R.string.onboarding_desc_1), R.drawable.img_banner1));
        items.add(new OnboardingItem(getString(R.string.onboarding_title_2), getString(R.string.onboarding_desc_2), R.drawable.img_banner2));
        items.add(new OnboardingItem(getString(R.string.onboarding_title_3), getString(R.string.onboarding_desc_3), R.drawable.img_banner3));

        adapter = new OnboardingAdapter(items);
        binding.viewPagerOnboarding.setAdapter(adapter);

        new TabLayoutMediator(binding.tabIndicator, binding.viewPagerOnboarding, (tab, position) -> {}).attach();

        binding.viewPagerOnboarding.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (position == items.size() - 1) {
                    binding.btnNext.setText(getString(R.string.onboarding_start));
                } else {
                    binding.btnNext.setText(getString(R.string.onboarding_next));
                }
            }
        });

        binding.btnNext.setOnClickListener(v -> {
            if (binding.viewPagerOnboarding.getCurrentItem() < items.size() - 1) {
                binding.viewPagerOnboarding.setCurrentItem(binding.viewPagerOnboarding.getCurrentItem() + 1);
            } else {
                finishOnboarding();
            }
        });

        binding.btnSkip.setOnClickListener(v -> finishOnboarding());
    }

    private void finishOnboarding() {
        SharedPrefsHelper.setFirstTimeLaunch(this, false);
        startActivity(new Intent(OnboardingActivity.this, LoginActivity.class));
        finish();
    }

    static class OnboardingItem {
        String title, description;
        int imageRes;

        OnboardingItem(String title, String description, int imageRes) {
            this.title = title;
            this.description = description;
            this.imageRes = imageRes;
        }
    }

    static class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.ViewHolder> {
        private List<OnboardingItem> items;

        OnboardingAdapter(List<OnboardingItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_onboarding, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            OnboardingItem item = items.get(position);
            holder.tvTitle.setText(item.title);
            holder.tvDescription.setText(item.description);
            holder.imgOnboarding.setImageResource(item.imageRes);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvDescription;
            ImageView imgOnboarding;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvTitle);
                tvDescription = itemView.findViewById(R.id.tvDescription);
                imgOnboarding = itemView.findViewById(R.id.imgOnboarding);
            }
        }
    }
}