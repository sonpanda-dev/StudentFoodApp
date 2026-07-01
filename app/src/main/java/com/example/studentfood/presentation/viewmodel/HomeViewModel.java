package com.example.studentfood.presentation.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.repository.WeatherProvider;
import com.example.studentfood.data.repository.WeatherResponse;
import com.example.studentfood.data.repository.PlaceRepository;
import com.example.studentfood.data.repository.OverpassPlacesRepository;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.domain.model.Category;
import com.example.studentfood.domain.model.Place;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class HomeViewModel extends AndroidViewModel {

    private static final String TAG = "HOME_VM";

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final CompositeDisposable disposables = new CompositeDisposable();

    private final MutableLiveData<WeatherResponse> weatherLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Category>> categoriesLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Place>> topRestaurantsLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Place>> nearRestaurantsLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Place>> allRestaurantsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private final WeatherProvider weatherProvider = WeatherProvider.getInstance();
    private final PlaceRepository placeRepository;
    private final OverpassPlacesRepository overpassRepository;

    private double lastLat = 0;
    private double lastLng = 0;
    private long lastRestaurantUpdateTime = 0;
    private static final long RESTAURANT_CACHE_DURATION_MS = 5 * 60 * 1000;
    private static final double RESTAURANT_MAX_DISTANCE_METERS = 100.0;

    public HomeViewModel(@NonNull Application application) {
        super(application);

        placeRepository = new PlaceRepository(AppDatabase.getInstance(application).placeDao());
        overpassRepository = OverpassPlacesRepository.getInstance(application);

        weatherProvider.getWeatherData().observeForever(weatherResponse -> {
            if (weatherResponse != null) {
                weatherLiveData.postValue(weatherResponse);
            }
        });
        
        weatherProvider.getIsLoading().observeForever(isLoading::postValue);
        
        weatherProvider.getErrorMessage().observeForever(error -> {
            if (error != null && !error.isEmpty()) {
                errorMessage.postValue(error);
            }
        });

        loadCategories();
    }

    public void loadCategories() {
        // Categories loading logic would go here, assuming PlaceRepository or a CategoryRepository handles it.
        // For now, focusing on fixing the Restaurant references.
    }

    public void loadHomeDataWithLocation(double lat, double lng) {
        loadHomeDataWithLocation(lat, lng, false);
    }
    
    public void loadHomeDataWithLocation(double lat, double lng, boolean force) {
        if (!force && shouldUseRestaurantCache(lat, lng)) {
            return;
        }

        lastLat = lat;
        lastLng = lng;
        lastRestaurantUpdateTime = System.currentTimeMillis();
        isLoading.postValue(true);

        getWeatherByLocation(lat, lng);

        // 1. Load from local database (Fast)
        disposables.add(placeRepository.getActive()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        places -> {
                            allRestaurantsLiveData.setValue(places);
                            // Simple logic for top/near from local for now
                            topRestaurantsLiveData.setValue(places.size() > 10 ? places.subList(0, 10) : places);
                            nearRestaurantsLiveData.setValue(places);
                            isLoading.postValue(false);
                            
                            // 2. Load from Overpass (Real-time data)
                            loadFromOverpass(lat, lng);
                        },
                        throwable -> {
                            Log.e(TAG, "Error loading local places", throwable);
                            isLoading.postValue(false);
                            loadFromOverpass(lat, lng);
                        }
                ));
    }

    private void loadFromOverpass(double lat, double lng) {
        overpassRepository.getUnifiedPois(lat, lng, 2000, false, new OverpassPlacesRepository.PlacesCallback<Place>() {
            @Override
            public void onSuccess(List<Place> items) {
                nearRestaurantsLiveData.postValue(items);
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Overpass error: " + errorMessage);
            }
        });
    }

    public void loadDefaultHomeData() {
        loadHomeDataWithLocation(21.005, 105.843);
    }

    public void refreshData() {
        double lat = lastLat != 0 ? lastLat : 21.005;
        double lng = lastLng != 0 ? lastLng : 105.843;
        loadHomeDataWithLocation(lat, lng, true);
    }

    public void getWeatherByLocation(double lat, double lon) {
        weatherProvider.getWeatherByLocation(lat, lon);
    }

    public LiveData<WeatherResponse> getWeatherLiveData() { return weatherLiveData; }
    public LiveData<List<Category>> getCategoriesLiveData() { return categoriesLiveData; }
    public LiveData<List<Place>> getTopRestaurantsLiveData() { return topRestaurantsLiveData; }
    public LiveData<List<Place>> getNearbyRestaurantsLiveData() { return nearRestaurantsLiveData; }
    public LiveData<List<Place>> getAllRestaurantsLiveData() { return allRestaurantsLiveData; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    private boolean shouldUseRestaurantCache(double lat, double lng) {
        if (allRestaurantsLiveData.getValue() == null || allRestaurantsLiveData.getValue().isEmpty()) {
            return false;
        }
        
        long currentTime = System.currentTimeMillis();
        boolean timeExpired = (currentTime - lastRestaurantUpdateTime) > RESTAURANT_CACHE_DURATION_MS;
        
        double distance = calculateDistance(lat, lng, lastLat, lastLng);
        boolean tooFar = distance > RESTAURANT_MAX_DISTANCE_METERS;
        
        return !timeExpired && !tooFar;
    }
    
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; 
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c * 1000; 
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        disposables.clear();
        executorService.shutdown();
    }
}
