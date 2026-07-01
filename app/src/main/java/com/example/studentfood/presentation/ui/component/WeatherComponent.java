package com.example.studentfood.presentation.ui.component;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.lifecycle.LifecycleOwner;

import com.example.studentfood.R;
import com.example.studentfood.data.repository.WeatherResponse;
import com.example.studentfood.presentation.viewmodel.HomeViewModel;
import com.example.studentfood.utils.WeatherData;
import com.example.studentfood.utils.WeatherMapper;
import com.example.studentfood.utils.LoadingStateManager;

import com.facebook.shimmer.ShimmerFrameLayout;

public class WeatherComponent {

    private TextView txtTemp, txtCity, txtWeatherDesc, txtFoodSuggest, txtFoodLabel;
    private ImageView imgWeather, imgFood;
    private CardView cardWeather;
    private View lineDivider;
    private ShimmerFrameLayout shimmerWeather;
    private View weatherCardView;

    private Context context;
    private HomeViewModel viewModel;
    private LifecycleOwner lifecycleOwner;
    private ObjectAnimator currentAnimator;
    private LoadingStateManager loadingStateManager;
    
    // Cache để tránh update UI không cần thiết
    private WeatherResponse lastWeatherData = null;

    // Static flag để tránh register shimmer nhiều lần
    private static boolean weatherShimmerRegistered = false;

    public WeatherComponent(Context context,
                            View rootView,
                            LifecycleOwner lifecycleOwner,
                            HomeViewModel viewModel,
                            androidx.fragment.app.Fragment fragment) {

        this.context = context;
        this.viewModel = viewModel;
        this.lifecycleOwner = lifecycleOwner;

        // Set Section Title - Tìm chính xác trong vùng Weather để tránh nhầm với các section khác
        try {
            View weatherGroup = rootView.findViewById(R.id.includeWeather);
            if (weatherGroup != null) {
                // Thử tìm bằng ID đã override trong layout_home_weather.xml
                TextView tv = weatherGroup.findViewById(R.id.tvWeatherSectionTitle);
                if (tv == null) {
                    // Nếu không thấy, thử tìm bằng ID gốc tvSectionTitle bên trong group này
                    tv = weatherGroup.findViewById(R.id.tvSectionTitle);
                }
                
                if (tv != null) {
                    tv.setText("Gợi ý theo thời tiết");
                }
            } else {
                // Fallback: Tìm trên toàn bộ rootView nếu không thấy includeWeather
                TextView tvGlobal = rootView.findViewById(R.id.tvWeatherSectionTitle);
                if (tvGlobal != null) tvGlobal.setText("Gợi ý theo thời tiết");
            }
        } catch (Exception e) {
            Log.e("WeatherComponent", "Lỗi khi gán tiêu đề: " + e.getMessage());
        }

        // Get LoadingStateManager from shared ViewModel
        this.loadingStateManager = new androidx.lifecycle.ViewModelProvider(
            fragment.requireActivity()
        ).get(LoadingStateManager.class);

        // Tìm weather card. Thử cả 2 ID (gốc và override)
        cardWeather = rootView.findViewById(R.id.weatherCardView);
        if (cardWeather == null) {
            cardWeather = rootView.findViewById(R.id.cardWeather);
        }

        // Luôn tìm Shimmer và Container từ rootView
        shimmerWeather = rootView.findViewById(R.id.shimmerWeather);
        weatherCardView = rootView.findViewById(R.id.weatherCardView);
        if (weatherCardView == null) {
            weatherCardView = cardWeather; // Fallback nếu không dùng ID override
        }

        // Register shimmer và content với LoadingStateManager - chỉ register 1 lần
        if (!weatherShimmerRegistered) {
            if (shimmerWeather != null) {
                loadingStateManager.registerShimmer(LoadingStateManager.LOADING_WEATHER, shimmerWeather);
                Log.d("WeatherComponent", "Weather shimmer registered successfully");
            } else {
                Log.e("WeatherComponent", "Weather shimmer is NULL! Check layout ID: shimmerWeather");
            }
            if (weatherCardView != null) {
                loadingStateManager.registerContentView(LoadingStateManager.LOADING_WEATHER, weatherCardView);
                Log.d("WeatherComponent", "Weather content view registered successfully");
            } else {
                Log.e("WeatherComponent", "Weather content view is NULL! Check layout ID");
            }
            weatherShimmerRegistered = true;
        } else {
            Log.d("WeatherComponent", "Weather shimmer already registered, skipping");
        }

        if (cardWeather != null) {
            // Tìm các view bên trong cardWeather
            txtTemp = cardWeather.findViewById(R.id.txtTemp);
            txtCity = cardWeather.findViewById(R.id.txtCity);
            imgWeather = cardWeather.findViewById(R.id.imgWeather);
            txtWeatherDesc = cardWeather.findViewById(R.id.txtWeatherDesc);

            // Tìm layout food suggest
            LinearLayout layoutFoodSuggest = cardWeather.findViewById(R.id.layoutFoodSuggest);
            if (layoutFoodSuggest != null) {
                txtFoodSuggest = layoutFoodSuggest.findViewById(R.id.txtFoodSuggest);
                txtFoodLabel = layoutFoodSuggest.findViewById(R.id.txtFoodLabel);
                imgFood = layoutFoodSuggest.findViewById(R.id.imgFood);
            }

            // Tìm thanh chia
            lineDivider = cardWeather.findViewById(R.id.lineDivider);

            // Gán sự kiện click để mở Activity gợi ý món ăn
            cardWeather.setOnClickListener(v -> navigateToWeatherDetail());

            if (layoutFoodSuggest != null) {
                layoutFoodSuggest.setOnClickListener(v -> navigateToWeatherDetail());
            }
        }

        observeWeather();

        // Test logic mới (chỉ để debug, xóa khi production)
        WeatherMapper.testTimePeriodLogic();
    }

