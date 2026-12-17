package com.pandafood.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.entity.Category;
import com.pandafood.entity.University;
import com.pandafood.repository.CategoryRepository;
import com.pandafood.repository.UniversityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Nạp dữ liệu nền (Master Data) từ các file JSON trong {@code resources/seed/}:
 * <ul>
 *   <li>{@code universities.json} - danh sách trường đại học/cao đẳng</li>
 *   <li>{@code categories.json} - danh mục món ăn</li>
 * </ul>
 * Mỗi bảng chỉ được nạp <b>một lần</b>: nếu bảng đã có dữ liệu thì bỏ qua (không ghi đè, không trùng lặp).
 * Muốn nạp lại, chỉ cần xóa trống bảng tương ứng rồi khởi động lại Backend.
 */
@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class MasterDataSeeder implements ApplicationRunner {

    private static final String UNIVERSITIES_FILE = "seed/universities.json";
    private static final String CATEGORIES_FILE = "seed/categories.json";

    private final UniversityRepository universityRepository;
    private final CategoryRepository categoryRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void run(ApplicationArguments args) {
        seedUniversities();
        seedCategories();
    }

    private void seedUniversities() {
        long existing = universityRepository.count();
        if (existing > 0) {
            log.info("[MasterData] Bảng universities đã có {} bản ghi -> bỏ qua nạp dữ liệu.", existing);
            return;
        }
        try {
            JsonNode root = readJson(UNIVERSITIES_FILE);
            List<University> batch = new ArrayList<>();
            for (JsonNode n : root) {
                String id = text(n, "id", 36);
                String name = text(n, "name", 255);
                if (id == null || name == null) continue;
                String shortName = text(n, "shortName", 50);

                University u = University.builder()
                        .id(id)
                        .name(name)
                        .shortName(shortName != null ? shortName : name)
                        .province(text(n, "province", 100))
                        .logoUrl(text(n, "logoUrl", 500))
                        .latitude(decimal(n, "latitude", 90))
                        .longitude(decimal(n, "longitude", 180))
                        .address(text(n, "address", 255))
                        .website(text(n, "website", 255))
                        .aliases(jsonArray(n, "aliases"))
                        .searchKeywords(jsonArray(n, "searchKeywords"))
                        .active(!n.hasNonNull("active") || n.get("active").asBoolean(true))
                        .build();
                batch.add(u);
            }
            universityRepository.saveAll(batch);
            log.info("[MasterData] Đã nạp {} trường đại học từ {}", batch.size(), UNIVERSITIES_FILE);
        } catch (Exception e) {
            log.error("[MasterData] Không thể nạp danh sách trường đại học: {}", e.getMessage(), e);
        }
    }

    private void seedCategories() {
        long existing = categoryRepository.count();
        if (existing > 0) {
            log.info("[MasterData] Bảng categories đã có {} bản ghi -> bỏ qua nạp dữ liệu.", existing);
            return;
        }
        try {
            JsonNode root = readJson(CATEGORIES_FILE);
            List<Category> batch = new ArrayList<>();
            for (JsonNode n : root) {
                String id = text(n, "categoryId", 36);
                String name = text(n, "name", 100);
                if (id == null || name == null) continue;
                batch.add(Category.builder()
                        .categoryId(id)
                        .name(name)
                        .icon(text(n, "icon", 500))
                        .sortOrder(n.hasNonNull("sortOrder") ? n.get("sortOrder").asInt(0) : 0)
                        .active(!n.hasNonNull("active") || n.get("active").asBoolean(true))
                        .build());
            }
            categoryRepository.saveAll(batch);
            log.info("[MasterData] Đã nạp {} danh mục món ăn từ {}", batch.size(), CATEGORIES_FILE);
        } catch (Exception e) {
            log.error("[MasterData] Không thể nạp danh mục món ăn: {}", e.getMessage(), e);
        }
    }

    private JsonNode readJson(String path) throws IOException {
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            return objectMapper.readTree(in);
        }
    }

    private String text(JsonNode n, String field, int maxLen) {
        JsonNode v = n.get(field);
        if (v == null || v.isNull()) return null;
        String s = v.asText().trim();
        if (s.isEmpty()) return null;
        return s.length() > maxLen ? s.substring(0, maxLen) : s;
    }

    private BigDecimal decimal(JsonNode n, String field, int absLimit) {
        JsonNode v = n.get(field);
        if (v == null || v.isNull() || !v.isNumber()) return null;
        BigDecimal d = v.decimalValue();
        return d.abs().compareTo(BigDecimal.valueOf(absLimit)) <= 0 ? d : null;
    }

    private String jsonArray(JsonNode n, String field) {
        JsonNode v = n.get(field);
        if (v == null || !v.isArray() || v.isEmpty()) return null;
        return v.toString();
    }
}
