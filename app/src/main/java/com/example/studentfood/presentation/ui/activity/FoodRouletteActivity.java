package com.example.studentfood.presentation.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.data.local.dao.FavoriteDao;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.data.remote.datasource.PlaceRemoteDataSource;
import com.example.studentfood.data.repository.PlaceRepository;
import com.example.studentfood.domain.model.Place;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.example.studentfood.databinding.ActivityFoodRouletteBinding;

public class FoodRouletteActivity extends AppCompatActivity {

    private ActivityFoodRouletteBinding binding;
    private List<Place> availablePlaces = new ArrayList<>();
    private List<Place> allLoadedPlaces = new ArrayList<>();
    private Place selectedPlace;
    private double userLat = 10.8507; // Default Thủ Đức
    private double userLng = 106.7719;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFoodRouletteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
        setupLottie();
        getCurrentLocationAndLoadPlaces();

        binding.switchFavoriteOnly.setOnCheckedChangeListener((buttonView, isChecked) -> filterPlaces(isChecked));

        binding.btnSpin.btnConfirm.setOnClickListener(v -> startRoulette());
        binding.btnGoToPlace.setOnClickListener(v -> {
//            if (selectedPlace != null) {
//                Intent intent = new Intent(this, PlaceDetailActivity.class);
//                intent.putExtra(PlaceDetailActivity.DATA_TYPE, PlaceDetailActivity.TYPE_OSM_PLACE);
//                intent.putExtra(PlaceDetailActivity.EXTRA_PLACE, (android.os.Parcelable) selectedPlace);
//                intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, selectedPlace.getId());
//                // Pass user location used for searching
//                intent.putExtra(PlaceDetailActivity.EXTRA_USER_LAT, userLat);
//                intent.putExtra(PlaceDetailActivity.EXTRA_USER_LNG, userLng);
//                startActivity(intent);
//            }
        });
    }

    private void setupLottie() {
        // Load Lottie từ URL và xử lý lỗi để tránh crash 403
        binding.lottieWheel.setAnimationFromUrl("https://lottie.host/8d43818e-6b95-467f-8d76-508b907f1d4f/mN696p6K3l.json");
        binding.lottieWheel.setFailureListener(result -> {
            // Nếu lỗi (như 403), hiển thị một icon hoặc thông báo nhẹ thay vì crash
            binding.lottieWheel.setImageResource(R.drawable.ic_notification); // Fallback icon
            binding.lottieWheel.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        });
    }

    private void setupToolbar() {
        binding.layoutToolbar.txtTitle.setText(getString(R.string.roulette_title));
        binding.layoutToolbar.btnBack.setOnClickListener(v -> finish());
    }

    private void getCurrentLocationAndLoadPlaces() {
        com.example.studentfood.data.manager.LocationManager.getInstance(this).getLastLocation(location -> {
            if (location != null) {
                userLat = location.getLatitude();
                userLng = location.getLongitude();
            }
            //loadPlaces();
        });
    }

//    private void loadPlaces() {
//        // Khởi tạo các data source cần thiết
//        LocalDataSource local = new LocalDataSource(this);
//        PlaceRemoteDataSource remote = new PlaceRemoteDataSource();
//
//        // Lấy dữ liệu từ Repository sử dụng tọa độ thực tế hoặc mặc định
//        PlaceRepository.getInstance(local, remote).getUnifiedPois(userLat, userLng, 1000, new PlaceRepository.PlacesCallback() {
//            @Override
//            public void onSuccess(List<Place> places) {
//                allLoadedPlaces.clear();
//                allLoadedPlaces.addAll(places);
//                filterPlaces(binding.switchFavoriteOnly.isChecked());
//            }
//
//            @Override
//            public void onError(String error) {
//                Toast.makeText(FoodRouletteActivity.this, getString(R.string.roulette_error), Toast.LENGTH_SHORT).show();
//            }
//        });
//    }

    private void filterPlaces(boolean favoriteOnly) {
        if (!favoriteOnly) {
            availablePlaces.clear();
            availablePlaces.addAll(allLoadedPlaces);
            return;
        }

        com.example.studentfood.domain.model.User user = UserManager.getUser(this);
        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để lọc quán yêu thích", Toast.LENGTH_SHORT).show();
            binding.switchFavoriteOnly.setChecked(false);
            return;
        }

//        FavoriteDao favoriteDAO =
//            new FavoriteDao(this);
//        List<Place> favorites = new ArrayList<>();
//        for (Place p : allLoadedPlaces) {
//            if (favoriteDAO.isFavorite(user.getUserId(), p.getId())) {
//                favorites.add(p);
//            }
//        }

//        if (favorites.isEmpty()) {
//            Toast.makeText(this, "Bạn chưa có quán yêu thích nào trong khu vực này", Toast.LENGTH_SHORT).show();
//            binding.switchFavoriteOnly.setChecked(false);
//            availablePlaces.clear();
//            availablePlaces.addAll(allLoadedPlaces);
//        } else {
//            availablePlaces.clear();
//            availablePlaces.addAll(favorites);
//        }
    }

    private void startRoulette() {
        if (availablePlaces.isEmpty()) {
            Toast.makeText(this, getString(R.string.roulette_loading), Toast.LENGTH_SHORT).show();
           // loadPlaces(); // Thử tải lại
            return;
        }

        binding.btnSpin.btnConfirm.setEnabled(false);
        binding.cardResult.setVisibility(View.GONE);
        binding.tvRouletteHint.setText(getString(R.string.roulette_hint_spinning));
        
        binding.lottieWheel.playAnimation();

        // Giả lập thời gian quay 3 giây
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            binding.lottieWheel.pauseAnimation();
            showResult();
            binding.btnSpin.btnConfirm.setEnabled(true);
            binding.btnSpin.btnConfirm.setText(getString(R.string.roulette_btn_retry));
        }, 3000);
    }

    private void showResult() {
        Random random = new Random();
        selectedPlace = availablePlaces.get(random.nextInt(availablePlaces.size()));

        binding.tvResultName.setText(selectedPlace.getName());
        binding.tvResultAddress.setText(selectedPlace.getLocation().getAddress() != null ? 
                selectedPlace.getLocation().getAddress() : "Địa chỉ đang cập nhật");
        
        binding.tvRouletteHint.setText(getString(R.string.roulette_hint_result));
        binding.cardResult.setVisibility(View.VISIBLE);

        if (selectedPlace.getImages() != null && !selectedPlace.getImages().isEmpty()) {
            String imageUrl = selectedPlace.getImages().get(0).getImageValue();
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.sample_food2)
                    .error(R.drawable.sample_food2)
                    .into(binding.imgResult);
        } else {
            binding.imgResult.setImageResource(R.drawable.sample_food2);
        }
        
        // Hiệu ứng scale cho card kết quả
        binding.cardResult.setScaleX(0);
        binding.cardResult.setScaleY(0);
        binding.cardResult.animate().scaleX(1).scaleY(1).setDuration(500).start();
    }
}