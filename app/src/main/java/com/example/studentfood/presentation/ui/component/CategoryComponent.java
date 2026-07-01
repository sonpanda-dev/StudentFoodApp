package com.example.studentfood.presentation.ui.component;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.lifecycle.LifecycleOwner;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentfood.R;
import com.example.studentfood.domain.model.Category;
import com.example.studentfood.domain.model.Image;
import com.example.studentfood.presentation.ui.activity.AllCategoriesActivity;
import com.example.studentfood.presentation.ui.activity.CategoryActivity;
import com.example.studentfood.presentation.ui.adapter.home.CategoryRowAdapter;
import com.example.studentfood.presentation.viewmodel.HomeViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Component quản lý phần "Danh mục" trên Home.
 * Hiển thị 1 hàng RecyclerView cuộn ngang, cuối hàng có item "••• Khác".
 * Nút "Tất cả" ở tiêu đề mở AllCategoriesActivity.
 */
public class CategoryComponent {

    private final View view;
    private final LifecycleOwner lifecycleOwner;
    private final HomeViewModel viewModel;

    private CategoryRowAdapter adapter;
    private final List<Category> categoryList = new ArrayList<>();

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    private OnCategoryClickListener listener;

    public void setOnCategoryClickListener(OnCategoryClickListener l) {
        this.listener = l;
    }

    public CategoryComponent(View view, LifecycleOwner lifecycleOwner, HomeViewModel viewModel) {
        this.view = view;
        this.lifecycleOwner = lifecycleOwner;
        this.viewModel = viewModel;
    }

    public void init() {
        // Nút "Tất cả"
        View categoryRoot = view.findViewById(R.id.includeCategory);
        View btnAll = (categoryRoot != null)
                ? categoryRoot.findViewById(R.id.btnAllCategories)
                : view.findViewById(R.id.btnAllCategories);
        if (btnAll != null) {
            btnAll.setOnClickListener(v ->
                    view.getContext().startActivity(
                            new Intent(view.getContext(), AllCategoriesActivity.class)));
        }

        // Tìm RecyclerView
        RecyclerView rv = (categoryRoot != null)
                ? categoryRoot.findViewById(R.id.rvCategory)
                : view.findViewById(R.id.rvCategory);

        if (rv != null) {
            categoryList.addAll(buildDefaultCategories());

            adapter = new CategoryRowAdapter(view.getContext(), categoryList);
            // 2 hàng cuộn ngang
            androidx.recyclerview.widget.GridLayoutManager glm =
                    new androidx.recyclerview.widget.GridLayoutManager(
                            view.getContext(), 2,
                            RecyclerView.HORIZONTAL, false);
            rv.setLayoutManager(glm);
            rv.setAdapter(adapter);

            adapter.setOnItemClickListener(category -> {
                if (listener != null) {
                    listener.onCategoryClick(category);
                } else {
                    Intent intent = new Intent(view.getContext(), CategoryActivity.class);
                    intent.putExtra("category_id", category.getCategoryId());
                    intent.putExtra("category_name", category.getCategoryName());
                    view.getContext().startActivity(intent);
                }
            });

            adapter.setOnMoreClickListener(() ->
                    view.getContext().startActivity(
                            new Intent(view.getContext(), AllCategoriesActivity.class)));
        }

        observeCategories();
    }

    private void observeCategories() {
        if (viewModel == null || lifecycleOwner == null) return;
        viewModel.getCategoriesLiveData().observe(lifecycleOwner, categories -> {
            if (categories == null || categories.isEmpty()) return;
            updateCategories(categories);
        });
    }

    public void updateCategories(List<Category> newCategories) {
        if (newCategories == null || newCategories.isEmpty()) return;
        categoryList.clear();
        categoryList.addAll(newCategories);
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    public void submitList(List<Category> data) {
        updateCategories(data);
    }

    // =========================================================
    // DANH MỤC MẶC ĐỊNH — đủ icon drawable
    // =========================================================

    /**
     * Xây dựng danh sách 10 danh mục mặc định với icon drawable sẵn có.
     * Được dùng khi DB chưa trả về dữ liệu.
     */
    private List<Category> buildDefaultCategories() {
        List<Category> list = new ArrayList<>();

        // Nhà hàng / Cơm
        list.add(makeCat("res_com",       "Cơm bình dân",    "ic_rice_bowl"));
        // Phở & Bún
        list.add(makeCat("res_pho",       "Phở & Bún",       "ic_noodle"));
        // Lẩu & Nướng
        list.add(makeCat("res_lau",       "Lẩu & Nướng",     "ic_hotpot"));
        // Chợ & Siêu thị
        list.add(makeCat("market",        "Chợ & Siêu thị",  "ic_supermarket"));
        // Máy bán hàng
        list.add(makeCat("vending",       "Máy bán hàng",    "ic_vending"));
        // Trà sữa / Quán nước
        list.add(makeCat("cafe_tra_sua",  "Trà sữa",         "ic_milk_tea"));
        // Cà phê
        list.add(makeCat("cafe_ca_phe",   "Cà phê",          "ic_coffee_cup"));
        // Đồ ăn nhanh
        list.add(makeCat("ff_ga_ran",     "Gà rán",          "ic_fried_chicken"));
        // Bánh mì
        list.add(makeCat("res_banh_mi",   "Bánh mì",         "ic_bun"));
        // Hải sản
        list.add(makeCat("res_hai_san",   "Hải sản",         "ic_grill"));
        // Pizza
        list.add(makeCat("ff_pizza",      "Pizza",           "ic_pizza"));
        // Sinh tố
        list.add(makeCat("cafe_sinh_to",  "Sinh tố",         "ic_fruit"));
        // Sushi
        list.add(makeCat("ff_sushi",      "Sushi",           "ic_sushi"));
        // Kem & Chè
        list.add(makeCat("cafe_kem",      "Kem & Chè",       "ic_ice_cream"));

        return list;
    }

    /**
     * Tạo Category với icon drawable local.
     * @param iconName tên drawable không có extension, VD: "ic_rice_bowl"
     */
    private Category makeCat(String id, String name, String iconName) {
        Category cat = new Category(id, name);

        Image icon = new Image();
        icon.setSource(Image.ImageSource.LOCAL);
        icon.setType(Image.ImageType.CATEGORY);
        icon.setImageValue(iconName);
        cat.setCategoryIcon(icon);

        return cat;
    }
}
