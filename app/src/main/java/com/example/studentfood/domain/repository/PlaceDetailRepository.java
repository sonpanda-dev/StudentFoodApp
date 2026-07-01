package com.example.studentfood.domain.repository;

import com.example.studentfood.domain.model.MenuItem;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.utils.OSMMapper;

import java.util.List;
import java.util.Map;
import io.reactivex.rxjava3.core.Single;

public interface PlaceDetailRepository {
    Single<Place> getPlaceDetail(String placeId);
    Single<Map<String, List<MenuItem>>> getMenuGrouped(String placeId, Place.PlaceType type);
    Single<float[]> getRatingStats(String placeId);
    Single<OSMMapper.OSMData> getOsmData(String placeId);
}
