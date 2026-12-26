package com.example.studentfood.domain.repository.place;

import com.example.studentfood.domain.model.place.MenuItem;
import com.example.studentfood.domain.model.place.Place;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;

public interface PlaceDetailRepository {

    /**
     * Lấy thông tin chi tiết đầy đủ của một địa điểm theo ID.
     */
    Single<Place> getPlaceDetail(String placeId);

    /**
     * Lấy danh sách thực đơn của quán được nhóm theo từng danh mục (Category).
     */
    Single<Map<String, List<MenuItem>>> getMenuGrouped(String placeId, Place.PlaceType type);

    /**
     * Lấy thống kê đánh giá của quán: [0] = điểm sao trung bình, [1] = tổng số lượt đánh giá.
     */
    Single<float[]> getRatingStats(String placeId);
}