package com.example.studentfood.presentation.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.data.repository.FavoriteRepository;
import com.example.studentfood.data.repository.PlaceRepository;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.model.Favorite;
import com.example.studentfood.domain.model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

/**
 * ViewModel for managing favorite places.
 */
public class FavoritePlaceViewModel extends AndroidViewModel {

    private static final String TAG = "FavoritePlaceViewModel";

    private final FavoriteRepository favoriteRepository;
    private final PlaceRepository placeRepository;
    private final MutableLiveData<List<Place>> favoritesLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessageLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> successMessageLiveData = new MutableLiveData<>();
    
    private final CompositeDisposable disposables = new CompositeDisposable();

    public FavoritePlaceViewModel(@NonNull Application application) {
        super(application);
        favoriteRepository = new FavoriteRepository(application);
        placeRepository = new PlaceRepository(AppDatabase.getInstance(application).placeDao());
    }

    public void loadUserFavorites() {
        isLoadingLiveData.setValue(true);
        User user = UserManager.getUser(getApplication());
        if (user == null) {
            errorMessageLiveData.setValue("Bạn cần đăng nhập để xem địa điểm yêu thích");
            favoritesLiveData.setValue(new ArrayList<>());
            isLoadingLiveData.setValue(false);
            return;
        }

        favoriteRepository.getFavoritesByUser(user.getUserId(), favorites -> {
            if (favorites == null || favorites.isEmpty()) {
                favoritesLiveData.setValue(new ArrayList<>());
                isLoadingLiveData.setValue(false);
                return;
            }

            List<Place> places = new ArrayList<>();
            AtomicInteger remaining = new AtomicInteger(favorites.size());

            for (Favorite fav : favorites) {
                disposables.add(placeRepository.getById(fav.getTargetId())
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                place -> {
                                    places.add(place);
                                    if (remaining.decrementAndGet() == 0) {
                                        favoritesLiveData.setValue(places);
                                        isLoadingLiveData.setValue(false);
                                    }
                                },
                                throwable -> {
                                    Log.e(TAG, "Error loading place: " + fav.getTargetId(), throwable);
                                    if (remaining.decrementAndGet() == 0) {
                                        favoritesLiveData.setValue(places);
                                        isLoadingLiveData.setValue(false);
                                    }
                                }
                        ));
            }
        });
    }

    public void refreshFavorites() {
        loadUserFavorites();
    }

    public void removeFavorite(String placeId) {
        User user = UserManager.getUser(getApplication());
        if (user == null) return;

        favoriteRepository.deleteToggle(user.getUserId(), placeId, "PLACE");
        successMessageLiveData.setValue("Đã xóa địa điểm yêu thích");
        loadUserFavorites();
    }

    public void addFavorite(String placeId) {
        User user = UserManager.getUser(getApplication());
        if (user == null) return;

        Favorite favorite = new Favorite();
        favorite.setFavoriteId(user.getUserId() + "_" + placeId + "_PLACE");
        favorite.setUserId(user.getUserId());
        favorite.setTargetId(placeId);
        favorite.setTargetType(Favorite.TargetType.PLACE);
        
        favoriteRepository.insert(favorite);
        successMessageLiveData.setValue("Đã thêm địa điểm yêu thích");
        loadUserFavorites();
    }

    public void loadFavoritesByType(String type) {
        isLoadingLiveData.setValue(true);
        User user = UserManager.getUser(getApplication());
        if (user == null) {
            errorMessageLiveData.setValue("Bạn cần đăng nhập để xem địa điểm yêu thích");
            favoritesLiveData.setValue(new ArrayList<>());
            isLoadingLiveData.setValue(false);
            return;
        }

        String targetType = "PLACE"; // All favorites here are places for now
        favoriteRepository.getFavoritesByType(user.getUserId(), targetType, favorites -> {
            if (favorites == null || favorites.isEmpty()) {
                favoritesLiveData.setValue(new ArrayList<>());
                isLoadingLiveData.setValue(false);
                return;
            }

            List<Place> places = new ArrayList<>();
            AtomicInteger remaining = new AtomicInteger(favorites.size());

            for (Favorite fav : favorites) {
                disposables.add(placeRepository.getById(fav.getTargetId())
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                place -> {
                                    if (matchesType(place, type)) {
                                        places.add(place);
                                    }
                                    if (remaining.decrementAndGet() == 0) {
                                        favoritesLiveData.setValue(places);
                                        isLoadingLiveData.setValue(false);
                                    }
                                },
                                throwable -> {
                                    if (remaining.decrementAndGet() == 0) {
                                        favoritesLiveData.setValue(places);
                                        isLoadingLiveData.setValue(false);
                                    }
                                }
                        ));
            }
        });
    }

    public void searchFavorites(String query) {
        List<Place> currentFavorites = favoritesLiveData.getValue();
        if (currentFavorites == null || query == null || query.trim().isEmpty()) {
            loadUserFavorites();
            return;
        }

        String searchQuery = query.toLowerCase().trim();
        List<Place> filtered = new ArrayList<>();
        for (Place place : currentFavorites) {
            String name = safeLower(place.getName());
            String address = safeLower(place.getAddress());
            if (name.contains(searchQuery) || address.contains(searchQuery)) {
                filtered.add(place);
            }
        }
        favoritesLiveData.setValue(filtered);
    }

    public void sortFavorites(String sortBy) {
        List<Place> currentFavorites = favoritesLiveData.getValue();
        if (currentFavorites == null) return;

        List<Place> sorted = new ArrayList<>(currentFavorites);
        switch (sortBy) {
            case "rating":
                Collections.sort(sorted, (p1, p2) -> Float.compare(p2.getRating(), p1.getRating()));
                break;
            case "address":
                Collections.sort(sorted, Comparator.comparing(p -> safeLower(p.getAddress())));
                break;
            case "name":
            default:
                Collections.sort(sorted, Comparator.comparing(p -> safeLower(p.getName())));
                break;
        }
        favoritesLiveData.setValue(sorted);
    }

    public boolean isPlaceFavorited(String placeId) {
        User user = UserManager.getUser(getApplication());
        if (user == null) return false;
        // This is a synchronous check which might be problematic on main thread, 
        // but keeping it for now if FavoriteRepository supports it.
        return favoriteRepository.isFavoritedSync(user.getUserId(), placeId, "PLACE");
    }

    public LiveData<List<Place>> getFavoritesLiveData() { return favoritesLiveData; }
    public LiveData<Boolean> getIsLoadingLiveData() { return isLoadingLiveData; }
    public LiveData<String> getErrorMessageLiveData() { return errorMessageLiveData; }
    public LiveData<String> getSuccessMessageLiveData() { return successMessageLiveData; }

    public void clearErrorMessage() { errorMessageLiveData.setValue(null); }
    public void clearSuccessMessage() { successMessageLiveData.setValue(null); }

    public int getFavoritesCount() {
        List<Place> favorites = favoritesLiveData.getValue();
        return favorites != null ? favorites.size() : 0;
    }

    private boolean matchesType(Place place, String type) {
        if (type == null || type.trim().isEmpty() || "all".equals(type)) return true;
        
        Place.PlaceType placeType = place.getType();
        if (placeType == null) return "restaurant".equals(type);

        switch (type) {
            case "restaurant": return placeType == Place.PlaceType.RESTAURANT;
            case "market": return placeType == Place.PlaceType.MARKET;
            case "supermarket": return placeType == Place.PlaceType.SUPERMARKET;
            case "convenience": return placeType == Place.PlaceType.CONVENIENCE;
            case "cafe": return placeType == Place.PlaceType.CAFE;
            case "vending": return placeType == Place.PlaceType.VENDING;
            case "fast_food": return placeType == Place.PlaceType.FAST_FOOD;
            default: return true;
        }
    }

    private String safeLower(String value) {
        return value == null ? "" : value.toLowerCase().trim();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        disposables.clear();
    }
}
