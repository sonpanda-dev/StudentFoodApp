package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.repository.PlaceDetailRepository;
import com.example.studentfood.utils.OSMMapper;
import io.reactivex.rxjava3.core.Single;

public class GetOsmDataUseCase {
    private final PlaceDetailRepository repository;

    public GetOsmDataUseCase(PlaceDetailRepository repository) {
        this.repository = repository;
    }

    public Single<OSMMapper.OSMData> execute(String placeId) {
        return repository.getOsmData(placeId);
    }
}
