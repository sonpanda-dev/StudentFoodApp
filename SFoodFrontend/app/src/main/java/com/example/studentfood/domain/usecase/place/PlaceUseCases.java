package com.example.studentfood.domain.usecase.place;

import com.example.studentfood.domain.model.common.Favorite;
import com.example.studentfood.domain.model.place.Category;
import com.example.studentfood.domain.model.place.Place;
import com.example.studentfood.domain.model.place.PlaceClaim;
import com.example.studentfood.domain.model.place.PlaceReport;
import com.example.studentfood.domain.model.place.PlaceSuggestion;
import com.example.studentfood.domain.model.place.Promotion;
import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.repository.common.CategoryRepository;
import com.example.studentfood.domain.repository.common.FavoriteRepository;
import com.example.studentfood.domain.repository.common.PromotionRepository;
import com.example.studentfood.domain.repository.place.PlaceClaimRepository;
import com.example.studentfood.domain.repository.place.PlaceDetailRepository;
import com.example.studentfood.domain.repository.place.PlaceReportRepository;
import com.example.studentfood.domain.repository.place.PlaceRepository;
import com.example.studentfood.domain.repository.place.PlaceSuggestionRepository;
import com.example.studentfood.domain.repository.user.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

/**
 * Tập hợp các UseCase liên quan đến địa điểm, yêu thích, khuyến mãi và kiểm duyệt địa điểm.
 */
@Singleton
public class PlaceUseCases {

    private final PlaceRepository placeRepository;
    private final PlaceDetailRepository placeDetailRepository;
    private final CategoryRepository categoryRepository;
    private final FavoriteRepository favoriteRepository;
    private final PromotionRepository promotionRepository;
    private final PlaceClaimRepository placeClaimRepository;
    private final PlaceReportRepository placeReportRepository;
    private final PlaceSuggestionRepository placeSuggestionRepository;
    private final UserRepository userRepository;

    @Inject
    public PlaceUseCases(
            PlaceRepository placeRepository,
            PlaceDetailRepository placeDetailRepository,
            CategoryRepository categoryRepository,
            FavoriteRepository favoriteRepository,
            PromotionRepository promotionRepository,
            PlaceClaimRepository placeClaimRepository,
            PlaceReportRepository placeReportRepository,
            PlaceSuggestionRepository placeSuggestionRepository,
            UserRepository userRepository
    ) {
        this.placeRepository = placeRepository;
        this.placeDetailRepository = placeDetailRepository;
        this.categoryRepository = categoryRepository;
        this.favoriteRepository = favoriteRepository;
        this.promotionRepository = promotionRepository;
        this.placeClaimRepository = placeClaimRepository;
        this.placeReportRepository = placeReportRepository;
        this.placeSuggestionRepository = placeSuggestionRepository;
        this.userRepository = userRepository;
    }

    public Observable<List<Place>> getNearbyPlaces(double lat, double lng, int radiusMeters, boolean forceRefresh) {
        return placeRepository.getPlacesObservable(lat, lng, radiusMeters, forceRefresh);
    }

    public Single<Place> getPlaceById(String placeId) {
        return placeRepository.getById(placeId);
    }

    public Single<Place> getPlaceDetail(String placeId) {
        return placeDetailRepository.getPlaceDetail(placeId);
    }

    public Completable savePlace(Place place) {
        return placeRepository.savePlace(place);
    }

    public Single<float[]> getRatingStats(String placeId) {
        return placeDetailRepository.getRatingStats(placeId);
    }

    public Single<List<Category>> getActiveCategories() {
        return categoryRepository.getActive();
    }

    public Single<List<Favorite>> getFavorites(String userId) {
        return favoriteRepository.getFavoritesByUserId(userId);
    }

    public Single<Boolean> isFavorited(String userId, String targetId, String targetType) {
        return favoriteRepository.isFavorited(userId, targetId, targetType);
    }

    public Single<Boolean> toggleFavorite(String userId, String targetId, String targetType) {
        return favoriteRepository.toggleFavorite(userId, targetId, targetType);
    }

    public Single<Promotion> createPromotion(String placeId, Promotion promotion) {
        return promotionRepository.createPromotionRemote(placeId, promotion);
    }

    public Single<Boolean> isDuplicatePromoCode(String placeId, String code) {
        return promotionRepository.checkPromoCodeAvailable(placeId, code)
                .map(available -> !available);
    }

    public Single<List<PlaceClaim>> getOwnerClaims(String ownerId) {
        if (ownerId == null || ownerId.trim().isEmpty()) {
            return Single.just(new ArrayList<>());
        }
        return placeClaimRepository.getByOwnerId(ownerId);
    }

    public Single<Boolean> submitPlaceClaim(PlaceClaim claim, Place place, User user) {
        if (claim == null || place == null || user == null) {
            return Single.error(new IllegalArgumentException("Dữ liệu claim không hợp lệ"));
        }

        return userRepository.insert(user)
                .onErrorComplete()
                .andThen(placeRepository.savePlace(place))
                .andThen(placeClaimRepository.submitClaim(claim))
                .toSingleDefault(true)
                .onErrorReturnItem(false);
    }

    public Single<Boolean> submitPlaceReport(PlaceReport report) {
        if (report == null) {
            return Single.error(new IllegalArgumentException("Report cannot be null"));
        }
        if (report.placeId == null || report.placeId.isEmpty()) {
            return Single.error(new IllegalArgumentException("Place ID is required"));
        }
        if (report.reportedBy == null || report.reportedBy.isEmpty()) {
            return Single.error(new IllegalArgumentException("User ID is required"));
        }
        if (report.reportType == null) {
            return Single.error(new IllegalArgumentException("Report type is required"));
        }
        if (report.description == null || report.description.isEmpty()) {
            return Single.error(new IllegalArgumentException("Description is required"));
        }

        if (report.status == null) {
            report.status = PlaceReport.Status.PENDING;
        }
        if (report.createdAt == 0) {
            report.createdAt = System.currentTimeMillis();
        }
        report.updatedAt = System.currentTimeMillis();

        return placeReportRepository.submitReport(report).toSingleDefault(true);
    }

    public Single<Boolean> submitPlaceSuggestion(PlaceSuggestion suggestion) {
        if (suggestion == null) {
            return Single.error(new IllegalArgumentException("Place suggestion cannot be null"));
        }

        if (suggestion.suggestionId <= 0) {
            long id = UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE;
            suggestion.suggestionId = id == 0 ? 1 : id;
        }

        suggestion.status = PlaceSuggestion.SuggestionStatus.PENDING;
        suggestion.createdAt = System.currentTimeMillis();
        suggestion.updatedAt = System.currentTimeMillis();

        return placeSuggestionRepository.insert(suggestion)
                .toSingleDefault(true);
    }
}
