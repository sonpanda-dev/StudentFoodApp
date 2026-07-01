package com.example.studentfood.presentation.viewmodel;

import android.app.Application;
import android.location.Location;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.manager.LocationManager;
import com.example.studentfood.data.repository.MenuItemRepositoryImpl;
import com.example.studentfood.data.repository.PlaceRepository;
import com.example.studentfood.data.repository.WeatherResponse;
import com.example.studentfood.domain.model.MenuItem;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.repository.MenuItemRepository;
import com.example.studentfood.domain.suggestion.SuggestionEngine;
import com.example.studentfood.domain.suggestion.SuggestionEngine.FoodProfile;
import com.example.studentfood.domain.suggestion.WeatherFoodSuggestionItem;
import com.example.studentfood.utils.WeatherMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WeatherSuggestionViewModel extends AndroidViewModel {

    private static final String TAG = "WeatherFoodSuggestionVM";

    public static final class HeaderUi {
        public final String cityDisplayName;
        public final String iconUrl;
        public final String tempLine;
        public final String humidityLine;
        public final String conditionLine;
        public final String profileLine;
        public final String weatherMain;
        public final boolean isNight;

        public HeaderUi(String cityDisplayName, String iconUrl, String tempLine,
                        String humidityLine, String conditionLine, String profileLine,
                        String weatherMain, boolean isNight) {
            this.cityDisplayName = cityDisplayName;
            this.iconUrl = iconUrl;
            this.tempLine = tempLine;
            this.humidityLine = humidityLine;
            this.conditionLine = conditionLine;
            this.profileLine = profileLine;
            this.weatherMain = weatherMain;
            this.isNight = isNight;
        }
    }

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Random random = new Random();

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);
    private final MutableLiveData<HeaderUi> header = new MutableLiveData<>();
    private final MutableLiveData<String> moodText = new MutableLiveData<>("");
    private final MutableLiveData<List<WeatherFoodSuggestionItem>> suggestions = new MutableLiveData<>();

    private WeatherResponse cachedWeather;
    private Map<String, Place> cachedPlaceMap = new HashMap<>();
    private List<MenuItem> cachedMenuItems;
    private FoodProfile cachedProfile;
    private String cachedCityLabel = "";
    private boolean isProcessing = false;
    
    private final LocationManager locationManager;
    private LocationViewModel locationViewModel;
    
    private double currentLat = 0.0;
    private double currentLng = 0.0;

    public WeatherSuggestionViewModel(@NonNull Application application) {
        super(application);
        this.locationManager = LocationManager.getInstance(application.getApplicationContext());
    }
    
    public void setLocationViewModel(LocationViewModel locationViewModel) {
        this.locationViewModel = locationViewModel;
    }

    public void loadWithData(WeatherResponse data, String cityDisplayName, double userLat, double userLng) {
        currentLat = userLat;
        currentLng = userLng;
        cachedCityLabel = cityDisplayName;
        
        loading.postValue(true);
        error.postValue(null);
        processWeatherData(data, cityDisplayName, userLat, userLng);
    }
    
    public void updateWeatherData(WeatherResponse data) {
        if (data != null && !isProcessing) {
            cachedWeather = data;
            processWeatherData(data, cachedCityLabel, currentLat, currentLng);
        }
    }

    private void processWeatherData(WeatherResponse data, String cityDisplayName, double userLat, double userLng) {
        if (data == null) {
            error.postValue("Không có dữ liệu thời tiết");
            loading.postValue(false);
            return;
        }
        
        if (isProcessing) {
            Log.d(TAG, "Already processing, skipping...");
            return;
        }
        
        isProcessing = true;
        io.execute(() -> {
            try {
                PlaceRepository placeRepo = PlaceRepository.getInstance(getApplication());
                MenuItemRepository menuItemRepo = MenuItemRepositoryImpl.getInstance(getApplication());
                
                // Sử dụng blockingGet vì đang ở background thread (Executor)
                List<MenuItem> items = menuItemRepo.getAll().blockingGet();
                List<Place> places = placeRepo.getAllPlaces(userLat, userLng);

                Map<String, Place> map = new HashMap<>();
                if (places != null) {
                    for (Place r : places) {
                        if (r != null && r.getPlaceId() != null) {
                            if (r.getLocation() != null && userLat != 0 && userLng != 0) {
                                r.getLocation().calculateDistanceFrom(userLat, userLng);
                            }
                            map.put(r.getPlaceId(), r);
                        }
                    }
                }

                cachedWeather = data;
                cachedMenuItems = items;
                cachedPlaceMap = map;
                
                String rawCity = cityDisplayName != null ? cityDisplayName : (data.name != null ? data.name : "");
                if (data.sys != null && "VN".equals(data.sys.country)) {
                    rawCity = WeatherMapper.translateCityName(rawCity);
                }
                cachedCityLabel = rawCity;

                float temp = (data.main != null) ? data.main.temp : 22f;
                float hum = (data.main != null) ? data.main.humidity : 0f;
                String mainCode = (data.weather != null && data.weather.length > 0) ? data.weather[0].main : "";
                
                cachedProfile = SuggestionEngine.classify(temp, hum, mainCode, data);

                postHeader(data, rawCity, temp, hum, cachedProfile);
                moodText.postValue(SuggestionEngine.moodMessage(cachedProfile, cachedCityLabel, random));
                suggestions.postValue(SuggestionEngine.pickSuggestions(items, map, cachedProfile, random, 12));
                        
            } catch (Exception e) {
                Log.e(TAG, "Error: " + e.getMessage());
                error.postValue("Lỗi xử lý: " + e.getMessage());
            } finally {
                loading.postValue(false);
                isProcessing = false;
            }
        });
    }

    public void shuffleSuggestions() {
        if (cachedMenuItems == null || cachedProfile == null) return;
        io.execute(() -> {
            try {
                moodText.postValue(SuggestionEngine.moodMessage(cachedProfile, cachedCityLabel, random));
                suggestions.postValue(SuggestionEngine.pickSuggestions(
                    cachedMenuItems, cachedPlaceMap, cachedProfile, random, 12));
            } catch (Exception e) {
                error.postValue("Lỗi đổi món: " + e.getMessage());
            }
        });
    }
    
    public void getCurrentLocation() {
        if (locationViewModel != null) {
            com.google.android.gms.maps.model.LatLng savedLocation = locationViewModel.getSelectedLatLng().getValue();
            if (savedLocation != null && savedLocation.latitude != 0 && savedLocation.longitude != 0) {
                currentLat = savedLocation.latitude;
                currentLng = savedLocation.longitude;
                return;
            }
        }
        
        Location cachedLocation = locationManager.getCachedLocation();
        if (cachedLocation != null) {
            currentLat = cachedLocation.getLatitude();
            currentLng = cachedLocation.getLongitude();
        }
    }

    private void postHeader(WeatherResponse data, String city, float temp, float hum, FoodProfile profile) {
        String weatherMain = (data.weather != null && data.weather.length > 0) ? data.weather[0].main : "Clear";
        String icon = (data.weather != null && data.weather.length > 0) ? data.weather[0].icon : "02d";
        boolean isNight = icon != null && icon.contains("n");

        String iconUrl = "https://openweathermap.org/img/wn/" + icon + "@2x.png";
        String desc = (data.weather != null && data.weather.length > 0) ? data.weather[0].description : "";
        if (desc != null && !desc.isEmpty()) {
            desc = desc.substring(0, 1).toUpperCase() + desc.substring(1);
        }
        String tempLine = Math.round(temp) + "°C";
        String humLine = SuggestionEngine.formatHumidity(hum);
        String profileLine = "Gợi ý theo: " + SuggestionEngine.profileLabel(profile);

        HeaderUi h = new HeaderUi(city, iconUrl, tempLine, humLine, desc, profileLine, weatherMain, isNight);
        header.postValue(h);
    }

    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<HeaderUi> getHeader() { return header; }
    public LiveData<String> getMoodText() { return moodText; }
    public LiveData<List<WeatherFoodSuggestionItem>> getSuggestions() { return suggestions; }

    @Override
    protected void onCleared() {
        super.onCleared();
        io.shutdown();
    }
}
