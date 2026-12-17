package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.entity.FoodTag;
import com.pandafood.entity.PlaceTag;
import com.pandafood.repository.FoodTagRepository;
import com.pandafood.repository.PlaceTagRepository;
import com.pandafood.repository.RestaurantRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class FoodTagService {

    private final FoodTagRepository tagRepository;
    private final PlaceTagRepository placeTagRepository;
    private final RestaurantRepository restaurantRepository;

    @PostConstruct
    public void seedDefaultTags() {
        try {
            if (tagRepository.count() == 0) {
                List<FoodTag> defaults = List.of(
                        tag("Ngon", "FOOD", 1),
                        tag("Tệ", "FOOD", 2),
                        tag("Rẻ", "PRICE", 3),
                        tag("Đắt", "PRICE", 4),
                        tag("Sạch sẽ", "SPACE", 5),
                        tag("Đông khách", "SPACE", 6),
                        tag("Phục vụ nhanh", "SERVICE", 7),
                        tag("Phục vụ chậm", "SERVICE", 8),
                        tag("Gần", "LOCATION", 9)
                );
                tagRepository.saveAll(defaults);
                log.info("Seeded {} default tags in database", defaults.size());
            }
        } catch (Exception e) {
            log.warn("Could not seed default tags: {}", e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getActiveTags(String type) {
        return getActiveTags(type, null);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getActiveTags(String type, String groupType) {
        List<FoodTag> tags;
        if (groupType != null && !groupType.isBlank()) {
            tags = tagRepository.findByActiveTrueAndGroupTypeIgnoreCaseOrderBySortOrderAscNameAsc(groupType.trim());
        } else if (type != null && !type.isBlank()) {
            tags = tagRepository.findByActiveTrueAndTypeIgnoreCaseOrderBySortOrderAscNameAsc(type.trim());
        } else {
            tags = tagRepository.findByActiveTrueOrderBySortOrderAscNameAsc();
        }
        return tags.stream().map(this::toMap).toList();
    }

    @Transactional
    public Map<String, Object> createTag(Map<String, Object> request) {
        String name = request.get("name") != null ? String.valueOf(request.get("name")).trim() : "";
        String code = request.get("code") != null ? String.valueOf(request.get("code")).trim().toUpperCase() : null;
        String groupType = request.get("groupType") != null ? String.valueOf(request.get("groupType")).trim().toUpperCase() : "FACILITY";
        if (!Set.of("SPACE", "FACILITY", "VIBE").contains(groupType)) {
            groupType = "FACILITY";
        }
        String icon = request.get("icon") != null ? String.valueOf(request.get("icon")).trim() : null;
        String type = request.get("type") != null ? String.valueOf(request.get("type")).trim().toUpperCase() : groupType;
        int sortOrder = request.get("sortOrder") instanceof Number ? ((Number) request.get("sortOrder")).intValue() : 0;

        FoodTag saved = tagRepository.save(FoodTag.builder()
                .tagId(UUID.randomUUID().toString())
                .code(code != null && !code.isBlank() ? code : null)
                .name(name)
                .groupType(groupType)
                .icon(icon)
                .type(type)
                .sortOrder(sortOrder)
                .active(true)
                .createdAt(Instant.now())
                .build());
        return toMap(saved);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTagsForPlace(String placeId) {
        return placeTagRepository.findActiveByPlaceIdOrderByVoteCountDesc(placeId)
                .stream()
                .map(pt -> {
                    Map<String, Object> m = toMap(pt.getTag());
                    m.put("placeId", pt.getPlaceId());
                    m.put("voteCount", pt.getVoteCount());
                    return m;
                })
                .toList();
    }

    @Transactional
    public Map<String, Object> votePlaceTag(String placeId, String tagId) {
        if (!restaurantRepository.existsById(placeId)) {
            throw new AppException(ErrorCode.PLACE_NOT_FOUND);
        }
        FoodTag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new AppException(ErrorCode.VALIDATION_ERROR, "Nhãn tiện ích không tồn tại."));

        PlaceTag placeTag = placeTagRepository.findByPlaceIdAndTagId(placeId, tagId)
                .map(existing -> {
                    existing.setVoteCount((existing.getVoteCount() != null ? existing.getVoteCount() : 0) + 1);
                    return existing;
                })
                .orElseGet(() -> PlaceTag.builder()
                        .placeId(placeId)
                        .tagId(tagId)
                        .voteCount(1)
                        .build());

        PlaceTag saved = placeTagRepository.save(placeTag);
        Map<String, Object> m = toMap(tag);
        m.put("placeId", saved.getPlaceId());
        m.put("voteCount", saved.getVoteCount());
        return m;
    }

    private FoodTag tag(String name, String type, int sortOrder) {
        return FoodTag.builder()
                .tagId(UUID.randomUUID().toString())
                .name(name)
                .groupType("SPACE".equalsIgnoreCase(type) ? "SPACE" : "FACILITY")
                .type(type)
                .sortOrder(sortOrder)
                .active(true)
                .createdAt(Instant.now())
                .build();
    }

    private Map<String, Object> toMap(FoodTag t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("tagId", t.getTagId());
        m.put("code", t.getCode());
        m.put("name", t.getName());
        m.put("groupType", t.getGroupType());
        m.put("icon", t.getIcon());
        m.put("type", t.getType());
        m.put("sortOrder", t.getSortOrder());
        m.put("isActive", t.isActive());
        return m;
    }
}
