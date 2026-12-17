package com.pandafood.config;

import com.pandafood.service.PlaceCategoryBackfillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Chạy backfill {@code place_categories} sau MasterDataSeeder.
 * Idempotent: chỉ gán category cho place chưa có category nào.
 */
@Component
@Order(2)
@RequiredArgsConstructor
@Slf4j
public class PlaceCategoryBackfillRunner implements ApplicationRunner {

    private final PlaceCategoryBackfillService backfillService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            Map<String, Object> stats = backfillService.backfillPlaceCategories();
            log.info("[Backfill] Hoàn tất gán category cho place: {}", stats);
        } catch (Exception e) {
            log.error("[Backfill] Lỗi khi gán category cho place: {}", e.getMessage(), e);
        }
    }
}
