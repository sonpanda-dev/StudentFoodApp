package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.entity.PointTitle;
import com.pandafood.entity.PointTransaction;
import com.pandafood.entity.StudentProfile;
import com.pandafood.entity.University;
import com.pandafood.entity.User;
import com.pandafood.repository.PointTitleRepository;
import com.pandafood.repository.PointTransactionRepository;
import com.pandafood.repository.StudentProfileRepository;
import com.pandafood.repository.UniversityRepository;
import com.pandafood.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentProfileService {

    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;
    private final UniversityRepository universityRepository;
    private final PointTransactionRepository pointTransactionRepository;
    private final PointTitleRepository pointTitleRepository;

    @Transactional
    public StudentProfile getOrCreateProfile(String userId) {
        Optional<StudentProfile> spOpt = studentProfileRepository.findByUserId(userId);
        if (spOpt.isPresent()) {
            return spOpt.get();
        }
        Optional<User> uOpt = userRepository.findById(userId);
        if (uOpt.isPresent()) {
            User user = uOpt.get();
            StudentProfile profile = StudentProfile.builder()
                    .userId(userId)
                    .user(user)
                    .rewardPoints(0)
                    .totalReviews(0)
                    .build();
            return studentProfileRepository.save(profile);
        }
        return StudentProfile.builder()
                .userId(userId)
                .rewardPoints(0)
                .totalReviews(0)
                .build();
    }

    @Transactional
    public StudentProfile updateProfile(String userId, Map<String, Object> request) {
        StudentProfile profile = getOrCreateProfile(userId);
        if (request.containsKey("rewardPoints")) {
            try {
                int oldPoints = profile.getRewardPoints() != null ? profile.getRewardPoints() : 0;
                int newPoints = Math.max(0, ((Number) request.get("rewardPoints")).intValue());
                int delta = newPoints - oldPoints;
                profile.setRewardPoints(newPoints);
                if (delta != 0 && profile.getUser() != null) {
                    recordPointTransaction(profile.getUser(), delta, newPoints, "PROFILE_UPDATE", "Cập nhật điểm thưởng từ hồ sơ", userId);
                }
            } catch (Exception ignored) {}
        }
        if (request.containsKey("totalReviews")) {
            try {
                profile.setTotalReviews(((Number) request.get("totalReviews")).intValue());
            } catch (Exception ignored) {}
        }
        if (request.containsKey("universityId") || request.containsKey("university")) {
            String uId = String.valueOf(request.getOrDefault("universityId", request.get("university")));
            if (profile.getUser() != null) {
                University u = universityRepository.findById(uId).orElse(null);
                profile.getUser().setUniversity(u);
                userRepository.save(profile.getUser());
            }
        }
        if (profile.getUser() != null) {
            syncTitleForProfile(profile);
            return studentProfileRepository.save(profile);
        }
        return profile;
    }

    @Transactional
    public StudentProfile addPoints(String userId, int points) {
        return awardPoints(userId, points, points >= 0 ? "BONUS" : "REDEEM", "Điều chỉnh điểm thưởng", null, false);
    }

    @Transactional
    public StudentProfile awardPoints(String userId, int pointsDelta, String actionType, String description, String refId) {
        return awardPoints(userId, pointsDelta, actionType, description, refId, false);
    }

    @Transactional
    public StudentProfile awardPoints(String userId, int pointsDelta, String actionType, String description, String refId, boolean incrementReviewCount) {
        if (userId == null || userId.isBlank() || "anonymous".equalsIgnoreCase(userId)) {
            return null;
        }
        StudentProfile profile = getOrCreateProfile(userId);
        int current = profile.getRewardPoints() != null ? profile.getRewardPoints() : 0;
        int nextBalance = Math.max(0, current + pointsDelta);
        profile.setRewardPoints(nextBalance);
        if (incrementReviewCount) {
            int reviews = profile.getTotalReviews() != null ? profile.getTotalReviews() : 0;
            profile.setTotalReviews(reviews + 1);
        }
        syncTitleForProfile(profile);
        if (profile.getUser() != null) {
            StudentProfile saved = studentProfileRepository.save(profile);
            if (pointsDelta != 0) {
                recordPointTransaction(profile.getUser(), pointsDelta, nextBalance,
                        actionType != null && !actionType.isBlank() ? actionType : "REWARD",
                        description, refId);
            }
            return saved;
        }
        return profile;
    }

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getPointTransactions(String userId, int page, int size) {
        Page<PointTransaction> txPage = pointTransactionRepository.findByUserUserIdOrderByCreatedAtDesc(
                userId, PageRequest.of(Math.max(0, page), Math.min(50, Math.max(1, size)))
        );
        List<Map<String, Object>> content = txPage.getContent().stream().map(tx -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("transactionId", tx.getTransactionId());
            item.put("userId", userId);
            item.put("pointsDelta", tx.getPointsDelta());
            item.put("balanceAfter", tx.getBalanceAfter());
            item.put("actionType", tx.getActionType());
            item.put("description", tx.getDescription());
            item.put("refId", tx.getRefId());
            item.put("createdAt", tx.getCreatedAt());
            return item;
        }).toList();

        return PageResponse.<Map<String, Object>>builder()
                .content(content)
                .pageNumber(txPage.getNumber())
                .pageSize(txPage.getSize())
                .totalElements(txPage.getTotalElements())
                .totalPages(txPage.getTotalPages())
                .isLast(txPage.isLast())
                .build();
    }

    private void recordPointTransaction(User user, int pointsDelta, int balanceAfter, String actionType, String description, String refId) {
        PointTransaction tx = PointTransaction.builder()
                .transactionId(UUID.randomUUID().toString())
                .user(user)
                .pointsDelta(pointsDelta)
                .balanceAfter(balanceAfter)
                .actionType(actionType)
                .description(description)
                .refId(refId)
                .createdAt(Instant.now())
                .build();
        pointTransactionRepository.save(tx);
    }

    @Transactional(readOnly = true)
    public List<StudentProfile> getLeaderboard(int limit) {
        return studentProfileRepository.findAllByOrderByRewardPointsDescTotalReviewsDesc(PageRequest.of(0, limit)).getContent();
    }

    // ==========================================
    // HỆ THỐNG DANH HIỆU ĐIỂM (POINT TITLES)
    // ==========================================
    @PostConstruct
    public void seedDefaultPointTitles() {
        try {
            if (pointTitleRepository.count() > 0) {
                return;
            }
            List<PointTitle> defaults = List.of(
                    PointTitle.builder()
                            .titleId("title_newbie")
                            .code("NEWBIE")
                            .name("Tân binh sành ăn")
                            .description("Mới gia nhập bản đồ ẩm thực sinh viên")
                            .minPoints(0)
                            .badgeIcon("SPROUT")
                            .badgeColor("#2E7D32")
                            .sortOrder(1)
                            .active(true)
                            .build(),
                    PointTitle.builder()
                            .titleId("title_foodie")
                            .code("FOODIE")
                            .name("Tín đồ quán ngon")
                            .description("Tích cực khám phá và chia sẻ đánh giá quanh trường")
                            .minPoints(50)
                            .badgeIcon("LOCAL_DINING")
                            .badgeColor("#0288D1")
                            .sortOrder(2)
                            .active(true)
                            .build(),
                    PointTitle.builder()
                            .titleId("title_street_hunter")
                            .code("STREET_HUNTER")
                            .name("Thợ săn vỉa hè")
                            .description("Chuyên gia ghim xe đẩy & quán ăn vặt giá sinh viên")
                            .minPoints(150)
                            .badgeIcon("EXPLORE")
                            .badgeColor("#F57C00")
                            .sortOrder(3)
                            .active(true)
                            .build(),
                    PointTitle.builder()
                            .titleId("title_local_guide")
                            .code("LOCAL_GUIDE")
                            .name("Thổ địa khu trường")
                            .description("Nắm lòng từng ngõ ngách ăn uống quanh giảng đường")
                            .minPoints(300)
                            .badgeIcon("WORKSPACE_PREMIUM")
                            .badgeColor("#7B1FA2")
                            .sortOrder(4)
                            .active(true)
                            .build(),
                    PointTitle.builder()
                            .titleId("title_ambassador")
                            .code("CAMPUS_AMBASSADOR")
                            .name("Đại sứ ẩm thực SV")
                            .description("Người dẫn đường tin cậy của cộng đồng sinh viên")
                            .minPoints(600)
                            .badgeIcon("MILITARY_TECH")
                            .badgeColor("#D81B60")
                            .sortOrder(5)
                            .active(true)
                            .build(),
                    PointTitle.builder()
                            .titleId("title_legend")
                            .code("FOOD_LEGEND")
                            .name("Huyền thoại ẩm thực")
                            .description("Danh hiệu đỉnh cao dành cho reviewer kỳ cựu")
                            .minPoints(1200)
                            .badgeIcon("DIAMOND")
                            .badgeColor("#F9A825")
                            .sortOrder(6)
                            .active(true)
                            .build()
            );
            pointTitleRepository.saveAll(defaults);
            log.info("Seeded {} default point titles.", defaults.size());
        } catch (Exception e) {
            log.warn("Could not seed default point titles: {}", e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<PointTitle> getActivePointTitles() {
        return pointTitleRepository.findByActiveTrueOrderByMinPointsAscSortOrderAsc();
    }

    @Transactional
    public Map<String, Object> getPointsSummary(String userId) {
        StudentProfile profile = getOrCreateProfile(userId);
        int points = profile.getRewardPoints() != null ? profile.getRewardPoints() : 0;
        int totalReviews = profile.getTotalReviews() != null ? profile.getTotalReviews() : 0;

        List<PointTitle> allTitles = pointTitleRepository.findByActiveTrueOrderByMinPointsAscSortOrderAsc();
        PointTitle highestTitle = resolveHighestTitle(allTitles, points);
        PointTitle equippedTitle = resolveEquippedTitle(allTitles, profile.getEquippedTitleId(), points, highestTitle);
        PointTitle nextTitle = resolveNextTitle(allTitles, points);

        // Đồng bộ lại thông tin danh hiệu trên bảng student_profiles nếu có thay đổi
        boolean dirty = false;
        if (highestTitle != null && !Objects.equals(profile.getCurrentTitleId(), highestTitle.getTitleId())) {
            profile.setCurrentTitleId(highestTitle.getTitleId());
            dirty = true;
        }
        if (equippedTitle != null && !Objects.equals(profile.getReviewerBadge(), equippedTitle.getName())) {
            profile.setReviewerBadge(equippedTitle.getName());
            dirty = true;
        }
        if (dirty && profile.getUser() != null) {
            profile.setTitleUpdatedAt(Instant.now());
            studentProfileRepository.save(profile);
        }

        int pointsToNext = nextTitle != null ? Math.max(0, nextTitle.getMinPoints() - points) : 0;
        double progress;
        if (nextTitle == null) {
            progress = 1.0;
        } else {
            int base = highestTitle != null ? highestTitle.getMinPoints() : 0;
            int span = Math.max(1, nextTitle.getMinPoints() - base);
            progress = Math.max(0.0, Math.min(1.0, (double) (points - base) / span));
        }

        List<Map<String, Object>> titleItems = allTitles.stream()
                .map(t -> toTitleMap(t, points, equippedTitle, highestTitle))
                .toList();

        PageResponse<Map<String, Object>> txPage = getPointTransactions(userId, 0, 20);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("userId", userId);
        res.put("rewardPoints", points);
        res.put("totalReviews", totalReviews);
        res.put("reviewerBadge", equippedTitle != null ? equippedTitle.getName() : profile.getReviewerBadge());
        res.put("currentTitle", equippedTitle != null ? toTitleMap(equippedTitle, points, equippedTitle, highestTitle) : null);
        res.put("highestTitle", highestTitle != null ? toTitleMap(highestTitle, points, equippedTitle, highestTitle) : null);
        res.put("nextTitle", nextTitle != null ? toTitleMap(nextTitle, points, equippedTitle, highestTitle) : null);
        res.put("pointsToNextTitle", pointsToNext);
        res.put("progressPercent", Math.round(progress * 1000.0) / 1000.0);
        res.put("titles", titleItems);
        res.put("recentTransactions", txPage.getContent());
        res.put("earnRules", buildEarnRules());
        return res;
    }

    @Transactional
    public Map<String, Object> equipTitle(String userId, String titleId) {
        if (!StringUtils.hasText(titleId)) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Vui lòng chọn danh hiệu cần đeo.");
        }
        StudentProfile profile = getOrCreateProfile(userId);
        int points = profile.getRewardPoints() != null ? profile.getRewardPoints() : 0;

        PointTitle title = pointTitleRepository.findById(titleId.trim())
                .filter(PointTitle::isActive)
                .orElseThrow(() -> new AppException(ErrorCode.VALIDATION_ERROR, "Danh hiệu không tồn tại hoặc đã ngừng hoạt động."));

        if (points < title.getMinPoints()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR,
                    "Bạn cần đạt tối thiểu " + title.getMinPoints() + " điểm để mở khóa danh hiệu \"" + title.getName() + "\".");
        }

        profile.setEquippedTitleId(title.getTitleId());
        profile.setReviewerBadge(title.getName());
        profile.setTitleUpdatedAt(Instant.now());
        if (profile.getUser() != null) {
            studentProfileRepository.save(profile);
        }
        return getPointsSummary(userId);
    }

    private void syncTitleForProfile(StudentProfile profile) {
        if (profile == null) return;
        int points = profile.getRewardPoints() != null ? profile.getRewardPoints() : 0;
        List<PointTitle> titles = pointTitleRepository.findByActiveTrueOrderByMinPointsAscSortOrderAsc();
        if (titles.isEmpty()) return;

        PointTitle highest = resolveHighestTitle(titles, points);
        PointTitle equipped = resolveEquippedTitle(titles, profile.getEquippedTitleId(), points, highest);
        if (highest != null) {
            profile.setCurrentTitleId(highest.getTitleId());
        }
        if (equipped != null) {
            profile.setReviewerBadge(equipped.getName());
            profile.setTitleUpdatedAt(Instant.now());
        }
    }

    private PointTitle resolveHighestTitle(List<PointTitle> titles, int points) {
        PointTitle best = null;
        for (PointTitle t : titles) {
            if (points >= (t.getMinPoints() != null ? t.getMinPoints() : 0)) {
                best = t;
            }
        }
        return best != null ? best : (titles.isEmpty() ? null : titles.get(0));
    }

    private PointTitle resolveEquippedTitle(List<PointTitle> titles, String equippedTitleId, int points, PointTitle fallback) {
        if (StringUtils.hasText(equippedTitleId)) {
            for (PointTitle t : titles) {
                if (equippedTitleId.equals(t.getTitleId()) && points >= (t.getMinPoints() != null ? t.getMinPoints() : 0)) {
                    return t;
                }
            }
        }
        return fallback;
    }

    private PointTitle resolveNextTitle(List<PointTitle> titles, int points) {
        for (PointTitle t : titles) {
            if (points < (t.getMinPoints() != null ? t.getMinPoints() : 0)) {
                return t;
            }
        }
        return null;
    }

    private Map<String, Object> toTitleMap(PointTitle t, int userPoints, PointTitle equipped, PointTitle highest) {
        int minPts = t.getMinPoints() != null ? t.getMinPoints() : 0;
        boolean unlocked = userPoints >= minPts;
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("titleId", t.getTitleId());
        m.put("code", t.getCode());
        m.put("name", t.getName());
        m.put("description", t.getDescription());
        m.put("minPoints", minPts);
        m.put("badgeIcon", t.getBadgeIcon());
        m.put("badgeColor", t.getBadgeColor());
        m.put("sortOrder", t.getSortOrder());
        m.put("unlocked", unlocked);
        m.put("isEquipped", equipped != null && t.getTitleId().equals(equipped.getTitleId()));
        m.put("isHighest", highest != null && t.getTitleId().equals(highest.getTitleId()));
        m.put("pointsRemaining", Math.max(0, minPts - userPoints));
        return m;
    }

    private List<Map<String, Object>> buildEarnRules() {
        return List.of(
                Map.of("action", "Ghim quán vỉa hè / xe đẩy lên bản đồ", "points", 25),
                Map.of("action", "Đề xuất quán ăn mới cho cộng đồng", "points", 20),
                Map.of("action", "Viết bài đánh giá quán ăn", "points", 10),
                Map.of("action", "Check-in tại quán ăn", "points", 5),
                Map.of("action", "Báo trạng thái Đang bán / Nghỉ (kiểu Waze)", "points", 3)
        );
    }
}
