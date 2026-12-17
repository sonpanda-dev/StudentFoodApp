package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.remote.api.PlaceHighlightApiService;
import com.example.studentfood.domain.model.place.PlaceHighlight;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class PlaceHighlightRemoteDataSource {

    private final PlaceHighlightApiService apiService;

    @Inject
    public PlaceHighlightRemoteDataSource(PlaceHighlightApiService apiService) {
        this.apiService = apiService;
    }

    public Single<List<PlaceHighlight>> getHighlights(String placeId) {
        return apiService.getHighlights(placeId)
                .map(res -> {
                    if (res == null || !res.isSuccess() || res.getData() == null) {
                        return Collections.<PlaceHighlight>emptyList();
                    }
                    List<PlaceHighlight> list = new ArrayList<>();
                    for (Map<String, Object> map : res.getData()) {
                        PlaceHighlight h = mapToModel(map);
                        if (h != null) {
                            list.add(h);
                        }
                    }
                    return list;
                });
    }

    public Single<String> createHighlight(PlaceHighlight highlight) {
        Map<String, Object> req = new HashMap<>();
        req.put("title", highlight.title);
        req.put("content", highlight.content);
        req.put("coverImageUrl", highlight.coverImageUrl);

        return apiService.createHighlight(highlight.placeId, req)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        Object idObj = res.getData().get("id");
                        return idObj != null ? String.valueOf(idObj) : "";
                    }
                    throw new RuntimeException("Tạo tin nổi bật thất bại");
                });
    }

    public Completable updateHighlight(PlaceHighlight highlight) {
        Map<String, Object> req = new HashMap<>();
        req.put("title", highlight.title);
        req.put("content", highlight.content);
        req.put("coverImageUrl", highlight.coverImageUrl);

        return apiService.updateHighlight(highlight.id, req).ignoreElement();
    }

    public Completable deleteHighlight(String id) {
        return apiService.deleteHighlight(id);
    }

    private PlaceHighlight mapToModel(Map<String, Object> map) {
        if (map == null) return null;
        PlaceHighlight h = new PlaceHighlight();
        if (map.get("id") != null) h.id = String.valueOf(map.get("id"));
        if (map.get("placeId") != null) h.placeId = String.valueOf(map.get("placeId"));
        if (map.get("title") != null) h.title = String.valueOf(map.get("title"));
        if (map.get("content") != null) h.content = String.valueOf(map.get("content"));
        if (map.get("coverImageUrl") != null) h.coverImageUrl = String.valueOf(map.get("coverImageUrl"));
        if (map.get("createdAt") != null) {
            h.createdAt = parseTimestamp(map.get("createdAt"));
        }
        if (map.get("updatedAt") != null) {
            h.updatedAt = parseTimestamp(map.get("updatedAt"));
        }
        return h;
    }

    private long parseTimestamp(Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        String str = String.valueOf(value);
        try {
            return Double.valueOf(str).longValue();
        } catch (Exception ignored) {}
        try {
            return java.time.Instant.parse(str).toEpochMilli();
        } catch (Exception ignored) {}
        return System.currentTimeMillis();
    }
}
