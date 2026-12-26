package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.entity.PlaceHighlight;
import com.pandafood.entity.Restaurant;
import com.pandafood.repository.PlaceHighlightRepository;
import com.pandafood.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlaceHighlightService {

    private final PlaceHighlightRepository highlightRepository;
    private final RestaurantRepository restaurantRepository;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getHighlights(String placeId) {
        return highlightRepository.findByRestaurantPlaceIdAndActiveTrueOrderBySortOrderAscCreatedAtDesc(placeId)
                .stream()
                .map(this::toMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createHighlight(String placeId, Map<String, Object> request) {
        Restaurant restaurant = restaurantRepository.findById(placeId)
                .orElseThrow(() -> new AppException(ErrorCode.PLACE_NOT_FOUND));

        String id = request.get("id") != null && !String.valueOf(request.get("id")).isBlank()
                ? String.valueOf(request.get("id"))
                : UUID.randomUUID().toString();
        String title = request.get("title") != null ? String.valueOf(request.get("title")).trim() : "";
        if (title.isBlank()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Tiêu đề tin nổi bật không được để trống.");
        }
        String content = request.get("content") != null ? String.valueOf(request.get("content")) : null;
        Object imgObj = request.get("mediaUrl") != null
                ? request.get("mediaUrl")
                : (request.get("coverImageUrl") != null ? request.get("coverImageUrl") : request.get("imageUrl"));
        String imageUrl = imgObj != null ? String.valueOf(imgObj) : null;
        int sortOrder = request.get("sortOrder") instanceof Number
                ? ((Number) request.get("sortOrder")).intValue()
                : 0;

        PlaceHighlight entity = PlaceHighlight.builder()
                .highlightId(id)
                .restaurant(restaurant)
                .title(title)
                .content(content)
                .imageUrl(imageUrl)
                .sortOrder(sortOrder)
                .active(true)
                .build();

        return toMap(highlightRepository.save(entity));
    }

    @Transactional
    public Map<String, Object> updateHighlight(String id, Map<String, Object> request) {
        PlaceHighlight existing = highlightRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TARGET_NOT_FOUND, "Không tìm thấy tin nổi bật."));

        if (request.containsKey("title") && request.get("title") != null) {
            String title = String.valueOf(request.get("title")).trim();
            if (!title.isBlank()) existing.setTitle(title);
        }
        if (request.containsKey("content")) {
            existing.setContent(request.get("content") != null ? String.valueOf(request.get("content")) : null);
        }
        if (request.containsKey("mediaUrl") || request.containsKey("coverImageUrl") || request.containsKey("imageUrl")) {
            Object imgObj = request.get("mediaUrl") != null
                    ? request.get("mediaUrl")
                    : (request.get("coverImageUrl") != null ? request.get("coverImageUrl") : request.get("imageUrl"));
            existing.setImageUrl(imgObj != null ? String.valueOf(imgObj) : null);
        }
        if (request.get("sortOrder") instanceof Number) {
            existing.setSortOrder(((Number) request.get("sortOrder")).intValue());
        }
        if (request.get("isActive") instanceof Boolean) {
            existing.setActive((Boolean) request.get("isActive"));
        }

        return toMap(highlightRepository.save(existing));
    }

    @Transactional
    public void deleteHighlight(String id) {
        if (highlightRepository.existsById(id)) {
            highlightRepository.deleteById(id);
        }
    }

    private Map<String, Object> toMap(PlaceHighlight h) {
        String mediaUrl = h.getImageUrl();
        boolean isVideo = isVideoUrl(mediaUrl);
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", h.getHighlightId());
        item.put("highlightId", h.getHighlightId());
        item.put("placeId", h.getRestaurant() != null ? h.getRestaurant().getPlaceId() : null);
        item.put("title", h.getTitle());
        item.put("content", h.getContent());
        item.put("coverImageUrl", mediaUrl);
        item.put("imageUrl", mediaUrl);
        item.put("mediaUrl", mediaUrl);
        item.put("mediaType", mediaUrl == null || mediaUrl.isBlank() ? null : (isVideo ? "VIDEO" : "IMAGE"));
        item.put("sortOrder", h.getSortOrder());
        item.put("isActive", h.isActive());
        item.put("createdAt", h.getCreatedAt() != null ? h.getCreatedAt().toEpochMilli() : System.currentTimeMillis());
        item.put("updatedAt", h.getUpdatedAt() != null ? h.getUpdatedAt().toEpochMilli() : System.currentTimeMillis());
        return item;
    }

    private boolean isVideoUrl(String url) {
        if (url == null || url.isBlank()) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        if (lower.contains("/video/upload/")) return true;
        int qIdx = lower.indexOf('?');
        String clean = qIdx >= 0 ? lower.substring(0, qIdx) : lower;
        return clean.endsWith(".mp4") || clean.endsWith(".webm")
                || clean.endsWith(".mov") || clean.endsWith(".m4v") || clean.endsWith(".ogg");
    }
}
