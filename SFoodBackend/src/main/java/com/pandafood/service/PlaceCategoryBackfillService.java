package com.pandafood.service;

import com.pandafood.entity.Category;
import com.pandafood.entity.PlaceCategory;
import com.pandafood.entity.Restaurant;
import com.pandafood.repository.CategoryRepository;
import com.pandafood.repository.PlaceCategoryRepository;
import com.pandafood.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Backfill bảng {@code place_categories}: map place active sang category
 * bằng cách match từ khóa trong tên category với name/cuisine/type/description
 * của place. Chỉ xử lý place CHƯA có category nào — không ghi đè gán thủ công.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceCategoryBackfillService {

    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;
    private final PlaceCategoryRepository placeCategoryRepository;

    private static final int MAX_CATEGORIES_PER_PLACE = 3;

    private static final Set<String> STOPWORDS = Set.of(
            "đồ", "ăn", "uống", "món", "sinh", "viên", "học", "bài", "deadline",
            "cổng", "trường", "bạn", "bè", "tụ", "tập", "nhóm", "đông",
            "và", "của", "theo", "với", "cho", "các", "nhà", "ngon", "ngon_lành"
    );

    @Transactional
    public Map<String, Object> backfillPlaceCategories() {
        List<Category> categories = categoryRepository.findByActiveTrueOrderBySortOrderAsc();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("categories", categories.size());
        if (categories.isEmpty()) {
            stats.put("message", "Không có category active nào.");
            return stats;
        }

        List<CategoryToken> catTokens = categories.stream()
                .map(c -> new CategoryToken(c, tokenize(c.getName())))
                .filter(ct -> !ct.tokens.isEmpty())
                .toList();

        List<Restaurant> places = restaurantRepository.findAll().stream()
                .filter(r -> r.isActive() && "APPROVED".equalsIgnoreCase(r.getVerificationStatus()))
                .toList();
        stats.put("placesScanned", places.size());
        if (places.isEmpty()) {
            return stats;
        }

        Set<String> alreadyAssigned = placeCategoryRepository
                .findByPlaceIdIn(places.stream().map(Restaurant::getPlaceId).toList())
                .stream()
                .map(PlaceCategory::getPlaceId)
                .collect(Collectors.toSet());

        List<PlaceCategory> toSave = new ArrayList<>();
        List<String> unmatched = new ArrayList<>();

        for (Restaurant r : places) {
            if (alreadyAssigned.contains(r.getPlaceId())) {
                continue;
            }
            String text = normalize(String.join(" ",
                    Objects.toString(r.getName(), ""),
                    Objects.toString(r.getCuisine(), ""),
                    Objects.toString(r.getType(), ""),
                    Objects.toString(r.getDescription(), ""),
                    Objects.toString(r.getBestForTags(), "")));

            List<CategoryToken> matched = catTokens.stream()
                    .map(ct -> new ScoredCategory(ct, ct.tokens.stream().filter(text::contains).count()))
                    .filter(sc -> sc.score > 0)
                    .sorted(Comparator.<ScoredCategory>comparingLong(sc -> -sc.score)
                            .thenComparing(sc -> sc.ct.category.getSortOrder() != null
                                    ? sc.ct.category.getSortOrder() : Integer.MAX_VALUE))
                    .limit(MAX_CATEGORIES_PER_PLACE)
                    .map(sc -> sc.ct)
                    .toList();

            if (matched.isEmpty()) {
                unmatched.add(r.getPlaceId());
                continue;
            }
            for (CategoryToken ct : matched) {
                toSave.add(PlaceCategory.builder()
                        .placeId(r.getPlaceId())
                        .categoryId(ct.category.getCategoryId())
                        .build());
            }
        }

        placeCategoryRepository.saveAll(toSave);

        stats.put("placesAssigned", toSave.stream().map(PlaceCategory::getPlaceId).distinct().count());
        stats.put("linksCreated", toSave.size());
        stats.put("unmatchedPlaces", unmatched.size());
        if (!unmatched.isEmpty() && unmatched.size() <= 20) {
            stats.put("unmatchedPlaceIds", unmatched);
        }
        log.info("[Backfill] place_categories: {}", stats);
        return stats;
    }

    private String normalize(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    private Set<String> tokenize(String name) {
        if (name == null || name.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(name.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+"))
                .filter(t -> t.length() >= 2 && !STOPWORDS.contains(t))
                .collect(Collectors.toSet());
    }

    private record CategoryToken(Category category, Set<String> tokens) {}

    private record ScoredCategory(CategoryToken ct, long score) {}
}
