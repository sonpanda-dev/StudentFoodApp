package com.example.studentfood.presentation.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.studentfood.R;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.databinding.FragmentUserBinding;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.ui.activity.EditProfileActivity;
import com.example.studentfood.presentation.ui.activity.MealReceiptActivity;
import com.example.studentfood.presentation.ui.adapter.ProfileAdapter;
import com.example.studentfood.presentation.ui.adapter.ProfileMenuItem;

import java.util.ArrayList;
import java.util.List;

/**
 * UserFragment - Fragment hiển thị thông tin user và các chức năng
 */
public class UserFragment extends Fragment implements ProfileAdapter.OnProfileClickListener {

    private FragmentUserBinding binding;
    private ProfileAdapter profileAdapter;
    private ActivityResultLauncher<Intent> editProfileLauncher;

    private static final int ID_MANAGE_RESTAURANT = 0;
    private static final int ID_EDIT_PROFILE = 1;
    private static final int ID_STATISTIC = 2;
    private static final int ID_MY_REVIEW = 3;
    private static final int ID_NOTIFICATION = 4;
    private static final int ID_FAVORITES = 5;
    private static final int ID_REVIEW_HISTORY = 6;
    private static final int ID_PROMOTION = 7;
    private static final int ID_SUPPORT = 8;
    private static final int ID_POLICY = 9;
    private static final int ID_SETTINGS = 10;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentUserBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initEditProfileLauncher();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);
        loadData();
    }

    private void initViews(View view) {
        profileAdapter = new ProfileAdapter(this);
        binding.rvProfile.setAdapter(profileAdapter);
        binding.rvProfile.setHasFixedSize(false);

        // Ẩn/hiện BottomNav khi cuộn
        if (requireActivity() instanceof com.example.studentfood.presentation.ui.activity.MainActivity) {
            ((com.example.studentfood.presentation.ui.activity.MainActivity) requireActivity())
                    .attachBottomNavToRecyclerView(binding.rvProfile);
        }
    }

    private void initEditProfileLauncher() {
        editProfileLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == -1 && result.getData() != null) {
                        User updatedUser = result.getData().getParcelableExtra("updated_user");
                        if (updatedUser != null) {
                            loadData(); // Reload all to sync UI
                        }
                    }
                });
    }

    private void loadData() {
        User user = UserManager.getUser(requireContext());
        List<ProfileMenuItem> menuItems = new ArrayList<>();

        if (user != null) {
            // Hiển thị nút quản lý nếu là chủ quán
            if (user.getRole() == User.Role.OWNER) {
                menuItems.add(new ProfileMenuItem(ID_MANAGE_RESTAURANT, R.drawable.ic_restaurant, "Quản lý cửa hàng", true));
            }
            
            menuItems.add(new ProfileMenuItem(ID_EDIT_PROFILE, R.drawable.ic_edit, "Chỉnh sửa thông tin"));
            menuItems.add(new ProfileMenuItem(ID_STATISTIC, R.drawable.ic_statistic, "Thống kê cá nhân"));
            menuItems.add(new ProfileMenuItem(ID_MY_REVIEW, R.drawable.ic_my_review, "Bài đánh giá của tôi"));
            menuItems.add(new ProfileMenuItem(ID_NOTIFICATION, R.drawable.ic_notification, "Thông báo"));
            menuItems.add(new ProfileMenuItem(ID_FAVORITES, R.drawable.ic_favorite, "Quán yêu thích"));
            menuItems.add(new ProfileMenuItem(ID_REVIEW_HISTORY, R.drawable.ic_time, "Lịch sử đánh giá"));
            menuItems.add(new ProfileMenuItem(ID_PROMOTION, R.drawable.ic_offer, "Khuyến mãi"));
            menuItems.add(new ProfileMenuItem(ID_SUPPORT, R.drawable.ic_support, "Hỗ trợ"));
            menuItems.add(new ProfileMenuItem(ID_POLICY, R.drawable.ic_policy, "Chính sách"));
            menuItems.add(new ProfileMenuItem(ID_SETTINGS, R.drawable.ic_setting, "Cài đặt"));
        }

        profileAdapter.setData(user, menuItems);
    }

    @Override
    public void onMenuItemClick(ProfileMenuItem item) {
        switch (item.getId()) {
            case ID_MANAGE_RESTAURANT:
                if (getActivity() instanceof com.example.studentfood.presentation.ui.activity.MainActivity) {
                    com.example.studentfood.presentation.ui.activity.MainActivity mainActivity = (com.example.studentfood.presentation.ui.activity.MainActivity) getActivity();
                    com.google.android.material.bottomnavigation.BottomNavigationView navView = mainActivity.findViewById(R.id.bottomNavigation);
                    if (navView != null) {
                        navView.setSelectedItemId(R.id.nav_manage);
                    }
                }
                break;
            case ID_EDIT_PROFILE:
                openEditProfile();
                break;
            case ID_STATISTIC:
                if (UserManager.isGuest()) showLoginRequiredDialog();
                else startActivity(new Intent(requireContext(), MealReceiptActivity.class));
                break;
            case ID_MY_REVIEW:
                if (UserManager.isGuest()) showLoginRequiredDialog();
                else startActivity(new Intent(requireContext(), com.example.studentfood.presentation.ui.activity.ReviewActivity.class));
                break;
            case ID_NOTIFICATION:
                if (UserManager.isGuest()) showLoginRequiredDialog();
                else startActivity(new Intent(requireContext(), com.example.studentfood.presentation.ui.activity.NotificationActivity.class));
                break;
            case ID_FAVORITES:
                if (UserManager.isGuest()) showLoginRequiredDialog();
                else startActivity(new Intent(requireContext(), com.example.studentfood.presentation.ui.activity.FavoriteActivity.class));
                break;
            case ID_REVIEW_HISTORY:
                if (UserManager.isGuest()) showLoginRequiredDialog();
                else startActivity(new Intent(requireContext(), com.example.studentfood.presentation.ui.activity.ActivityHistoryActivity.class));
                break;
            case ID_PROMOTION:
                if (UserManager.isGuest()) showLoginRequiredDialog();
                else startActivity(new Intent(requireContext(), com.example.studentfood.presentation.ui.activity.VoucherWalletActivity.class));
                break;
            case ID_SUPPORT:
                startActivity(new Intent(requireContext(), com.example.studentfood.presentation.ui.activity.HelpCenterActivity.class));
                break;
            case ID_POLICY:
                startActivity(new Intent(requireContext(), com.example.studentfood.presentation.ui.activity.TermsPolicyActivity.class));
                break;
            case ID_SETTINGS:
                startActivity(new Intent(requireContext(), com.example.studentfood.presentation.ui.activity.SettingsActivity.class));
                break;
        }
    }

    @Override
    public void onLogoutClick() {
        UserManager.clear(requireContext());
        toast("Đã đăng xuất");
        loadData();
    }

    @Override
    public void onLoginClick() {
        Intent intent = new Intent(requireContext(), com.example.studentfood.presentation.ui.activity.LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    @Override
    public void onAvatarClick() {
        openEditProfile();
    }

    private void openEditProfile() {
        User user = UserManager.getUser(requireContext());
        if (user == null) return;

        Intent intent = new Intent(requireContext(), EditProfileActivity.class);
        intent.putExtra("user", (android.os.Parcelable) user);
        editProfileLauncher.launch(intent);
    }

    private void showLoginRequiredDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Cần đăng nhập")
                .setMessage("Bạn cần đăng nhập để sử dụng chức năng này")
                .setPositiveButton("Đăng nhập", (dialog, which) -> onLoginClick())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void toast(String msg) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
