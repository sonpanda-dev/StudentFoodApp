package com.example.studentfood.presentation.ui.activity;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import android.view.View;
import com.example.studentfood.R;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.databinding.ActivityMainBinding;
import com.example.studentfood.domain.model.User;

import java.util.concurrent.Executors;
import androidx.core.view.WindowCompat;
import java.util.HashSet;
import java.util.Set;

import com.example.studentfood.presentation.ui.customview.CurvedEdgeTreatment;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.shape.ShapeAppearanceModel;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.util.TypedValue;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final long BOTTOM_NAV_ANIM_DURATION_MS = 220L;

    private ActivityMainBinding binding;
    private long backPressedTime;
    private Toast backToast;
    private NavController navController;
    private final Set<Integer> hideBottomNavDestinations = new HashSet<>();
    private final Set<Integer> showBottomNavDestinations = new HashSet<>();
    private boolean isBottomNavHidden = false;
    private boolean targetBottomNavHidden = false;
    private androidx.recyclerview.widget.RecyclerView bottomNavScrollTarget;
    private int lastHandledDestinationId = -1;
    private Boolean lastHandledShouldHide = null;

    // Khoi tao moi thu can thiet cho Activity khi no duoc tao
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // EDGE TO EDGE
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initHideBottomNavDestinations();

        updateBottomNavMenu();
        handleIntentLocation(getIntent());
        setupNavigation();
        setupBottomNavShape(); // Thêm dòng này
        setupBackPressedHandler();
    }

    private void setupBottomNavShape() {
        // FAB size = 56dp → bán kính = 28dp.
        // FAB dùng layout_anchorGravity="top|center" + layout_marginBottom="28dp"
        // → tâm FAB nằm đúng tại mép top của BottomNav (y=0).
        // cradleRadius = 28dp (bán kính FAB) + 4dp gap = 32dp
        // cradleVerticalOffset = 0 vì tâm FAB = mép top bar
        float cradleRadius = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 32f, getResources().getDisplayMetrics());
        float roundedCornerRadius = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12f, getResources().getDisplayMetrics());
        float cradleVerticalOffset = 0f;

        CurvedEdgeTreatment curvedEdgeTreatment = new CurvedEdgeTreatment(
                cradleRadius,
                roundedCornerRadius,
                cradleVerticalOffset
        );

        ShapeAppearanceModel shapeAppearanceModel = new ShapeAppearanceModel.Builder()
                .setTopEdge(curvedEdgeTreatment)
                .build();

        MaterialShapeDrawable materialShapeDrawable = new MaterialShapeDrawable(shapeAppearanceModel);
        materialShapeDrawable.setShadowCompatibilityMode(MaterialShapeDrawable.SHADOW_COMPAT_MODE_ALWAYS);
        materialShapeDrawable.setFillColor(ColorStateList.valueOf(Color.WHITE));
        
        // Đổ bóng rõ ràng hơn
        materialShapeDrawable.setElevation(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8f, getResources().getDisplayMetrics()));
        
        // Thêm Stroke để dễ nhìn thấy vết lõm nếu màu nền bị trùng
        materialShapeDrawable.setStrokeWidth(2f);
        materialShapeDrawable.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#E0E0E0")));
        
        // Quan trọng: Đảm bảo interpolation luôn là 1.0
        materialShapeDrawable.setInterpolation(1.0f);

        binding.bottomNavigation.setBackground(materialShapeDrawable);
        // Tắt background tint để background tùy chỉnh hiển thị
        binding.bottomNavigation.setBackgroundTintList(null);
    }

    private void setupBackPressedHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (navController != null && navController.getPreviousBackStackEntry() != null) {
                    navController.navigateUp();
                    return;
                }
                if (backPressedTime + 2000 > System.currentTimeMillis()) {
                    if (backToast != null) backToast.cancel();
                    finish();
                } else {
                    backToast = Toast.makeText(MainActivity.this,
                            "Ấn trở lại 2 lần để thoát", Toast.LENGTH_SHORT);
                    backToast.show();
                    backPressedTime = System.currentTimeMillis();
                }
            }
        });
    }

    private void setupNavigation() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            
            // Kết nối BottomNavigationView với NavController
            NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

            // Xử lý ẩn/hiện BottomNavigationView
            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                int id = destination.getId();
                String destinationName = safeDestinationName(id);
                boolean shouldHide = shouldHideBottomNav(destination);
                Log.d(TAG, "destinationChanged id=" + id + " name=" + destinationName + " hideBottomNav=" + shouldHide);

                // Tránh xử lý lại nếu NavController callback trùng state hiện tại.
                if (id == lastHandledDestinationId && lastHandledShouldHide != null && lastHandledShouldHide == shouldHide) {
                    return;
                }
                lastHandledDestinationId = id;
                lastHandledShouldHide = shouldHide;
                setBottomNavHidden(shouldHide, true);
            });
        }
    }

    private void initHideBottomNavDestinations() {
        hideBottomNavDestinations.clear();
        hideBottomNavDestinations.add(R.id.loginFragment);
        hideBottomNavDestinations.add(R.id.registerFragment);
        hideBottomNavDestinations.add(R.id.detailFragment);

        showBottomNavDestinations.clear();
        showBottomNavDestinations.add(R.id.nav_home);
        showBottomNavDestinations.add(R.id.nav_nearby);
        showBottomNavDestinations.add(R.id.nav_community);
        showBottomNavDestinations.add(R.id.nav_user);
        showBottomNavDestinations.add(R.id.nav_manage);
        showBottomNavDestinations.add(R.id.nav_admin_claims);
    }

    private String safeDestinationName(int destinationId) {
        try {
            return getResources().getResourceEntryName(destinationId);
        } catch (Exception ignored) {
            return "unknown";
        }
    }

    private boolean shouldHideBottomNav(NavDestination destination) {
        NavDestination current = destination;
        while (current != null) {
            if (showBottomNavDestinations.contains(current.getId())) {
                return false;
            }
            if (hideBottomNavDestinations.contains(current.getId())) {
                return true;
            }
            current = current.getParent();
        }
        // Mặc định: destination không thuộc tab bottom-nav thì ẩn.
        return true;
    }

    public void setBottomNavHidden(boolean shouldHide, boolean animate) {
        targetBottomNavHidden = shouldHide;

        if (shouldHide) {
            binding.bottomNavigation.animate().cancel();
            binding.bottomNavigation.setVisibility(View.GONE);
            binding.fab.hide();
            isBottomNavHidden = true;
            return;
        }

        // Hiện lại BottomNav — reset translationY về 0
        binding.bottomNavigation.setVisibility(View.VISIBLE);
        binding.bottomNavigation.animate()
                .translationY(0f)
                .setDuration(BOTTOM_NAV_ANIM_DURATION_MS)
                .start();
        binding.fab.show();
        binding.bottomNavigation.setClickable(true);
        binding.bottomNavigation.setEnabled(true);
        isBottomNavHidden = false;
    }

    /**
     * Ẩn/hiện BottomNav + FAB khi cuộn — dùng translationY animation.
     * Không phụ thuộc vào HideBottomViewOnScrollBehavior.
     */
    public void slideBottomNav(boolean hide) {
        if (isBottomNavHidden) return; // đang ở màn hình force-hide (Detail, Login...)

        if (hide) {
            float translateTo = getBottomNavHideTranslation();
            if (binding.bottomNavigation.getTranslationY() >= translateTo) return; // đã ẩn rồi
            binding.bottomNavigation.animate()
                    .translationY(translateTo)
                    .setDuration(BOTTOM_NAV_ANIM_DURATION_MS)
                    .start();
            binding.fab.hide();
        } else {
            if (binding.bottomNavigation.getTranslationY() == 0f
                    && binding.bottomNavigation.getVisibility() == View.VISIBLE) return; // đang hiện rồi
            binding.bottomNavigation.setVisibility(View.VISIBLE);
            binding.bottomNavigation.animate()
                    .translationY(0f)
                    .setDuration(BOTTOM_NAV_ANIM_DURATION_MS)
                    .start();
            binding.fab.show();
        }
    }

    /**
     * Gắn RecyclerScrollComponent vào RecyclerView để ẩn/hiện BottomNav + FAB mượt mà.
     * Dùng ngưỡng tích lũy: 300px xuống → ẩn, 80px lên → hiện.
     */
    public void attachBottomNavToRecyclerView(androidx.recyclerview.widget.RecyclerView recyclerView) {
        if (recyclerView == null) return;
        if (recyclerView == bottomNavScrollTarget) return;
        bottomNavScrollTarget = recyclerView;

        com.example.studentfood.presentation.ui.component.RecyclerScrollComponent scrollComp =
                new com.example.studentfood.presentation.ui.component.RecyclerScrollComponent(
                        recyclerView,
                        new com.example.studentfood.presentation.ui.component.RecyclerScrollComponent.ScrollCallback() {
                            @Override public void onScrollDown() { slideBottomNav(true); }
                            @Override public void onScrollUp()   { slideBottomNav(false); }
                            @Override public void onAtTop()      { slideBottomNav(false); }
                        });
        scrollComp.attach();
    }

    private float getBottomNavHideTranslation() {
        int height = binding.bottomNavigation.getHeight();
        if (height <= 0) height = binding.bottomNavigation.getMeasuredHeight();
        if (height <= 0) {
            height = (int) (binding.bottomNavigation.getResources().getDisplayMetrics().density * 64f);
        }
        return height;
    }

    @Override
    protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntentLocation(intent);
    }

    private void handleIntentLocation(android.content.Intent intent) {
        if (intent != null && (intent.hasExtra("latitude") || intent.hasExtra("lat"))) {
            double lat = intent.getDoubleExtra("latitude", intent.getDoubleExtra("lat", 0));
            double lng = intent.getDoubleExtra("longitude", intent.getDoubleExtra("lng", 0));
            String address = intent.getStringExtra("address");

            if (lat != 0 && lng != 0) {
                // Sử dụng ViewModel của Activity để tất cả Fragment đều nhận được
                com.example.studentfood.presentation.viewmodel.LocationViewModel locationViewModel =
                        new androidx.lifecycle.ViewModelProvider(this).get(com.example.studentfood.presentation.viewmodel.LocationViewModel.class);
                
                // Đánh dấu là thay đổi quan trọng để các ViewModel khác biết mà load lại data
                locationViewModel.setLocation(new com.google.android.gms.maps.model.LatLng(lat, lng), address);
                
                android.util.Log.d("MainActivity", "Đã nhận vị trí mới từ Map: " + address + " (" + lat + "," + lng + ")");
            }
        }
    }




    private void updateBottomNavMenu() {
        User user = UserManager.getUser(this);

        binding.bottomNavigation.getMenu().clear();

        if (user == null) {
            binding.bottomNavigation.inflateMenu(R.menu.bottom_menu_student);
            return;
        }

        String roleId = user.getRoleId();

        if ("OWNER".equalsIgnoreCase(roleId)) {
            binding.bottomNavigation.inflateMenu(R.menu.bottom_menu_owner);

        } else if ("ADMIN".equalsIgnoreCase(roleId)) {
            binding.bottomNavigation.inflateMenu(R.menu.bottom_menu_admin);

        } else {
            binding.bottomNavigation.inflateMenu(R.menu.bottom_menu_student);
        }
    }

}
