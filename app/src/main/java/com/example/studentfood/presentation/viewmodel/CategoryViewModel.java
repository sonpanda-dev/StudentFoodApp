package com.example.studentfood.presentation.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.repository.PlaceRepository;
import com.example.studentfood.domain.model.CategoryFilter;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.usecase.GetCategoryPlacesUseCase;
import com.example.studentfood.presentation.state.CategoryUiState;
import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CategoryViewModel extends AndroidViewModel {

    private final GetCategoryPlacesUseCase getCategoryPlacesUseCase;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final MutableLiveData<CategoryUiState> uiState = new MutableLiveData<>();
    private final List<Place> originalPlaces = new ArrayList<>();

    private String categoryId;
    private String categoryName;
    private String searchQuery;
    private CategoryFilter currentFilter = new CategoryFilter();
    private LatLng userLatLng;

    public CategoryViewModel(@NonNull Application application) {
        super(application);
        PlaceRepository placeRepository = new PlaceRepository(
                AppDatabase.getInstance(application).placeDao()
        );
        getCategoryPlacesUseCase = new GetCategoryPlacesUseCase(placeRepository);
    }

    public LiveData<CategoryUiState> getUiState() {
        return uiState;
    }

    public void init(String categoryId, String categoryName, String searchQuery) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.searchQuery = searchQuery;
        loadPlaces();
    }

    private void loadPlaces() {
        uiState.setValue(CategoryUiState.loading(categoryName, searchQuery, currentFilter));

        executorService.execute(() -> {
            try {
                List<Place> places = getCategoryPlacesUseCase.execute(categoryId, searchQuery).blockingGet();
                originalPlaces.clear();
                originalPlaces.addAll(places);
                applyLogicAndPost();
            } catch (Exception e) {
                uiState.postValue(CategoryUiState.error(e.getMessage(), categoryName, searchQuery, currentFilter));
            }
        });
    }

    public void updateLocation(LatLng latLng) {
        this.userLatLng = latLng;
        executorService.execute(this::applyLogicAndPost);
    }

    public void updateFilters(CategoryFilter filter) {
        this.currentFilter = filter;
        executorService.execute(this::applyLogicAndPost);
    }

    private void applyLogicAndPost() {
        List<Place> filtered = new ArrayList<>();
        double lat = userLatLng != null ? userLatLng.latitude : 0;
        double lng = userLatLng != null ? userLatLng.longitude : 0;

        for (Place place : originalPlaces) {
            place.calculateDistance(lat, lng);
            if (isValid(place)) {
                filtered.add(place);
            }
        }

        sort(filtered);

        uiState.postValue(CategoryUiState.success(filtered, categoryName, searchQuery, currentFilter));
    }

    private boolean isValid(Place place) {
        if (currentFilter.getMinRating() > 0 && place.getRating() < currentFilter.getMinRating()) return false;
        if (currentFilter.isPartner() && !place.isPartner()) return false;
        if (currentFilter.isOpenOnly() && !place.isCurrentlyOpen()) return false;
        if (currentFilter.isWifiOnly() && !containsTag(place, "wifi") && !containsTag(place, "internet_access")) return false;
        if (currentFilter.isParkingOnly() && !containsTag(place, "parking")) return false;
        if (currentFilter.isDeliveryOnly() && !containsTag(place, "delivery")) return false;
        if (currentFilter.isNightFoodOnly() && !isNightFood(place)) return false;
        if (currentFilter.isStudentFavOnly() && place.getRating() < 3.5f) return false;
        
        // Filter by price
        if (place.getMinPrice() > currentFilter.getMaxPrice() || place.getMaxPrice() < currentFilter.getMinPrice()) return false;

        return true;
    }

    private boolean containsTag(Place place, String keyword) {
        String tags = place.getOsmTagsJson();
        return tags != null && tags.toLowerCase().contains(keyword.toLowerCase());
    }

    private boolean isNightFood(Place place) {
        long closeTime = place.getCloseTimeMillis();
        return closeTime == 0 || closeTime >= 23 * 60 * 60 * 1000L || closeTime <= 6 * 60 * 60 * 1000L;
    }

    private void sort(List<Place> places) {
        switch (currentFilter.getSortMode()) {
            case 1:
                Collections.sort(places, (a, b) -> Float.compare(b.getRating(), a.getRating()));
                break;
            case 2:
                Collections.sort(places, (a, b) -> Integer.compare(b.getTotalReviews(), a.getTotalReviews()));
                break;
            case 3:
                Collections.sort(places, (a, b) -> Double.compare(a.getDistance(), b.getDistance()));
                break;
            case 4:
                Collections.sort(places, (a, b) -> Float.compare(b.getRating(), a.getRating()));
                break;
            default:
                Collections.sort(places, (a, b) -> {
                    double scoreA = a.getRating() * Math.log10(a.getTotalReviews() + 5);
                    double scoreB = b.getRating() * Math.log10(b.getTotalReviews() + 5);
                    return Double.compare(scoreB, scoreA);
                });
                break;
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}
