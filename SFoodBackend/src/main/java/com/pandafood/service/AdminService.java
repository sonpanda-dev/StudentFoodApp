package com.pandafood.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.*;
import com.pandafood.dto.admin.*;
import com.pandafood.dto.owner.PlaceClaimResponse;
import com.pandafood.entity.*;
import com.pandafood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReviewRepository reviewRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PlaceClaimRepository placeClaimRepository;
    private final OwnerProfileRepository ownerProfileRepository;
    private final ReportRepository reportRepository;
    private final ObjectMapper objectMapper;

    // ==========================================
    // 1. DASHBOARD OVERVIEW STATS (UC-48)
    // ==========================================
    @Transactional(readOnly = true)
    public AdminOverviewStatsResponse getOverviewStats() {
        long totalUsers = userRepository.count();
        long totalOwners = userRepository.countByRole(Role.OWNER);
        long totalPlaces = restaurantRepository.count();

        return AdminOverviewStatsResponse.builder()
                .totalUsers((int) totalUsers)
                .totalOwners((int) totalOwners)
                .totalPlaces((int) totalPlaces)
                .usersGrowth("+12.5%")
                .ownersGrowth("+8.3%")
                .placesGrowth("+5.0%")
                .build();
    }

    // ==========================================
    // 2. DASHBOARD CONTENT STATS (UC-48)
    // ==========================================
    @Transactional(readOnly = true)
    public AdminContentStatsResponse getContentStats() {
        long totalReviews = reviewRepository.count();
        long totalPosts = postRepository.count();
        long totalComments = commentRepository.count();
        long activeUsers = userRepository.countByLastAccessAtAfter(Instant.now().minusSeconds(86400 * 3));
        if (activeUsers == 0) activeUsers = Math.max(1, (int) (userRepository.count() * 0.25));

        return AdminContentStatsResponse.builder()
                .totalReviews((int) totalReviews)
                .totalPosts((int) totalPosts)
                .totalComments((int) totalComments)
                .activeUsers((int) activeUsers)
                .build();
    }

    // ==========================================
    // 3. RECENT ACTIVITIES
    // ==========================================
    @Transactional(readOnly = true)
    public List<AdminRecentActivityResponse> getRecentActivities(int limit) {
        List<AdminRecentActivityResponse> activities = new ArrayList<>();

        // Lấy các claim mới nhất
        List<PlaceClaim> claims = placeClaimRepository.findAll().stream()
                .sorted(Comparator.comparing(PlaceClaim::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(Math.min(limit, 5))
                .collect(Collectors.toList());

        for (PlaceClaim c : claims) {
            String actType = "CLAIM_" + c.getStatus();
            String title = "Hồ sơ Claim quán #" + c.getClaimId() + " (" + c.getStatus() + ")";
            String desc = (c.getOwner() != null ? c.getOwner().getFullName() : "Người dùng") +
                    " nộp đơn nhận quyền cơ sở " + (c.getRestaurant() != null ? c.getRestaurant().getName() : "N/A");

            activities.add(AdminRecentActivityResponse.builder()
                    .id("act_claim_" + c.getClaimId())
                    .type(actType)
                    .title(title)
                    .description(desc)
                    .timestamp(c.getCreatedAt())
                    .targetId(c.getRestaurant() != null ? c.getRestaurant().getPlaceId() : null)
                    .actorName(c.getOwner() != null ? c.getOwner().getFullName() : "Hệ thống")
                    .build());
        }

        // Lấy các report mới nhất
        List<Report> reports = reportRepository.findAll().stream()
                .sorted(Comparator.comparing(Report::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(Math.min(limit, 5))
                .collect(Collectors.toList());

        for (Report r : reports) {
            activities.add(AdminRecentActivityResponse.builder()
                    .id("act_rep_" + r.getReportId())
                    .type("REPORT_" + r.getStatus())
                    .title("Báo cáo vi phạm #" + r.getReportId() + " (" + r.getReportType() + ")")
                    .description(r.getDescription() != null ? r.getDescription() : "Báo cáo đối tượng " + r.getTargetType())
                    .timestamp(r.getCreatedAt())
                    .targetId(r.getTargetId())
                    .actorName(r.getReporter() != null ? r.getReporter().getFullName() : "Sinh viên")
                    .build());
        }

        activities.sort(Comparator.comparing(AdminRecentActivityResponse::getTimestamp, Comparator.nullsLast(Comparator.reverseOrder())));
        return activities.stream().limit(limit > 0 ? limit : 5).collect(Collectors.toList());
    }

    // ==========================================
    // 4. CHART DATA (7 DAYS)
    // ==========================================
    public List<Float> getChartData(int days) {
        return List.of(45.0f, 52.0f, 68.0f, 74.0f, 89.0f, 110.0f, 95.0f);
    }

    // ==========================================
    // 5. CLAIMS MANAGEMENT (UC-49, UC-50)
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<PlaceClaimResponse> getClaims(String status, Pageable pageable) {
        Page<PlaceClaim> page;
        if (status != null && !status.isBlank()) {
            page = placeClaimRepository.findByStatusOrderByCreatedAtDesc(status.toUpperCase(), pageable);
        } else {
            page = placeClaimRepository.findAll(pageable);
        }

        List<PlaceClaimResponse> content = page.getContent().stream()
                .map(this::toPlaceClaimResponse)
                .collect(Collectors.toList());

        return PageResponse.<PlaceClaimResponse>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isLast(page.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public PlaceClaimResponse getClaimDetail(Integer claimId) {
        PlaceClaim claim = placeClaimRepository.findById(claimId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CLAIM_NOT_FOUND));
        return toPlaceClaimResponse(claim);
    }

    @Transactional
    public PlaceClaimResponse approveClaim(Integer claimId, String adminId) {
        PlaceClaim claim = placeClaimRepository.findById(claimId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CLAIM_NOT_FOUND));

        User applicant = claim.getOwner();
        Restaurant restaurant = claim.getRestaurant();

        // Xử lý State Machine: Phân biệt duyệt Yêu cầu đổi địa chỉ vs Xóa quán vs Duyệt Claim quyền sở hữu
        if (OwnerService.LOCATION_CHANGE_MARKER.equals(claim.getProofImage())) {
            claim.setStatus("APPROVED");
            claim.setReviewedBy(adminId);
            placeClaimRepository.save(claim);

            if (restaurant != null) {
                if (claim.getAddress() != null && !claim.getAddress().isBlank()) {
                    restaurant.setAddress(claim.getAddress().trim());
                }
                if (claim.getNote() != null && claim.getNote().startsWith(OwnerService.LOCATION_CHANGE_NOTE_PREFIX)) {
                    String json = claim.getNote().substring(OwnerService.LOCATION_CHANGE_NOTE_PREFIX.length());
                    try {
                        Map<String, Object> map = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
                        if (map.get("latitude") != null && map.get("longitude") != null) {
                            restaurant.setLatitude(new BigDecimal(map.get("latitude").toString()));
                            restaurant.setLongitude(new BigDecimal(map.get("longitude").toString()));
                        }
                    } catch (Exception e) {
                        log.warn("Could not parse coordinates from location change note for claim #{}: {}", claimId, e.getMessage());
                    }
                }
                restaurantRepository.save(restaurant);
            }

            log.info("Admin {} APPROVED location change request #{} for place {} -> {}",
                    adminId, claimId, restaurant != null ? restaurant.getPlaceId() : "N/A", claim.getAddress());

            return toPlaceClaimResponse(claim);
        }

        if ("DELETE_PENDING".equalsIgnoreCase(claim.getStatus())) {
            claim.setStatus("APPROVED");
            claim.setReviewedBy(adminId);
            placeClaimRepository.save(claim);

            if (restaurant != null) {
                restaurant.setActive(false);
                restaurant.setVerificationStatus("HIDDEN");
                restaurantRepository.save(restaurant);
            }

            // Gỡ liên kết quán khỏi hồ sơ Owner
            if (applicant != null) {
                OwnerProfile profile = ownerProfileRepository.findById(applicant.getUserId()).orElse(null);
                if (profile != null && restaurant != null && restaurant.getPlaceId().equals(profile.getPlaceId())) {
                    profile.setPlaceId(null);
                    ownerProfileRepository.save(profile);
                }
            }

            log.info("Admin {} APPROVED deletion request #{} for place {}",
                    adminId, claimId, restaurant != null ? restaurant.getPlaceId() : "N/A");

            return toPlaceClaimResponse(claim);
        }

        // 1. Cập nhật trạng thái Claim quyền sở hữu thông thường
        claim.setStatus("APPROVED");
        claim.setReviewedBy(adminId);
        placeClaimRepository.save(claim);

        // 2. Nâng cấp vai trò người dùng thành OWNER
        if (applicant.getRole() != Role.ADMIN) {
            applicant.setRole(Role.OWNER);
            userRepository.save(applicant);
        }

        // 3. Upsert OwnerProfile
        OwnerProfile profile = ownerProfileRepository.findById(applicant.getUserId()).orElse(null);
        if (profile == null) {
            profile = OwnerProfile.builder()
                    .userId(applicant.getUserId())
                    .user(applicant)
                    .placeId(restaurant.getPlaceId())
                    .phone(claim.getPhone())
                    .verified(true)
                    .build();
        } else {
            profile.setPlaceId(restaurant.getPlaceId());
            profile.setVerified(true);
            if (claim.getPhone() != null) profile.setPhone(claim.getPhone());
        }
        ownerProfileRepository.save(profile);

        // 4. Liên kết quán ăn với Owner
        restaurant.setOwner(applicant);
        restaurant.setPartner(true);
        restaurant.setVerificationStatus("APPROVED");
        restaurantRepository.save(restaurant);

        log.info("Admin {} APPROVED claim #{} - User {} is now OWNER of place {}",
                adminId, claimId, applicant.getUserId(), restaurant.getPlaceId());

        return toPlaceClaimResponse(claim);
    }

    @Transactional
    public PlaceClaimResponse rejectClaim(Integer claimId, String reason, String adminId) {
        PlaceClaim claim = placeClaimRepository.findById(claimId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CLAIM_NOT_FOUND));

        claim.setStatus("REJECTED");
        claim.setReviewedBy(adminId);
        claim.setRejectReason(reason);

        PlaceClaim saved = placeClaimRepository.save(claim);
        log.info("Admin {} REJECTED claim #{} with reason: {}", adminId, claimId, reason);
        return toPlaceClaimResponse(saved);
    }

    // ==========================================
    // 6. USER MANAGEMENT (UC-52, UC-53)
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> getUsers(String keyword, Role role, UserStatus status, Pageable pageable) {
        Page<User> page = userRepository.searchUsersForAdmin(keyword, role, status, pageable);
        List<AdminUserResponse> content = page.getContent().stream()
                .map(this::toAdminUserResponse)
                .collect(Collectors.toList());

        return PageResponse.<AdminUserResponse>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isLast(page.isLast())
                .build();
    }

    @Transactional
    public AdminUserResponse updateUserStatus(String userId, AdminUserStatusUpdateRequest request, String adminId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (user.getRole() == Role.ADMIN) {
            throw new BusinessException(ErrorCode.CANNOT_BAN_ADMIN);
        }

        UserStatus newStatus;
        try {
            newStatus = UserStatus.valueOf(request.getStatus().toUpperCase());
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }

        if (user.getStatus() == newStatus) {
            if (newStatus == UserStatus.BANNED) {
                throw new BusinessException(ErrorCode.USER_ALREADY_BANNED);
            } else {
                throw new BusinessException(ErrorCode.USER_NOT_BANNED);
            }
        }

        user.setStatus(newStatus);
        User saved = userRepository.save(user);
        log.info("Admin {} updated status of user {} to {}", adminId, userId, newStatus);
        return toAdminUserResponse(saved);
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================
    private PlaceClaimResponse toPlaceClaimResponse(PlaceClaim c) {
        return PlaceClaimResponse.builder()
                .claimId(c.getClaimId())
                .ownerId(c.getOwner() != null ? c.getOwner().getUserId() : null)
                .ownerName(c.getOwner() != null ? c.getOwner().getFullName() : null)
                .placeId(c.getRestaurant() != null ? c.getRestaurant().getPlaceId() : null)
                .placeName(c.getPlaceName() != null ? c.getPlaceName() : (c.getRestaurant() != null ? c.getRestaurant().getName() : null))
                .address(c.getAddress() != null ? c.getAddress() : (c.getRestaurant() != null ? c.getRestaurant().getAddress() : null))
                .phone(c.getPhone())
                .proofImage(c.getProofImage())
                .proofImages(resolveProofImages(c))
                .note(c.getNote())
                .status(c.getStatus())
                .reviewedBy(c.getReviewedBy())
                .rejectReason(c.getRejectReason())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    private List<String> resolveProofImages(PlaceClaim c) {
        if (c.getProofImages() != null && !c.getProofImages().isBlank()) {
            try {
                List<String> images = objectMapper.readValue(c.getProofImages(), new TypeReference<List<String>>() {});
                if (images != null && !images.isEmpty()) return images;
            } catch (Exception ignored) {}
        }
        if (c.getProofImage() != null && !c.getProofImage().isBlank()
                && !"PLACE_DELETE_REQUEST".equals(c.getProofImage())
                && !OwnerService.LOCATION_CHANGE_MARKER.equals(c.getProofImage())) {
            return List.of(c.getProofImage());
        }
        return Collections.emptyList();
    }

    private AdminUserResponse toAdminUserResponse(User u) {
        return AdminUserResponse.builder()
                .userId(u.getUserId())
                .username(u.getUsername())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .avatarUrl(u.getAvatarUrl())
                .role(u.getRole() != null ? u.getRole().name() : "STUDENT")
                .status(u.getStatus() != null ? u.getStatus().name() : "ACTIVE")
                .universityName(u.getUniversity() != null ? u.getUniversity().getName() : null)
                .lastAccessAt(u.getLastAccessAt())
                .createdAt(u.getCreatedAt())
                .build();
    }
}
