package com.example.studentfood.presentation.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentfood.R;
import com.example.studentfood.domain.model.Category;
import com.example.studentfood.domain.model.CategoryGroup;
import com.example.studentfood.presentation.ui.activity.CategoryActivity;
import com.example.studentfood.presentation.ui.adapter.CategoryGridAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Một tab trong AllCategoriesActivity.
 * Hiển thị toàn bộ danh mục của một nhóm (Nhà hàng / Chợ & Siêu thị / Máy bán hàng / Quán nước / Đồ ăn nhanh).
 */
public class CategoryTabFragment extends Fragment {

    private static final String ARG_GROUP_TYPE = "groupType";
    private static final String ARG_CATEGORIES  = "categories";

    private CategoryGroup.GroupType groupType;
    private ArrayList<Category> categories;

    public static CategoryTabFragment newInstance(CategoryGroup.GroupType type, List<Category> list) {
        CategoryTabFragment f = new CategoryTabFragment();
        Bundle args = new Bundle();
        args.putString(ARG_GROUP_TYPE, type.name());
        args.putSerializable(ARG_CATEGORIES, new ArrayList<>(list));
        f.setArguments(args);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            String typeName = getArguments().getString(ARG_GROUP_TYPE);
            try {
                groupType = CategoryGroup.GroupType.valueOf(typeName);
            } catch (Exception e) {
                groupType = CategoryGroup.GroupType.RESTAURANT;
            }
            //noinspection unchecked
            categories = (ArrayList<Category>) getArguments().getSerializable(ARG_CATEGORIES);
        }
        if (categories == null) categories = new ArrayList<>();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_category_tab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        RecyclerView rv = view.findViewById(R.id.rvCategoryTab);

        // Nếu chưa có dữ liệu thì hiện danh sách mặc định theo nhóm
        List<Category> displayList = (categories != null && !categories.isEmpty())
                ? categories
                : getDefaultCategories();

        GridLayoutManager layoutManager = new GridLayoutManager(requireContext(), 4);
        rv.setLayoutManager(layoutManager);

