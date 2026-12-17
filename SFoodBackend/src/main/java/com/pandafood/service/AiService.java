package com.pandafood.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.BusinessException;
import com.pandafood.common.ErrorCode;
import com.pandafood.dto.ai.AiChatRequest;
import com.pandafood.dto.ai.AiChatResponse;
import com.pandafood.dto.ai.AiPlaceRecommendation;
import com.pandafood.entity.AiChatMessage;
import com.pandafood.entity.Restaurant;
import com.pandafood.entity.User;
import com.pandafood.repository.AiChatMessageRepository;
import com.pandafood.repository.RestaurantRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final AiChatMessageRepository aiChatMessageRepository;
    private final ObjectMapper objectMapper;

    @Value("${gemini.model:gemini-1.5-flash}")
    private String geminiModel;

    @Value("${gemini.api-key:}")
    private String geminiApiKey;

    private static final int AI_RATE_LIMIT_PER_MINUTE = 20;
    private static final long AI_RATE_WINDOW_MS = 60_000L;
    private static final int AI_HISTORY_LIMIT = 50;
    private static final int AI_CANDIDATE_POOL_SIZE = 50;

    private final Map<String, Deque<Long>> aiRateLimitStore = new ConcurrentHashMap<>();

    // ==========================================
    // 1. ASK PANDA AI (UC-41)
    // ==========================================
    @Transactional
    public AiChatResponse askPandaAi(AiChatRequest request, String currentUserId) {
        if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }
        checkAiRateLimit(currentUserId);
        log.info("PandaAI chat user={} query=\"{}\"", currentUserId, request.getMessage().trim());

        String query = request.getMessage().trim().toLowerCase();
        String uniId = request.getUniversityId();
        User user = currentUserId != null ? userRepository.findById(currentUserId).orElse(null) : null;

        if ((uniId == null || uniId.isBlank()) && user != null && user.getUniversity() != null) {
            uniId = user.getUniversity().getId();
        }

        List<Restaurant> pool;
        if (uniId != null && !uniId.isBlank()) {
            pool = restaurantRepository.findByUniversityIdAndActiveTrue(uniId, PageRequest.of(0, AI_CANDIDATE_POOL_SIZE)).getContent();
        } else {
            pool = restaurantRepository.findByActiveTrueOrderByRatingDesc(PageRequest.of(0, AI_CANDIDATE_POOL_SIZE)).getContent();
        }

        // Chỉ gợi ý place active + APPROVED, ưu tiên khớp từ khóa trong câu hỏi
        List<Restaurant> candidatePlaces = pool.stream()
                .filter(r -> "APPROVED".equalsIgnoreCase(r.getVerificationStatus()))
                .sorted(Comparator.comparingInt((Restaurant r) -> keywordScore(r, query)).reversed()
                        .thenComparing(r -> r.getRating() != null ? r.getRating() : BigDecimal.ZERO,
                                Comparator.reverseOrder()))
                .collect(Collectors.toList());

        if (candidatePlaces.isEmpty()) {
            candidatePlaces = pool.stream()
                    .filter(Restaurant::isActive)
                    .limit(10)
                    .collect(Collectors.toList());
        }

        Double budget = request.getBudget();
        if (budget != null && budget > 0) {
            BigDecimal budgetBd = BigDecimal.valueOf(budget);
            List<Restaurant> budgetFiltered = candidatePlaces.stream()
                    .filter(r -> r.getPriceMin() != null && r.getPriceMin().compareTo(budgetBd) <= 0)
                    .collect(Collectors.toList());
            if (!budgetFiltered.isEmpty()) {
                candidatePlaces = budgetFiltered;
            }
        }

        List<Restaurant> selected = candidatePlaces.stream().limit(4).collect(Collectors.toList());
        List<AiPlaceRecommendation> recommendations = selected.stream()
                .map(r -> toAiPlaceRecommendation(r, query, budget))
                .collect(Collectors.toList());

        String aiAdviceText = generateConversationalResponse(request.getMessage(), selected, budget);
        String sessionId = (request.getSessionId() != null && !request.getSessionId().isBlank())
                ? request.getSessionId().trim()
                : (user != null ? user.getUserId() : UUID.randomUUID().toString());
        if (sessionId.length() > 36) sessionId = sessionId.substring(0, 36);

        if (user != null) {
            aiChatMessageRepository.save(AiChatMessage.builder()
                    .aiMessageId(UUID.randomUUID().toString())
                    .user(user)
                    .sessionId(sessionId)
                    .role("USER")
                    .content(request.getMessage().trim())
                    .createdAt(Instant.now())
                    .build());

            String recIdsJson = null;
            if (!selected.isEmpty()) {
                try {
                    recIdsJson = objectMapper.writeValueAsString(selected.stream().map(Restaurant::getPlaceId).toList());
                } catch (Exception ignored) {}
            }

            aiChatMessageRepository.save(AiChatMessage.builder()
                    .aiMessageId(UUID.randomUUID().toString())
                    .user(user)
                    .sessionId(sessionId)
                    .role("ASSISTANT")
                    .content(aiAdviceText)
                    .recommendedPlaceIds(recIdsJson)
                    .createdAt(Instant.now().plusMillis(1))
                    .build());
        }

        log.info("PandaAI response user={} recommendations={}", currentUserId, recommendations.size());
        return AiChatResponse.builder()
                .sessionId(sessionId)
                .message(aiAdviceText)
                .recommendations(recommendations)
                .build();
    }

    // ==========================================
    // 2. GET CHAT HISTORY (ai_chat_messages)
    // ==========================================
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getChatHistory(String currentUserId, String sessionId) {
        if (currentUserId == null || currentUserId.isBlank()) {
            return Collections.emptyList();
        }

        // sessionId null -> lấy session mới nhất của user
        String effectiveSession = sessionId;
        if (effectiveSession == null || effectiveSession.isBlank()) {
            effectiveSession = aiChatMessageRepository.findTopByUserUserIdOrderByCreatedAtDesc(currentUserId)
                    .map(AiChatMessage::getSessionId)
                    .orElse(null);
        }
        if (effectiveSession == null) {
            return Collections.emptyList();
        }

        // Tối đa 50 tin gần nhất, trả về tăng dần thời gian
        List<AiChatMessage> messages = new ArrayList<>(aiChatMessageRepository
                .findByUserUserIdAndSessionIdOrderByCreatedAtDesc(currentUserId, effectiveSession, PageRequest.of(0, AI_HISTORY_LIMIT)));
        Collections.reverse(messages);

        List<Map<String, Object>> result = new ArrayList<>();
        for (AiChatMessage m : messages) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("role", m.getRole() != null ? m.getRole().toLowerCase(Locale.ROOT) : "user");
            item.put("content", m.getContent());
            item.put("createdAt", m.getCreatedAt() != null ? m.getCreatedAt().toString() : null);

            List<AiPlaceRecommendation> recs = Collections.emptyList();
            if (m.getRecommendedPlaceIds() != null && !m.getRecommendedPlaceIds().isBlank()) {
                try {
                    List<String> ids = objectMapper.readValue(m.getRecommendedPlaceIds(),
                            new com.fasterxml.jackson.core.type.TypeReference<List<String>>() {});
                    if (!ids.isEmpty()) {
                        recs = restaurantRepository.findAllById(ids).stream()
                                .map(r -> toAiPlaceRecommendation(r, "", null))
                                .collect(Collectors.toList());
                    }
                } catch (Exception ignored) {}
            }
            item.put("recommendations", recs);
            result.add(item);
        }
        return result;
    }

    // ==========================================
    // 3. GET QUICK PROMPTS (UC-41)
    // ==========================================
    public List<String> getQuickPrompts() {
        return List.of(
                "Tôi có 30K, ăn gì no bụng gần trường?",
                "Trời mưa nên ăn gì?",
                "Tìm quán ăn cho 4 người đi nhóm",
                "Quán nào mở sau 22h?",
                "Gợi ý quán có ưu đãi sinh viên",
                "Quán cafe yên tĩnh có wifi để học nhóm ôn thi",
                "Top quán cơm gà, bún đậu ngon rẻ được SV khen"
        );
    }

    // ==========================================
    // 4. GET TOP RECOMMENDATIONS
    // ==========================================
    @Transactional(readOnly = true)
    public List<AiPlaceRecommendation> getTopRecommendations(String universityId) {
        List<Restaurant> topPlaces;
        if (universityId != null && !universityId.isBlank()) {
            topPlaces = restaurantRepository.findByUniversityIdAndActiveTrue(universityId, PageRequest.of(0, 5)).getContent();
        } else {
            topPlaces = restaurantRepository.findByActiveTrueOrderByRatingDesc(PageRequest.of(0, 5)).getContent();
        }

        return topPlaces.stream()
                .map(r -> toAiPlaceRecommendation(r, "top", null))
                .collect(Collectors.toList());
    }

    // ==========================================
    // 5. CLEAR CHAT HISTORY
    // ==========================================
    @Transactional
    public void clearChatHistory(String currentUserId) {
        if (currentUserId != null && !currentUserId.isBlank()) {
            aiChatMessageRepository.deleteByUserUserId(currentUserId);
            log.info("Deleted AI Chat history for user: {}", currentUserId);
        }
    }

    private AiPlaceRecommendation toAiPlaceRecommendation(Restaurant r, String query, Double budget) {
        String priceRange = "Chưa rõ giá";
        if (r.getPriceMin() != null && r.getPriceMax() != null) {
            priceRange = String.format("%,dđ - %,dđ", r.getPriceMin().longValue(), r.getPriceMax().longValue());
        }

        String reason = "Quán ăn đạt điểm đánh giá cao và được nhiều sinh viên trong khu vực tin tưởng.";
        if (budget != null && r.getPriceMin() != null && r.getPriceMin().doubleValue() <= budget) {
            reason = String.format("Mức giá tối thiểu chỉ %,dđ, hoàn toàn nằm trong ngân sách của bạn.", r.getPriceMin().longValue());
        } else if (query.contains("lẩu") || query.contains("nướng")) {
            reason = "Rất phù hợp cho nhóm bạn tụ tập liên hoan, không gian rộng rãi.";
        } else if (query.contains("cafe") || query.contains("học")) {
            reason = "Không gian yên tĩnh, bàn ghế thoải mái, wifi tốc độ cao phù hợp học tập.";
        }

        String coverImage = "https://pandafood.vn/images/default_place.jpg";
        if (r.getPhotos() != null && !r.getPhotos().isBlank()) {
            try {
                String p = r.getPhotos().trim();
                if (p.startsWith("[") && p.endsWith("]")) {
                    String[] parts = p.substring(1, p.length() - 1).split(",");
                    if (parts.length > 0) {
                        coverImage = parts[0].replace("\"", "").replace("'", "").trim();
                    }
                } else {
                    coverImage = p;
                }
            } catch (Exception ignored) {}
        }

        return AiPlaceRecommendation.builder()
                .placeId(r.getPlaceId())
                .placeName(r.getName())
                .shortDescription(r.getDescription() != null ? r.getDescription() : "Quán ăn sinh viên chất lượng")
                .imageUrl(coverImage)
                .rating(r.getRating() != null ? r.getRating().floatValue() : 4.5f)
                .totalReviews(r.getTotalReviews() != null ? r.getTotalReviews() : 10)
                .priceRange(priceRange)
                .cuisine(r.getCuisine() != null ? r.getCuisine() : "Ẩm thực sinh viên")
                .address(r.getAddress() != null ? r.getAddress() : "Hà Nội")
                .reason(reason)
                .latitude(r.getLatitude() != null ? r.getLatitude().doubleValue() : null)
                .longitude(r.getLongitude() != null ? r.getLongitude().doubleValue() : null)
                .build();
    }

    private int keywordScore(Restaurant r, String query) {
        if (query == null || query.isBlank()) {
            return 0;
        }
        String text = (Objects.toString(r.getName(), "") + " "
                + Objects.toString(r.getCuisine(), "") + " "
                + Objects.toString(r.getType(), "") + " "
                + Objects.toString(r.getDescription(), "")).toLowerCase(Locale.ROOT);
        int score = 0;
        for (String token : query.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
            if (token.length() >= 2 && text.contains(token)) {
                score++;
            }
        }
        return score;
    }

    private void checkAiRateLimit(String userId) {
        if (userId == null || userId.isBlank()) {
            return;
        }
        long now = System.currentTimeMillis();
        Deque<Long> hits = aiRateLimitStore.computeIfAbsent(userId, k -> new ArrayDeque<>());
        synchronized (hits) {
            while (!hits.isEmpty() && now - hits.peekFirst() > AI_RATE_WINDOW_MS) {
                hits.pollFirst();
            }
            if (hits.size() >= AI_RATE_LIMIT_PER_MINUTE) {
                throw new BusinessException(ErrorCode.AI_RATE_LIMIT_EXCEEDED);
            }
            hits.addLast(now);
        }
    }

    private String generateConversationalResponse(String userPrompt, List<Restaurant> places, Double budget) {
        StringBuilder sb = new StringBuilder();
        sb.append("Xin chào bạn! 👋 Mình là Trợ lý AI PandaFood.\n\n");

        if (places.isEmpty()) {
            sb.append("Hiện tại mình chưa tìm thấy quán ăn nào hoàn toàn khớp với yêu cầu này. Bạn hãy thử mở rộng khoảng giá hoặc tìm khu vực gần trường xem sao nhé!");
            return sb.toString();
        }

        if (budget != null && budget > 0) {
            sb.append(String.format("Với ngân sách khoảng %,dđ, mình đã lọc ra %d quán ăn ngon, sạch sẽ và có giá cả cực kỳ hợp túi tiền sinh viên:\n\n",
                    budget.longValue(), places.size()));
        } else {
            sb.append(String.format("Dựa trên câu hỏi của bạn, mình xin gợi ý %d địa điểm ẩm thực đang được đánh giá rất tốt quanh khu vực:\n\n", places.size()));
        }

        for (int i = 0; i < places.size(); i++) {
            Restaurant r = places.get(i);
            sb.append(String.format("%d. **%s** (⭐ %.1f) - %s\n",
                    i + 1, r.getName(), r.getRating() != null ? r.getRating().floatValue() : 4.5f,
                    r.getAddress() != null ? r.getAddress() : "Khuôn viên trường"));
        }

        sb.append("\nBạn có thể chạm vào từng thẻ bên dưới để xem chi tiết thực đơn và đánh giá thực tế của các bạn sinh viên nhé! 😋");
        return sb.toString();
    }
}
