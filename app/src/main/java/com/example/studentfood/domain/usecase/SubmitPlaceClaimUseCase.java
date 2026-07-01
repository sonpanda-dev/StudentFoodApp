package com.example.studentfood.domain.usecase;

import com.example.studentfood.data.repository.PlaceClaimRepository;
import com.example.studentfood.domain.model.PlaceClaim;

import io.reactivex.rxjava3.core.Single;

public class SubmitPlaceClaimUseCase {
    private final PlaceClaimRepository placeClaimRepository;

    public SubmitPlaceClaimUseCase(PlaceClaimRepository placeClaimRepository) {
        this.placeClaimRepository = placeClaimRepository;
    }

    public Single<Long> execute(PlaceClaim claim) {
        return Single.fromCallable(() -> {
            // Delete old claims of this user if any
            placeClaimRepository.deleteOldClaimsByOwner(claim.getOwnerId());
            // Insert new claim
            return placeClaimRepository.insert(claim);
        });
    }
}