    private void observeWeather() {
        Log.d("WeatherComponent", "Starting to observe weather data");

        // Force stop shimmer sau 5 giây để tránh chạy vô hạn
        new Handler().postDelayed(() -> {
            Log.d("WeatherComponent", "Force stopping weather shimmer after timeout");
            loadingStateManager.stopLoading(LoadingStateManager.LOADING_WEATHER);
        }, 5000);

        // Debug: Kiểm tra weatherLiveData có data không
        WeatherResponse currentData = viewModel.getWeatherLiveData().getValue();
        Log.d("WeatherComponent", "Current weatherLiveData value: " + (currentData != null ? currentData.name + " " + currentData.main.temp + "°C" : "null"));

        viewModel.getWeatherLiveData().observe(lifecycleOwner, data -> {
            Log.d("WeatherComponent", "Weather data received: " + (data != null ? data.name + " " + data.main.temp + "°C" : "null"));
            if (data != null) {
                // Chỉ update UI nếu data thực sự thay đổi để tránh trigger loading không cần thiết
                updateWeatherUI(data);
            } else {
                Log.d("WeatherComponent", "Weather data is null, setting default weather");
                setDefaultWeather();
            }
        });
    }

    public void updateWeatherUI(WeatherResponse data) {
        Log.d("WeatherComponent", "updateWeatherUI called with data: " + (data != null ? "non-null" : "null"));
        if (data == null) {
            Log.d("WeatherComponent", "Data is null, setting default weather");
            setDefaultWeather();
            return;
        }

        // Dừng loading weather component khi có dữ liệu - QUAN TRỌNG: Luôn dừng shimmer
        Log.d("WeatherComponent", "Stopping weather shimmer - data received");
        loadingStateManager.stopLoading(LoadingStateManager.LOADING_WEATHER);

        // Force stop shimmer trực tiếp để đảm bảo shimmer dừng ngay lập tức
        if (shimmerWeather != null) {
            Log.d("WeatherComponent", "Force stopping shimmer directly - shimmer found");
            shimmerWeather.stopShimmer();
            shimmerWeather.setVisibility(View.GONE);
        } else {
            Log.e("WeatherComponent", "shimmerWeather is null - cannot stop directly");
        }

        // Backup: Tìm và stop tất cả shimmer weather trong view hierarchy
        if (context instanceof android.app.Activity) {
            android.app.Activity activity = (android.app.Activity) context;
            View rootView = activity.findViewById(android.R.id.content);
            if (rootView != null) {
                findAndStopAllWeatherShimmers(rootView);
            }
        }
        
        if (weatherCardView != null) {
            weatherCardView.setVisibility(View.VISIBLE);
            Log.d("WeatherComponent", "Weather card set to VISIBLE");
        } else {
            Log.e("WeatherComponent", "weatherCardView is null");
        }
        
        // Check cache để tránh update UI nếu data không thay đổi
        if (lastWeatherData != null && isSameWeatherData(lastWeatherData, data)) {
            Log.d("WeatherComponent", "Weather data unchanged, shimmer already stopped, skipping UI update");
            return;
        }
        
        lastWeatherData = data; // Update cache

        // Su dung WeatherMapper de map data (sẽ tự động tính isNight dựa trên sunrise/sunset)
        WeatherData weatherData = WeatherMapper.mapWeatherResponse(data, context, false); // Tham số isNight sẽ được tính toán lại bên trong

        // Cap nhat UI voi weather data
        Log.d("WeatherComponent", "Updating UI - Temp: " + Math.round(data.main.temp) + "°C, City: " + weatherData.cityName);
        if (txtTemp != null) txtTemp.setText(Math.round(data.main.temp) + "°C");
        if (txtCity != null) txtCity.setText(weatherData.cityName);
        if (txtWeatherDesc != null) txtWeatherDesc.setText(weatherData.weatherDescription);
        if (txtFoodSuggest != null) txtFoodSuggest.setText(weatherData.foodSuggestion);
        if (imgWeather != null) {
            imgWeather.setImageResource(weatherData.weatherIcon);
            imgWeather.setColorFilter(weatherData.iconTintColor);
        }
        if (cardWeather != null) cardWeather.setBackgroundResource(weatherData.backgroundResource);

        // Cap nhat mau sac
        if (txtTemp != null) txtTemp.setTextColor(weatherData.textColor);
        if (txtCity != null) txtCity.setTextColor(weatherData.textColor);
        if (txtWeatherDesc != null) txtWeatherDesc.setTextColor(weatherData.subTextColor);

        if (txtFoodSuggest != null) txtFoodSuggest.setTextColor(weatherData.subTextColor);
        if (txtFoodLabel != null) txtFoodLabel.setTextColor(weatherData.textColor);
        if (imgFood != null) imgFood.setColorFilter(weatherData.iconTintColor);
        if (lineDivider != null) lineDivider.setBackgroundColor(weatherData.dividerColor);

        // Ap dung animation (Quan trọng: Phải gán lại currentAnimator để cancel đúng lần sau)
        if (weatherData.shouldAnimate) {
            currentAnimator = WeatherMapper.applyAnimation(imgWeather, weatherData.animationType, currentAnimator);
        } else {
            WeatherMapper.stopAnimation(currentAnimator);
            currentAnimator = null;
        }
    }


