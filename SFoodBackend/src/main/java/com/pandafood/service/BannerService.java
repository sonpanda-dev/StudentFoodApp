package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.entity.Banner;
import com.pandafood.repository.BannerRepository;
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
public class BannerService {

    private final BannerRepository bannerRepository;

    @PostConstruct
    public void seedDefaultBanners() {
        try {
            if (bannerRepository.count() == 0) {
                List<String> titles = List.of(
                        "Khám phá quán ngon quanh trường",
                        "Ưu đãi ẩm thực sinh viên mỗi ngày",
                        "Gợi ý món trưa ngon bổ rẻ",
                        "Trà sữa & đồ uống hot quanh campus",
                        "Săn deal ăn vặt giá sinh viên",
                        "Top quán ăn được sinh viên yêu thích",
                        "Quán ăn đêm & lẩu nướng tụ họp bạn bè",
                        "Góc cà phê học bài & chạy deadline",
                        "Check-in tích điểm nhận thưởng SFood"
                );
                List<Banner> defaults = new ArrayList<>();
                for (int i = 0; i < titles.size(); i++) {
                    int order = i + 1;
                    defaults.add(Banner.builder()
                            .bannerId("banner_default_" + order)
                            .title(titles.get(i))
                            .imageUrl("img_banner" + order)
                            .actionType("NONE")
                            .sortOrder(order)
                            .active(true)
                            .build());
                }
                bannerRepository.saveAll(defaults);
                log.info("Seeded {} default home banners into database", defaults.size());
            }
        } catch (Exception e) {
            log.warn("Could not seed default banners: {}", e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getActiveBanners(String categoryId) {
        return bannerRepository.findValidBanners(Instant.now(), categoryId).stream()
                .map(this::toMap)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllBanners() {
        return bannerRepository.findAll().stream()
                .sorted(Comparator.comparing(Banner::getSortOrder, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Banner::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toMap)
                .toList();
    }

    @Transactional
    public List<Map<String, Object>> reorderBanners(List<String> orderedIds) {
        if (orderedIds == null || orderedIds.isEmpty()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Danh sách thứ tự banner không được để trống.");
        }
        List<Banner> all = bannerRepository.findAll();
        Map<String, Banner> byId = new LinkedHashMap<>();
        for (Banner b : all) {
            byId.put(b.getBannerId(), b);
        }
        int order = 1;
        Set<String> seen = new HashSet<>();
        for (String id : orderedIds) {
            Banner b = byId.get(id);
            if (b != null && seen.add(id)) {
                b.setSortOrder(order++);
            }
        }
        List<Banner> remaining = all.stream()
                .filter(b -> !seen.contains(b.getBannerId()))
                .sorted(Comparator.comparing(Banner::getSortOrder, Comparator.nullsLast(Integer::compareTo)))
                .toList();
        for (Banner b : remaining) {
            b.setSortOrder(order++);
        }
        bannerRepository.saveAll(all);
        return getAllBanners();
    }

    @Transactional
    public Map<String, Object> createBanner(Map<String, Object> request) {
        String title = request.get("title") != null ? String.valueOf(request.get("title")).trim() : "";
        String imageUrl = request.get("imageUrl") != null ? String.valueOf(request.get("imageUrl")).trim() : "";
        if (title.isBlank() || imageUrl.isBlank()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Tiêu đề và ảnh banner không được để trống.");
        }

        Banner banner = Banner.builder()
                .bannerId(UUID.randomUUID().toString())
                .title(title)
                .imageUrl(imageUrl)
                .actionType(request.get("actionType") != null ? String.valueOf(request.get("actionType")) : null)
                .actionTarget(request.get("actionTarget") != null ? String.valueOf(request.get("actionTarget")) : null)
                .categoryId(request.get("categoryId") != null ? String.valueOf(request.get("categoryId")).trim() : null)
                .sortOrder(request.get("sortOrder") instanceof Number ? ((Number) request.get("sortOrder")).intValue() : 0)
                .active(request.get("isActive") == null || Boolean.TRUE.equals(request.get("isActive")))
                .startDate(parseInstant(request.get("startDate")))
                .endDate(parseInstant(request.get("endDate")))
                .build();
        validateSchedule(banner.getStartDate(), banner.getEndDate());
        return toMap(bannerRepository.save(banner));
    }

    @Transactional
    public Map<String, Object> updateBanner(String bannerId, Map<String, Object> request) {
        Banner banner = bannerRepository.findById(bannerId)
                .orElseThrow(() -> new AppException(ErrorCode.TARGET_NOT_FOUND, "Không tìm thấy banner."));
        if (request.get("title") != null) banner.setTitle(String.valueOf(request.get("title")).trim());
        if (request.get("imageUrl") != null) banner.setImageUrl(String.valueOf(request.get("imageUrl")).trim());
        if (request.containsKey("actionType")) banner.setActionType(request.get("actionType") != null ? String.valueOf(request.get("actionType")) : null);
        if (request.containsKey("actionTarget")) banner.setActionTarget(request.get("actionTarget") != null ? String.valueOf(request.get("actionTarget")) : null);
        if (request.containsKey("categoryId")) banner.setCategoryId(request.get("categoryId") != null ? String.valueOf(request.get("categoryId")).trim() : null);
        if (request.get("sortOrder") instanceof Number) banner.setSortOrder(((Number) request.get("sortOrder")).intValue());
        if (request.get("isActive") instanceof Boolean) banner.setActive((Boolean) request.get("isActive"));
        if (request.containsKey("startDate")) banner.setStartDate(parseInstant(request.get("startDate")));
        if (request.containsKey("endDate")) banner.setEndDate(parseInstant(request.get("endDate")));
        validateSchedule(banner.getStartDate(), banner.getEndDate());
        return toMap(bannerRepository.save(banner));
    }

    @Transactional
    public Map<String, Object> updateBannerStatus(String bannerId, Map<String, Object> request) {
        Banner banner = bannerRepository.findById(bannerId)
                .orElseThrow(() -> new AppException(ErrorCode.TARGET_NOT_FOUND, "Không tìm thấy banner."));
        Object active = request.get("isActive");
        if (!(active instanceof Boolean)) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "isActive phải là true hoặc false.");
        }
        banner.setActive((Boolean) active);
        return toMap(bannerRepository.save(banner));
    }

    @Transactional
    public void deleteBanner(String bannerId) {
        bannerRepository.deleteById(bannerId);
    }

    private Map<String, Object> toMap(Banner b) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("bannerId", b.getBannerId());
        m.put("title", b.getTitle());
        m.put("imageUrl", b.getImageUrl());
        m.put("actionType", b.getActionType());
        m.put("actionTarget", b.getActionTarget());
        m.put("targetUrl", b.getActionTarget());
        m.put("categoryId", b.getCategoryId());
        m.put("sortOrder", b.getSortOrder());
        m.put("isActive", b.isActive());
        m.put("startDate", b.getStartDate());
        m.put("endDate", b.getEndDate());
        return m;
    }

    private Instant parseInstant(Object value) {
        if (value == null || String.valueOf(value).isBlank()) return null;
        try {
            return Instant.parse(String.valueOf(value));
        } catch (RuntimeException e) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Thời gian phải theo định dạng ISO-8601, ví dụ 2026-12-31T23:59:00Z.");
        }
    }

    private void validateSchedule(Instant start, Instant end) {
        if (start != null && end != null && end.isBefore(start)) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Thời gian kết thúc phải sau thời gian bắt đầu.");
        }
    }
}
