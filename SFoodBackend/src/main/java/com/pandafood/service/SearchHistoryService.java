package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.entity.Restaurant;
import com.pandafood.entity.SearchHistory;
import com.pandafood.entity.User;
import com.pandafood.repository.RestaurantRepository;
import com.pandafood.repository.SearchHistoryRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SearchHistoryService {

    private final SearchHistoryRepository searchHistoryRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getRecentSearches(String userId, int limit) {
        return searchHistoryRepository.findByUserUserIdOrderByCreatedAtDesc(
                        userId, PageRequest.of(0, Math.min(50, Math.max(1, limit)))
                ).stream()
                .map(this::toMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> recordSearch(String userId, String keyword, String placeId) {
        if (userId == null || userId.isBlank() || keyword == null || keyword.isBlank()) {
            return Collections.emptyMap();
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        Restaurant place = (placeId != null && !placeId.isBlank())
                ? restaurantRepository.findById(placeId).orElse(null)
                : null;

        SearchHistory entity = SearchHistory.builder()
                .user(user)
                .keyword(keyword.trim())
                .restaurant(place)
                .createdAt(Instant.now())
                .build();
        return toMap(searchHistoryRepository.save(entity));
    }

    @Transactional
    public void deleteSearchItem(String userId, Long historyId) {
        searchHistoryRepository.findById(historyId).ifPresent(item -> {
            if (item.getUser() != null && userId.equals(item.getUser().getUserId())) {
                searchHistoryRepository.delete(item);
            }
        });
    }

    @Transactional
    public void clearAll(String userId) {
        searchHistoryRepository.deleteByUserUserId(userId);
    }

    private Map<String, Object> toMap(SearchHistory s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("historyId", s.getHistoryId());
        m.put("userId", s.getUser() != null ? s.getUser().getUserId() : null);
        m.put("keyword", s.getKeyword());
        m.put("placeId", s.getRestaurant() != null ? s.getRestaurant().getPlaceId() : null);
        m.put("createdAt", s.getCreatedAt() != null ? s.getCreatedAt().toEpochMilli() : System.currentTimeMillis());
        return m;
    }
}