    private void setDefaultWeather() {
        Log.d("WeatherComponent", "setDefaultWeather called - waiting for data");

        // Dừng shimmer để tránh chạy mãi khi không có data
        loadingStateManager.stopLoading(LoadingStateManager.LOADING_WEATHER);

        // No hardcoded data here, let it be empty or a loading state until observeWeather receives data
        if (txtTemp != null) txtTemp.setText("--°C");
        if (txtCity != null) txtCity.setText("Đang tải...");
        if (txtWeatherDesc != null) txtWeatherDesc.setText("...");
    }

    public void navigateToWeatherDetail() {
        Intent intent = new Intent(context, com.example.studentfood.presentation.ui.activity.WeatherFoodSuggestionActivity.class);

        // Get current location from HomeViewModel if available
        if (viewModel != null) {
            // Try to get location from weather data
            WeatherResponse weatherData = viewModel.getWeatherLiveData().getValue();
            if (weatherData != null && weatherData.coord != null) {
                intent.putExtra(com.example.studentfood.presentation.ui.activity.WeatherFoodSuggestionActivity.EXTRA_USER_LAT, weatherData.coord.lat);
                intent.putExtra(com.example.studentfood.presentation.ui.activity.WeatherFoodSuggestionActivity.EXTRA_USER_LNG, weatherData.coord.lon);
                intent.putExtra("city_name", weatherData.name);
                Log.d("WeatherComponent", "Passing location to WeatherFoodSuggestion: " + weatherData.coord.lat + ", " + weatherData.coord.lon);
            } else {
                Log.w("WeatherComponent", "No weather data available for location");
            }
        }

        context.startActivity(intent);
    }

    /**
     * So sánh 2 weather data để xem có thay đổi không
     */
    private boolean isSameWeatherData(WeatherResponse oldData, WeatherResponse newData) {
        if (oldData == null || newData == null) return false;

        // So sánh các trường quan trọng
        boolean sameTemp = Math.abs(oldData.main.temp - newData.main.temp) < 0.1;
        boolean sameCity = oldData.name != null && oldData.name.equals(newData.name);

        // So sánh weather condition - cần kiểm tra null và array length
        boolean sameWeather = true;
        if (oldData.weather != null && newData.weather != null
                && oldData.weather.length > 0 && newData.weather.length > 0) {
            // Cả hai đều có weather data, so sánh phần tử đầu tiên
            sameWeather = oldData.weather[0].main != null && oldData.weather[0].main.equals(newData.weather[0].main);
        } else if (oldData.weather != null || newData.weather != null) {
            // Một trong hai có weather, một không -> khác nhau
            sameWeather = false;
        }

        return sameTemp && sameCity && sameWeather;
    }

    /**
     * Tìm và stop tất cả shimmer weather trong view hierarchy
     */
    private void findAndStopAllWeatherShimmers(View view) {
        if (view == null) return;

        // Kiểm tra nếu đây là shimmer weather
        if (view instanceof com.facebook.shimmer.ShimmerFrameLayout) {
            String viewId = getViewIdName(view);
            if (viewId != null && viewId.toLowerCase().contains("shimmer") &&
                (viewId.toLowerCase().contains("weather") || viewId.toLowerCase().contains("thoitiet"))) {
                Log.d("WeatherComponent", "Found weather shimmer: " + viewId + " - stopping it");
                com.facebook.shimmer.ShimmerFrameLayout shimmer = (com.facebook.shimmer.ShimmerFrameLayout) view;
                shimmer.stopShimmer();
                shimmer.setVisibility(View.GONE);
            }
        }

        // Đệ quy tìm trong child views
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                findAndStopAllWeatherShimmers(group.getChildAt(i));
            }
        }
    }

    /**
     * Lấy tên của view ID để debug
     */
    private String getViewIdName(View view) {
        try {
            if (view.getId() != View.NO_ID) {
                return view.getContext().getResources().getResourceEntryName(view.getId());
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }
}