        CategoryGridAdapter adapter = new CategoryGridAdapter(requireContext(), displayList);
        adapter.setOnItemClickListener(category -> {
            Intent intent = new Intent(requireContext(), CategoryActivity.class);
            intent.putExtra("category_id", category.getCategoryId());
            intent.putExtra("category_name", category.getCategoryName());
            startActivity(intent);
        });
        rv.setAdapter(adapter);
    }

    /**
     * Danh mục mặc định cho từng nhóm khi chưa có dữ liệu từ DB.
     * Sáng tạo tên phù hợp với từng loại địa điểm.
     */
    private List<Category> getDefaultCategories() {
        List<Category> list = new ArrayList<>();
        if (groupType == null) return list;

        switch (groupType) {
            case RESTAURANT:
                list.add(makeCat("res_com",     "Cơm bình dân",     "ic_rice_bowl"));
                list.add(makeCat("res_pho",     "Phở & Bún",        "ic_noodle"));
                list.add(makeCat("res_lau",     "Lẩu & Nướng",      "ic_hotpot"));
                list.add(makeCat("res_banh",    "Bánh mì & Xôi",    "ic_bun"));
                list.add(makeCat("res_com_vp",  "Cơm văn phòng",    "ic_rice_bowl"));
                list.add(makeCat("res_chay",    "Đồ chay",          "ic_fruit"));
                list.add(makeCat("res_bun_bo",  "Bún bò Huế",       "ic_noodle"));
                list.add(makeCat("res_banh_cuon","Bánh cuốn",       "ic_bun"));
                list.add(makeCat("res_mi",      "Mì & Hủ tiếu",     "ic_noodle"));
                list.add(makeCat("res_hai_san", "Hải sản",          "ic_grill"));
                list.add(makeCat("res_bbq",     "Thịt nướng BBQ",   "ic_grill"));
                list.add(makeCat("res_ga",      "Cơm gà & Vịt",     "ic_rice_bowl"));
                break;

            case MARKET:
                list.add(makeCat("market_rau",      "Rau củ quả",       "ic_fruit"));
                list.add(makeCat("market_thit",     "Thịt & Cá",        "ic_grill"));
                list.add(makeCat("market_do_kho",   "Đồ khô",           "ic_convenience"));
                list.add(makeCat("market_gia_vi",   "Gia vị & Sốt",     "ic_convenience"));
                list.add(makeCat("supermarket_big", "Siêu thị lớn",     "ic_supermarket"));
                list.add(makeCat("supermarket_mini","Siêu thị mini",    "ic_supermarket"));
                list.add(makeCat("market_trai_cay", "Trái cây tươi",    "ic_fruit"));
                list.add(makeCat("market_banhkeo",  "Bánh kẹo snack",   "ic_sweet"));
                list.add(makeCat("market_sua",      "Sữa & Sữa chua",   "ic_milk_tea"));
                list.add(makeCat("market_my_pham",  "Đồ dùng cá nhân",  "ic_bag"));
                list.add(makeCat("market_mo",       "Dầu ăn & Mỡ",      "ic_convenience"));
                list.add(makeCat("market_dong_lanh","Đông lạnh",        "ic_convenience"));
                break;

            case VENDING:
                list.add(makeCat("vending_nuoc",   "Nước uống",        "ic_vending"));
                list.add(makeCat("vending_snack",  "Snack & Bánh",     "ic_snack"));
                list.add(makeCat("vending_my_tom", "Mì ly & Cháo",     "ic_noodle"));
                list.add(makeCat("vending_ca_phe", "Cà phê lon",       "ic_coffee_cup"));
                list.add(makeCat("vending_energy", "Nước tăng lực",    "ic_vending"));
                list.add(makeCat("vending_sua",    "Sữa đóng hộp",     "ic_milk_tea"));
                list.add(makeCat("vending_combo",  "Set combo SV",     "ic_bag"));
                list.add(makeCat("vending_keo",    "Kẹo & Chocolate",  "ic_sweet"));
                break;

            case CAFE:
                list.add(makeCat("cafe_tra_sua",   "Trà sữa",          "ic_milk_tea"));
                list.add(makeCat("cafe_ca_phe",    "Cà phê",           "ic_coffee_cup"));
                list.add(makeCat("cafe_sinh_to",   "Sinh tố & Nước ép","ic_fruit"));
                list.add(makeCat("cafe_tra_chanh", "Trà chanh",        "ic_coffee_cup"));
                list.add(makeCat("cafe_nuoc_mia",  "Nước mía",         "ic_coffee_cup"));
                list.add(makeCat("cafe_da_xay",    "Đá xay & Frappe",  "ic_milk_tea"));
                list.add(makeCat("cafe_kem",       "Kem & Chè",        "ic_ice_cream"));
                list.add(makeCat("cafe_bar_sach",  "Work cafe",        "ic_coffee_cup"));
                list.add(makeCat("cafe_matcha",    "Matcha & Trà xanh","ic_coffee_cup"));
                list.add(makeCat("cafe_nuoc_dua",  "Nước dừa tươi",    "ic_coffee_cup"));
                list.add(makeCat("cafe_cocktail",  "Mocktail",         "ic_milk_tea"));
                list.add(makeCat("cafe_hot",       "Đồ uống nóng",     "ic_coffee_cup"));
                break;

            case FAST_FOOD:
                list.add(makeCat("ff_ga_ran",   "Gà rán",           "ic_fried_chicken"));
                list.add(makeCat("ff_burger",   "Burger",           "ic_hot_dog"));
                list.add(makeCat("ff_pizza",    "Pizza",            "ic_pizza"));
                list.add(makeCat("ff_hot_dog",  "Hot dog",          "ic_hot_dog"));
                list.add(makeCat("ff_kimbap",   "Kimbap & Mì Hàn",  "ic_sushi"));
                list.add(makeCat("ff_taiyaki",  "Bánh cá Taiyaki",  "ic_sweet"));
                list.add(makeCat("ff_xien_que", "Xiên que",         "ic_snack"));
                list.add(makeCat("ff_bap",      "Bắp rang chiên",   "ic_snack"));
                list.add(makeCat("ff_sushi",    "Sushi & Onigiri",  "ic_sushi"));
                list.add(makeCat("ff_chao",     "Cháo dinh dưỡng",  "ic_rice_bowl"));
                list.add(makeCat("ff_bo_bia",   "Bò bía & Gỏi cuốn","ic_snack"));
                list.add(makeCat("ff_com_hop",  "Cơm hộp nhanh",    "ic_rice_bowl"));
                break;
        }
        return list;
    }

    private Category makeCat(String id, String name) {
        return makeCat(id, name, null);
    }

    private Category makeCat(String id, String name, String iconName) {
        Category cat = new Category(id, name);
        if (iconName != null) {
            com.example.studentfood.domain.model.Image icon = new com.example.studentfood.domain.model.Image();
            icon.setSource(com.example.studentfood.domain.model.Image.ImageSource.LOCAL);
            icon.setType(com.example.studentfood.domain.model.Image.ImageType.CATEGORY);
            icon.setImageValue(iconName);
            cat.setCategoryIcon(icon);
        }
        return cat;
    }
}
