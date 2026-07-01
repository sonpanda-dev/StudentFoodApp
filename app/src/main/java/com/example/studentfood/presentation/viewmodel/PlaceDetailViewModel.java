package com.example.studentfood.presentation.viewmodel;

import android.app.Application;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.repository.FavoriteRepositoryImpl;
import com.example.studentfood.data.repository.PlaceDetailRepositoryImpl;
import com.example.studentfood.data.repository.UserEventsRepositoryImpl;
import com.example.studentfood.domain.model.MenuItem;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.domain.usecase.CheckFavoriteUseCase;
import com.example.studentfood.domain.usecase.GetMenuUseCase;
import com.example.studentfood.domain.usecase.GetOsmDataUseCase;
import com.example.studentfood.domain.usecase.GetPlaceDetailUseCase;
import com.example.studentfood.domain.usecase.GetRatingStatsUseCase;
import com.example.studentfood.domain.usecase.ToggleFavoriteUseCase;
import com.example.studentfood.domain.usecase.TrackActionUseCase;
import com.example.studentfood.utils.AppConstants;
import com.example.studentfood.utils.OSMMapper;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class PlaceDetailViewModel extends AndroidViewModel {

    private final GetPlaceDetailUseCase getPlaceDetailUseCase;
    private final GetMenuUseCase getMenuUseCase;
    private final GetRatingStatsUseCase getRatingStatsUseCase;
    private final CheckFavoriteUseCase checkFavoriteUseCase;
    private final ToggleFavoriteUseCase toggleFavoriteUseCase;
    private final TrackActionUseCase trackActionUseCase;
    private final GetOsmDataUseCase getOsmDataUseCase;

    private final MutableLiveData<Place> placeState = new MutableLiveData<>();
    private final MutableLiveData<Map<String, List<MenuItem>>> menuGrouped = new MutableLiveData<>();
    private final MutableLiveData<RatingStats> ratingStats = new MutableLiveData<>();
    private final MutableLiveData<Boolean> favorite = new MutableLiveData<>();
    private final MutableLiveData<OSMMapper.OSMData> osmData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    private final CompositeDisposable disposables = new CompositeDisposable();

    public PlaceDetailViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        com.example.studentfood.domain.repository.PlaceDetailRepository detailRepo = new PlaceDetailRepositoryImpl(application);
        com.example.studentfood.domain.repository.FavoriteRepository favoriteRepo = new FavoriteRepositoryImpl(db.favoriteDao());
        com.example.studentfood.domain.repository.UserEventsRepository eventRepo = new UserEventsRepositoryImpl(db);

        this.getPlaceDetailUseCase = new GetPlaceDetailUseCase(detailRepo);
        this.getMenuUseCase = new GetMenuUseCase(detailRepo);
        this.getRatingStatsUseCase = new GetRatingStatsUseCase(detailRepo);
        this.checkFavoriteUseCase = new CheckFavoriteUseCase(favoriteRepo);
        this.toggleFavoriteUseCase = new ToggleFavoriteUseCase(favoriteRepo);
        this.trackActionUseCase = new TrackActionUseCase(eventRepo);
        this.getOsmDataUseCase = new GetOsmDataUseCase(detailRepo);
    }

    public void initFromIntent(Intent intent) {
        String dataType = intent.getStringExtra(AppConstants.DATA_TYPE);
        String placeId = intent.getStringExtra(AppConstants.EXTRA_PLACE_ID);
        double userLat = intent.getDoubleExtra(AppConstants.EXTRA_USER_LAT, 0);
        double userLng = intent.getDoubleExtra(AppConstants.EXTRA_USER_LNG, 0);

        if (AppConstants.TYPE_OSM_PLACE.equals(dataType)) {
            Place place = intent.getParcelableExtra(AppConstants.EXTRA_PLACE);
            if (place != null) {
                if (userLat != 0 && userLng != 0) place.calculateDistance(userLat, userLng);
                placeState.setValue(place);
                loadPlaceData(place.getId(), place.getType());
            } else if (placeId != null) {
                fetchPlaceDetail(placeId, userLat, userLng);
            }
        } else if (AppConstants.TYPE_RESTAURANT.equals(dataType)) {
            if (placeId != null) {
                fetchPlaceDetail(placeId, userLat, userLng);
            }
        }
    }

    private void fetchPlaceDetail(String placeId, double userLat, double userLng) {
        isLoading.setValue(true);
        disposables.add(getPlaceDetailUseCase.execute(placeId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(place -> {
                    if (userLat != 0 && userLng != 0) place.calculateDistance(userLat, userLng);
                    placeState.setValue(place);
                    loadPlaceData(placeId, place.getType());
                    isLoading.setValue(false);
                }, e -> {
                    error.setValue("Lỗi khi tải chi tiết: " + e.getMessage());
                    isLoading.setValue(false);
                }));
    }

    private void loadPlaceData(String placeId, Place.PlaceType type) {
        loadMenu(placeId, type);
        loadRatingStats(placeId);
        loadOsmData(placeId);
        
        User user = UserManager.getUser(getApplication());
        if (user != null) {
            checkFavorite(user.getUserId(), placeId);
            trackView(user.getUserId(), placeId);
        }
    }

    public void loadMenu(String placeId, Place.PlaceType type) {
        disposables.add(getMenuUseCase.execute(placeId, type)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(menuGrouped::setValue, e -> error.setValue("Lỗi tải thực đơn")));
    }

    public void loadRatingStats(String placeId) {
        disposables.add(getRatingStatsUseCase.execute(placeId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(stats -> {
                    float avg = stats.length > 0 ? stats[0] : 0f;
                    int count = stats.length > 1 ? (int) stats[1] : 0;
                    ratingStats.setValue(new RatingStats(avg, count));
                }, e -> {}));
    }

    public void loadOsmData(String placeId) {
        disposables.add(getOsmDataUseCase.execute(placeId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(osmData::setValue, e -> {}));
    }

    public void checkFavorite(String userId, String placeId) {
        disposables.add(checkFavoriteUseCase.execute(userId, placeId, "PLACE")
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(favorite::setValue, e -> {}));
    }

    public void toggleFavorite(String userId, String placeId) {
        disposables.add(toggleFavoriteUseCase.execute(userId, placeId, "PLACE")
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(favorite::setValue, e -> error.setValue("Lỗi khi cập nhật yêu thích")));
    }

    public void trackView(String userId, String placeId) {
        disposables.add(trackActionUseCase.execute(userId, placeId, 1)
                .subscribeOn(Schedulers.io())
                .subscribe(() -> {}, e -> {}));
    }

    public LiveData<Place> getPlaceState() { return placeState; }
    public LiveData<Map<String, List<MenuItem>>> getMenuGrouped() { return menuGrouped; }
    public LiveData<RatingStats> getRatingStats() { return ratingStats; }
    public LiveData<Boolean> getFavorite() { return favorite; }
    public LiveData<OSMMapper.OSMData> getOsmData() { return osmData; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getError() { return error; }

    @Override
    protected void onCleared() {
        super.onCleared();
        disposables.clear();
    }

    public static final class RatingStats {
        public final float average;
        public final int count;
        public RatingStats(float average, int count) {
            this.average = average;
            this.count = count;
        }
    }
}
