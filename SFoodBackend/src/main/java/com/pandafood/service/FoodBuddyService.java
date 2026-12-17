package com.pandafood.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.BusinessException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.chat.ChatMessageResponse;
import com.pandafood.dto.chat.SendMessageRequest;
import com.pandafood.dto.community.ActionToggleResponse;
import com.pandafood.dto.notification.NotificationCreateRequest;
import com.pandafood.dto.social.*;
import com.pandafood.entity.*;
import com.pandafood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FoodBuddyService {

    private final FoodBuddyRequestRepository foodBuddyRequestRepository;
    private final FoodBuddyInterestRepository foodBuddyInterestRepository;
    private final FoodieSquadRepository foodieSquadRepository;
    private final FoodieSquadMemberRepository foodieSquadMemberRepository;
    private final FoodieMeetupRepository foodieMeetupRepository;
    private final MeetupParticipantRepository meetupParticipantRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final UniversityRepository universityRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final StudentProfileService studentProfileService;
    private final ConversationRepository conversationRepository;
    private final ConversationMemberRepository conversationMemberRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final NotificationService notificationService;
    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper;

    @jakarta.annotation.PostConstruct
    public void seedInitialSocialData() {
        try {
            if (foodieSquadRepository.count() == 0) {
                User creator = userRepository.findAll().stream().findFirst().orElse(null);
                if (creator != null) {
                    FoodieSquad sq1 = FoodieSquad.builder()
                            .squadId("sq_1")
                            .creator(creator)
                            .name("Hội mê đồ nướng Cầu Giấy")
                            .avatarIcon("🍢")
                            .description("Săn buffet nướng ngon giá sinh viên, chia sẻ quán ngon & đi ăn nhóm")
                            .memberCount(48)
                            .isActive(true)
                            .category("Đồ nướng & Lẩu")
                            .location("Khu Cầu Giấy")
                            .build();
                    FoodieSquad sq2 = FoodieSquad.builder()
                            .squadId("sq_2")
                            .creator(creator)
                            .name("Team trà sữa UTC")
                            .avatarIcon("🧋")
                            .description("Săn voucher & thử các vị trà sữa hot nhất quanh ĐH GTVT (UTC)")
                            .memberCount(92)
                            .isActive(true)
                            .category("Trà sữa & Đồ uống")
                            .location("ĐH GTVT • Cổng Phụ & Chùa Láng")
                            .build();
                    FoodieSquad sq3 = FoodieSquad.builder()
                            .squadId("sq_3")
                            .creator(creator)
                            .name("Hội ăn đêm Bách Khoa")
                            .avatarIcon("🍜")
                            .description("Khám phá các quán bún, phở, mì, cháo đêm ngon bổ rẻ cho cú đêm")
                            .memberCount(136)
                            .isActive(true)
                            .category("Ăn đêm & Lẩu")
                            .location("Khu Bách - Kinh - Xây")
                            .build();
                    FoodieSquad sq4 = FoodieSquad.builder()
                            .squadId("sq_4")
                            .creator(creator)
                            .name("Góc Cà Phê Chạy Deadline")
                            .avatarIcon("☕")
                            .description("Tìm kiếm các quán cafe yên tĩnh, wifi khỏe để học tập và làm đồ án")
                            .memberCount(110)
                            .isActive(true)
                            .category("Cà phê học tập")
                            .location("Cầu Giấy & Đống Đa")
                            .build();
                    foodieSquadRepository.saveAll(List.of(sq1, sq2, sq3, sq4));
                    log.info("Initialized default real FoodieSquads in database");
                }
            }

            if (foodBuddyRequestRepository.count() < 3) {
                User creator = userRepository.findAll().stream().findFirst().orElse(null);
                if (creator != null) {
                    FoodBuddyRequest req1 = FoodBuddyRequest.builder()
                            .requestId("fb_real_1")
                            .user(creator)
                            .mealType("LUNCH")
                            .message("Đang tìm bạn đi ăn trưa quanh cổng trường, ai rảnh ghép kèo cơm gà hoặc bún chả không?")
                            .location("Cổng chính & Cổng phụ ĐH GTVT")
                            .status("FINDING")
                            .build();
                    FoodBuddyRequest req2 = FoodBuddyRequest.builder()
                            .requestId("fb_real_2")
                            .user(creator)
                            .mealType("COFFEE")
                            .message("Chiều nay tìm bạn ngồi cafe học nhóm, mình bao trà sữa nhé!")
                            .location("Phố Chùa Láng, Đống Đa")
                            .status("FINDING")
                            .build();
                    foodBuddyRequestRepository.saveAll(List.of(req1, req2));
                    log.info("Initialized default real FoodBuddyRequests in database");
                }
            }
        } catch (Exception e) {
            log.warn("Could not seed initial social data: {}", e.getMessage());
        }
    }

    // ==========================================
    // 1. GET FOOD BUDDY FEED (UC-31)
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<FoodBuddyResponse> getFoodBuddyFeed(String universityId, String mealType, Pageable pageable, String currentUserId) {
        Page<FoodBuddyRequest> page;

        if (universityId != null && !universityId.isBlank() && mealType != null && !mealType.isBlank()) {
            page = foodBuddyRequestRepository.findByStatusAndUniversityIdAndMealType("FINDING", universityId, normalizeMealType(mealType), pageable);
        } else if (universityId != null && !universityId.isBlank()) {
            page = foodBuddyRequestRepository.findByStatusAndUniversityId("FINDING", universityId, pageable);
        } else if (mealType != null && !mealType.isBlank()) {
            page = foodBuddyRequestRepository.findByStatusAndMealType("FINDING", normalizeMealType(mealType), pageable);
        } else {
            // Hiển thị kèo đang tìm bạn (FINDING) và kèo đã chốt (MATCHED) để nhóm vẫn vào được phòng chat tạm thời
            page = foodBuddyRequestRepository.findByStatusInOrderByCreatedAtDesc(List.of("FINDING", "MATCHED"), pageable);
        }

        List<FoodBuddyResponse> content = page.getContent().stream()
                .filter(r -> {
                    if ("FINDING".equalsIgnoreCase(r.getStatus())) return true;
                    if (currentUserId == null || currentUserId.isBlank()) return false;
                    boolean isHost = r.getUser() != null && currentUserId.equals(r.getUser().getUserId());
                    if (isHost) return true;
                    return foodBuddyInterestRepository.findByRequestIdAndUserId(r.getRequestId(), currentUserId)
                            .map(i -> "ACCEPTED".equalsIgnoreCase(i.getStatus()))
                            .orElse(false);
                })
                .map(r -> toFoodBuddyResponse(r, currentUserId))
                .collect(Collectors.toList());

        return PageResponse.<FoodBuddyResponse>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isLast(page.isLast())
                .build();
    }

    // ==========================================
    // 2. GET FOOD BUDDY DETAIL (UC-31)
    // ==========================================
    @Transactional(readOnly = true)
    public FoodBuddyResponse getFoodBuddyDetail(String requestId, String currentUserId) {
        FoodBuddyRequest request = foodBuddyRequestRepository.findByRequestId(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FOOD_BUDDY_NOT_FOUND));

        return toFoodBuddyResponse(request, currentUserId);
    }

    // ==========================================
    // 3. CREATE FOOD BUDDY REQUEST (UC-31)
    // ==========================================
    @Transactional
    public FoodBuddyResponse createFoodBuddyRequest(FoodBuddyCreateRequest request, String currentUserId) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        University university = null;
        if (request.getUniversityId() != null && !request.getUniversityId().isBlank()) {
            university = universityRepository.findById(request.getUniversityId()).orElse(null);
        }

        Restaurant restaurant = null;
        if (request.getPlaceId() != null && !request.getPlaceId().isBlank()) {
            restaurant = restaurantRepository.findById(request.getPlaceId()).orElse(null);
            if (university == null && restaurant != null) {
                university = restaurant.getUniversity();
            }
        }

        String location = request.getLocation();
        if ((location == null || location.isBlank()) && restaurant != null) {
            location = restaurant.getName();
        }

        String requestId = UUID.randomUUID().toString();
        FoodBuddyRequest buddyReq = FoodBuddyRequest.builder()
                .requestId(requestId)
                .user(user)
                .university(university)
                .restaurant(restaurant)
                .mealType(normalizeMealType(request.getMealType()))
                .message(request.getMessage())
                .location(location)
                .status("FINDING")
                .interestedUserIds("[]")
                .build();

        FoodBuddyRequest saved = foodBuddyRequestRepository.save(buddyReq);
        log.info("Created food buddy request {} by user {}", requestId, currentUserId);
        return toFoodBuddyResponse(saved, currentUserId);
    }

    // ==========================================
    // 4. TOGGLE INTEREST (UC-32)
    // ==========================================
    @Transactional
    public ActionToggleResponse toggleInterest(String requestId, String currentUserId) {
        FoodBuddyRequest request = foodBuddyRequestRepository.findByRequestId(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FOOD_BUDDY_NOT_FOUND));

        if (request.getUser().getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.CANNOT_INTEREST_OWN_REQUEST);
        }

        List<String> userIds = new ArrayList<>(parseJsonList(request.getInterestedUserIds()));
        boolean isInterested;

        Optional<FoodBuddyInterest> existingInterest = foodBuddyInterestRepository.findByRequestIdAndUserId(requestId, currentUserId);
        if (existingInterest.isPresent() || userIds.contains(currentUserId)) {
            existingInterest.ifPresent(foodBuddyInterestRepository::delete);
            userIds.remove(currentUserId);
            isInterested = false;
            // Nếu rời kèo thì cũng rời khỏi phòng chat nhóm tạm thời (nếu đã từng được duyệt)
            String tempConvId = generateBuddyConversationId(requestId);
            conversationMemberRepository.findByConversationIdAndUserId(tempConvId, currentUserId)
                    .ifPresent(conversationMemberRepository::delete);
        } else {
            foodBuddyInterestRepository.save(FoodBuddyInterest.builder()
                    .requestId(requestId)
                    .userId(currentUserId)
                    .status("PENDING")
                    .createdAt(Instant.now())
                    .build());
            userIds.add(currentUserId);
            isInterested = true;

            // Gửi thông báo cho chủ kèo để duyệt
            User requester = userRepository.findById(currentUserId).orElse(null);
            String requesterName = requester != null && requester.getFullName() != null ? requester.getFullName() : "Một sinh viên";
            sendNotificationSafe(
                    request.getUser().getUserId(),
                    currentUserId,
                    "Có bạn xin đi ăn cùng!",
                    requesterName + " muốn tham gia kèo \"" + shortText(request.getMessage(), 60) + "\". Hãy mở kèo để duyệt nhé!",
                    "FOOD_BUDDY",
                    requestId
            );
        }

        request.setInterestedUserIds(serializeList(userIds));
        foodBuddyRequestRepository.save(request);

        return ActionToggleResponse.builder()
                .isInterested(isInterested)
                .interestedCount(userIds.size())
                .build();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getInterests(String requestId) {
        if (!foodBuddyRequestRepository.existsById(requestId)) {
            throw new BusinessException(ErrorCode.FOOD_BUDDY_NOT_FOUND);
        }
        return foodBuddyInterestRepository.findByRequestIdOrderByCreatedAtAsc(requestId).stream().map(i -> {
            User u = i.getUser() != null ? i.getUser() : userRepository.findById(i.getUserId()).orElse(null);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("requestId", i.getRequestId());
            m.put("userId", i.getUserId());
            m.put("fullName", u != null ? u.getFullName() : "Sinh viên");
            m.put("avatarUrl", u != null ? u.getAvatarUrl() : null);
            m.put("universityName", (u != null && u.getUniversity() != null) ? u.getUniversity().getShortName() : null);
            m.put("status", i.getStatus());
            m.put("createdAt", i.getCreatedAt());
            return m;
        }).toList();
    }

    @Transactional
    public Map<String, Object> respondToInterest(String requestId, String targetUserId, String status, String currentUserId) {
        FoodBuddyRequest request = foodBuddyRequestRepository.findByRequestId(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FOOD_BUDDY_NOT_FOUND));
        if (!request.getUser().getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_NOT_AUTHOR);
        }
        FoodBuddyInterest interest = foodBuddyInterestRepository.findByRequestIdAndUserId(requestId, targetUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TARGET_NOT_FOUND));
        String upper = status != null ? status.trim().toUpperCase() : "ACCEPTED";
        if (!Set.of("PENDING", "ACCEPTED", "DECLINED").contains(upper)) {
            throw new BusinessException(ErrorCode.INVALID_STATUS);
        }
        interest.setStatus(upper);
        foodBuddyInterestRepository.save(interest);

        String tempConvId = null;
        User host = request.getUser();
        String hostName = host != null && host.getFullName() != null ? host.getFullName() : "Chủ kèo";
        User targetUser = userRepository.findById(targetUserId).orElse(null);
        String targetName = targetUser != null && targetUser.getFullName() != null ? targetUser.getFullName() : "Một bạn mới";

        if ("ACCEPTED".equals(upper)) {
            tempConvId = ensureBuddyTempConversation(request, targetUserId, targetName);
            sendNotificationSafe(
                    targetUserId,
                    currentUserId,
                    "Bạn đã được duyệt đi ăn cùng!",
                    hostName + " đã đồng ý cho bạn tham gia kèo tại " + safeLocation(request) + ". Vào phòng chat tạm thời để bàn giờ hẹn nhé!",
                    "FOOD_BUDDY",
                    requestId
            );
        } else if ("DECLINED".equals(upper)) {
            String existingConvId = generateBuddyConversationId(requestId);
            conversationMemberRepository.findByConversationIdAndUserId(existingConvId, targetUserId)
                    .ifPresent(conversationMemberRepository::delete);
            sendNotificationSafe(
                    targetUserId,
                    currentUserId,
                    "Cập nhật kèo đi ăn cùng",
                    "Yêu cầu tham gia kèo tại " + safeLocation(request) + " chưa được duyệt lần này.",
                    "FOOD_BUDDY",
                    requestId
            );
        }

        List<FoodBuddyInterest> allRows = foodBuddyInterestRepository.findByRequestIdOrderByCreatedAtAsc(requestId);
        long pendingCount = allRows.stream().filter(r -> "PENDING".equalsIgnoreCase(r.getStatus())).count();
        long acceptedCount = allRows.stream().filter(r -> "ACCEPTED".equalsIgnoreCase(r.getStatus())).count();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("requestId", requestId);
        result.put("userId", targetUserId);
        result.put("status", upper);
        result.put("conversationId", tempConvId);
        result.put("pendingCount", pendingCount);
        result.put("acceptedCount", acceptedCount);
        return result;
    }

    // ==========================================
    // 4B. TEMPORARY GROUP CHAT FOR FOOD BUDDY
    // ==========================================

    @Transactional
    public Map<String, Object> getTempChatInfo(String requestId, String currentUserId) {
        FoodBuddyRequest request = foodBuddyRequestRepository.findByRequestId(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FOOD_BUDDY_NOT_FOUND));
        verifyTempChatAccess(request, currentUserId);

        String convId = ensureBuddyTempConversation(request, null, null);
        List<FoodBuddyInterest> acceptedRows = foodBuddyInterestRepository.findByRequestIdOrderByCreatedAtAsc(requestId).stream()
                .filter(i -> "ACCEPTED".equalsIgnoreCase(i.getStatus()))
                .toList();

        List<Map<String, Object>> members = new ArrayList<>();
        User host = request.getUser();
        if (host != null) {
            Map<String, Object> hm = new LinkedHashMap<>();
            hm.put("userId", host.getUserId());
            hm.put("fullName", host.getFullName() != null ? host.getFullName() : "Chủ kèo");
            hm.put("avatarUrl", host.getAvatarUrl());
            hm.put("role", "HOST");
            members.add(hm);
        }
        for (FoodBuddyInterest i : acceptedRows) {
            User u = i.getUser() != null ? i.getUser() : userRepository.findById(i.getUserId()).orElse(null);
            Map<String, Object> mm = new LinkedHashMap<>();
            mm.put("userId", i.getUserId());
            mm.put("fullName", u != null && u.getFullName() != null ? u.getFullName() : "Sinh viên");
            mm.put("avatarUrl", u != null ? u.getAvatarUrl() : null);
            mm.put("role", "MEMBER");
            members.add(mm);
        }

        boolean isHost = host != null && host.getUserId().equals(currentUserId);
        boolean isClosed = "EXPIRED".equalsIgnoreCase(request.getStatus());

        Map<String, Object> info = new LinkedHashMap<>();
        info.put("conversationId", convId);
        info.put("requestId", requestId);
        info.put("title", buildBuddyChatTitle(request));
        info.put("mealType", request.getMealType());
        info.put("location", safeLocation(request));
        info.put("message", request.getMessage());
        info.put("status", request.getStatus());
        info.put("hostId", host != null ? host.getUserId() : null);
        info.put("hostName", host != null ? host.getFullName() : "Chủ kèo");
        info.put("isHost", isHost);
        info.put("isClosed", isClosed);
        info.put("memberCount", members.size());
        info.put("members", members);
        return info;
    }

    @Transactional
    public PageResponse<ChatMessageResponse> getTempChatMessages(String requestId, Pageable pageable, String currentUserId) {
        FoodBuddyRequest request = foodBuddyRequestRepository.findByRequestId(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FOOD_BUDDY_NOT_FOUND));
        verifyTempChatAccess(request, currentUserId);

        String convId = ensureBuddyTempConversation(request, null, null);
        Page<ChatMessage> page = chatMessageRepository.findByConversationIdOrderByCreatedAtDesc(convId, pageable);
        List<ChatMessageResponse> content = page.getContent().stream()
                .map(this::toChatMessageResponse)
                .collect(Collectors.toList());

        return PageResponse.<ChatMessageResponse>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isLast(page.isLast())
                .build();
    }

    @Transactional
    public ChatMessageResponse sendTempChatMessage(String requestId, SendMessageRequest body, String currentUserId) {
        if (body == null || body.getContent() == null || body.getContent().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.MESSAGE_CONTENT_EMPTY);
        }
        FoodBuddyRequest request = foodBuddyRequestRepository.findByRequestId(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FOOD_BUDDY_NOT_FOUND));
        verifyTempChatAccess(request, currentUserId);

        if ("EXPIRED".equalsIgnoreCase(request.getStatus())) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Kèo đi ăn đã kết thúc, hội thoại tạm thời đã đóng.");
        }

        String convId = ensureBuddyTempConversation(request, null, null);
        ChatMessage saved = chatMessageRepository.save(ChatMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .conversationId(convId)
                .senderId(currentUserId)
                .receiverId(null)
                .content(body.getContent().trim())
                .type(body.getType() != null ? body.getType().toUpperCase() : "TEXT")
                .read(true)
                .createdAt(Instant.now())
                .build());

        conversationRepository.findById(convId).ifPresent(conv -> {
            conv.setLastMessageId(saved.getMessageId());
            conv.setLastMessageAt(saved.getCreatedAt());
            conversationRepository.save(conv);
        });

        ChatMessageResponse response = toChatMessageResponse(saved);
        try {
            if (messagingTemplate != null) {
                messagingTemplate.convertAndSend("/topic/food-buddy." + requestId, response);
            }
        } catch (Exception ex) {
            log.warn("WebSocket food-buddy dispatch failed: {}", ex.getMessage());
        }
        return response;
    }

    // ==========================================
    // 5. UPDATE STATUS (UC-33)
    // ==========================================
    @Transactional
    public FoodBuddyResponse updateFoodBuddyStatus(String requestId, String status, String currentUserId) {
        FoodBuddyRequest request = foodBuddyRequestRepository.findByRequestId(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FOOD_BUDDY_NOT_FOUND));

        if (!request.getUser().getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_NOT_AUTHOR);
        }

        String normalizedStatus = status != null ? status.trim().toUpperCase() : "MATCHED";
        if ("CANCELLED".equals(normalizedStatus) || "CLOSED".equals(normalizedStatus)) {
            normalizedStatus = "EXPIRED";
        }
        if (!Set.of("FINDING", "MATCHED", "EXPIRED").contains(normalizedStatus)) {
            throw new BusinessException(ErrorCode.INVALID_STATUS);
        }
        request.setStatus(normalizedStatus);
        FoodBuddyRequest updated = foodBuddyRequestRepository.save(request);
        return toFoodBuddyResponse(updated, currentUserId);
    }

    // ==========================================
    // 6. DELETE FOOD BUDDY REQUEST (UC-33)
    // ==========================================
    @Transactional
    public void deleteFoodBuddyRequest(String requestId, String currentUserId, boolean isAdmin) {
        FoodBuddyRequest request = foodBuddyRequestRepository.findByRequestId(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FOOD_BUDDY_NOT_FOUND));

        if (!isAdmin && !request.getUser().getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_NOT_AUTHOR);
        }

        foodBuddyRequestRepository.delete(request);
        log.info("Deleted food buddy request {} by user {}", requestId, currentUserId);
    }

    // ==========================================
    // 7. GET FOODIE SQUADS (UC-34)
    // ==========================================
    @Transactional(readOnly = true)
    public List<FoodieSquadResponse> getSquads(String universityId, String keyword, Pageable pageable, String currentUserId) {
        Page<FoodieSquad> page;

        if (keyword != null && !keyword.isBlank()) {
            page = foodieSquadRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(keyword.trim(), pageable);
        } else if (universityId != null && !universityId.isBlank()) {
            page = foodieSquadRepository.findByIsActiveTrueAndUniversityId(universityId, pageable);
        } else {
            page = foodieSquadRepository.findByIsActiveTrue(pageable);
        }

        return page.getContent().stream()
                .map(s -> toFoodieSquadResponse(s, currentUserId))
                .collect(Collectors.toList());
    }

    // ==========================================
    // 8. GET SQUAD DETAIL (UC-34)
    // ==========================================
    @Transactional(readOnly = true)
    public FoodieSquadDetailResponse getSquadDetail(String squadId, String currentUserId) {
        FoodieSquad squad = foodieSquadRepository.findBySquadIdAndIsActiveTrue(squadId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SQUAD_NOT_FOUND));

        List<FoodieSquadMember> members = foodieSquadMemberRepository.findBySquadId(squadId);
        List<SquadMemberResponse> memberResponses = members.stream()
                .map(this::toSquadMemberResponse)
                .collect(Collectors.toList());

        List<FoodieMeetup> meetups = foodieMeetupRepository.findBySquadSquadIdOrderByCreatedAtDesc(squadId);
        List<FoodieMeetupResponse> meetupResponses = meetups.stream()
                .map(m -> toFoodieMeetupResponse(m, currentUserId))
                .collect(Collectors.toList());

        boolean isJoined = false;
        if (currentUserId != null && !currentUserId.isBlank()) {
            isJoined = foodieSquadMemberRepository.existsBySquadIdAndUserId(squadId, currentUserId);
        }

        String uniId = squad.getUniversity() != null ? squad.getUniversity().getId() : null;
        String uniShort = squad.getUniversity() != null ? squad.getUniversity().getShortName() : null;
        String creatorName = squad.getCreator() != null ? squad.getCreator().getFullName() : "Ẩn danh";

        return FoodieSquadDetailResponse.builder()
                .squadId(squad.getSquadId())
                .name(squad.getName())
                .emoji(squad.getEmoji())
                .description(squad.getDescription())
                .category(squad.getCategory())
                .location(squad.getLocation())
                .rules(squad.getRules())
                .universityId(uniId)
                .universityShortName(uniShort)
                .memberCount(squad.getMemberCount())
                .maxMembers(squad.getMaxMembers())
                .isJoined(isJoined)
                .creatorId(squad.getCreator() != null ? squad.getCreator().getUserId() : null)
                .creatorName(creatorName)
                .members(memberResponses)
                .recentMeetups(meetupResponses)
                .createdAt(squad.getCreatedAt())
                .build();
    }

    // ==========================================
    // 9. CREATE SQUAD (UC-34)
    // ==========================================
    @Transactional
    public FoodieSquadResponse createSquad(SquadCreateRequest request, String currentUserId) {
        if (foodieSquadRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new BusinessException(ErrorCode.SQUAD_NAME_DUPLICATE);
        }

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        University university = null;
        if (request.getUniversityId() != null && !request.getUniversityId().isBlank()) {
            university = universityRepository.findById(request.getUniversityId()).orElse(null);
        }

        String squadId = UUID.randomUUID().toString();
        FoodieSquad squad = FoodieSquad.builder()
                .squadId(squadId)
                .creator(user)
                .university(university)
                .name(request.getName().trim())
                .description(request.getDescription())
                .avatarIcon(request.getEmoji() != null ? request.getEmoji() : "🍲")
                .category(request.getCategory() != null ? request.getCategory() : "Ẩm thực")
                .location(request.getLocation() != null ? request.getLocation() : "Hà Nội")
                .memberCount(1)
                .maxMembers(50)
                .isActive(true)
                .build();

        FoodieSquad saved = foodieSquadRepository.save(squad);

        // Lưu người tạo là LEADER
        FoodieSquadMember leader = FoodieSquadMember.builder()
                .squadId(squadId)
                .userId(currentUserId)
                .squad(saved)
                .user(user)
                .role("LEADER")
                .joinedAt(Instant.now())
                .build();
        foodieSquadMemberRepository.save(leader);

        log.info("Created squad {} by leader {}", squadId, currentUserId);
        return toFoodieSquadResponse(saved, currentUserId);
    }

    // ==========================================
    // 10. TOGGLE JOIN SQUAD (UC-35)
    // ==========================================
    @Transactional
    public ActionToggleResponse toggleJoinSquad(String squadId, String currentUserId) {
        FoodieSquad squad = foodieSquadRepository.findBySquadIdAndIsActiveTrue(squadId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SQUAD_NOT_FOUND));

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Optional<FoodieSquadMember> existing = foodieSquadMemberRepository.findBySquadIdAndUserId(squadId, currentUserId);
        boolean isJoined;

        if (existing.isPresent()) {
            if ("LEADER".equalsIgnoreCase(existing.get().getRole())) {
                throw new BusinessException(ErrorCode.LEADER_CANNOT_LEAVE_SQUAD);
            }
            foodieSquadMemberRepository.delete(existing.get());
            squad.setMemberCount(Math.max(1, squad.getMemberCount() - 1));
            isJoined = false;
        } else {
            if (squad.getMemberCount() >= squad.getMaxMembers()) {
                throw new BusinessException(ErrorCode.SQUAD_FULL);
            }
            FoodieSquadMember member = FoodieSquadMember.builder()
                    .squadId(squadId)
                    .userId(currentUserId)
                    .squad(squad)
                    .user(user)
                    .role("MEMBER")
                    .joinedAt(Instant.now())
                    .build();
            foodieSquadMemberRepository.save(member);
            squad.setMemberCount(squad.getMemberCount() + 1);
            isJoined = true;
        }

        foodieSquadRepository.save(squad);

        return ActionToggleResponse.builder()
                .isJoined(isJoined)
                .memberCount(squad.getMemberCount())
                .build();
    }

    // ==========================================
    // 11. GET SQUAD MEMBERS
    // ==========================================
    @Transactional(readOnly = true)
    public List<SquadMemberResponse> getSquadMembers(String squadId) {
        if (!foodieSquadRepository.existsById(squadId)) {
            throw new BusinessException(ErrorCode.SQUAD_NOT_FOUND);
        }

        List<FoodieSquadMember> members = foodieSquadMemberRepository.findBySquadId(squadId);
        return members.stream()
                .map(this::toSquadMemberResponse)
                .collect(Collectors.toList());
    }

    // ==========================================
    // 12. GET SQUAD MEETUPS (UC-36)
    // ==========================================
    @Transactional(readOnly = true)
    public List<FoodieMeetupResponse> getSquadMeetups(String squadId, String currentUserId) {
        if (!foodieSquadRepository.existsById(squadId)) {
            throw new BusinessException(ErrorCode.SQUAD_NOT_FOUND);
        }

        List<FoodieMeetup> meetups = foodieMeetupRepository.findBySquadSquadIdOrderByCreatedAtDesc(squadId);
        return meetups.stream()
                .map(m -> toFoodieMeetupResponse(m, currentUserId))
                .collect(Collectors.toList());
    }

    // ==========================================
    // 13. CREATE MEETUP (UC-36)
    // ==========================================
    @Transactional
    public FoodieMeetupResponse createMeetup(String squadId, MeetupCreateRequest request, String currentUserId) {
        FoodieSquad squad = foodieSquadRepository.findBySquadIdAndIsActiveTrue(squadId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SQUAD_NOT_FOUND));

        if (!foodieSquadMemberRepository.existsBySquadIdAndUserId(squadId, currentUserId)) {
            throw new BusinessException(ErrorCode.NOT_IN_SQUAD);
        }

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Restaurant restaurant = null;
        if (request.getPlaceId() != null && !request.getPlaceId().isBlank()) {
            restaurant = restaurantRepository.findById(request.getPlaceId()).orElse(null);
        }

        String meetupId = UUID.randomUUID().toString();
        FoodieMeetup meetup = FoodieMeetup.builder()
                .meetupId(meetupId)
                .squad(squad)
                .creator(user)
                .restaurant(restaurant)
                .title(request.getTitle())
                .dateTime(request.getDateTime())
                .targetMembers(Math.max(2, request.getTargetMembers()))
                .status("OPEN")
                .build();

        FoodieMeetup saved = foodieMeetupRepository.save(meetup);

        // Tự động thêm người tạo vào danh sách tham gia
        MeetupParticipant participant = MeetupParticipant.builder()
                .meetupId(meetupId)
                .userId(currentUserId)
                .meetup(saved)
                .user(user)
                .joinedAt(Instant.now())
                .build();
        meetupParticipantRepository.save(participant);

        // Cộng +10 điểm thưởng sinh viên khi tạo kèo
        studentProfileService.awardPoints(currentUserId, 10, "MEETUP_CREATED", "Tạo kèo đi ăn: " + saved.getTitle(), meetupId);

        log.info("Created meetup {} in squad {} by user {}", meetupId, squadId, currentUserId);
        return toFoodieMeetupResponse(saved, currentUserId);
    }

    // ==========================================
    // 14. TOGGLE JOIN MEETUP (UC-37)
    // ==========================================
    @Transactional
    public MeetupJoinToggleResponse toggleJoinMeetup(String meetupId, String currentUserId) {
        FoodieMeetup meetup = foodieMeetupRepository.findByMeetupId(meetupId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEETUP_NOT_FOUND));

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        boolean isJoined = meetupParticipantRepository.existsByMeetupIdAndUserId(meetupId, currentUserId);

        if (isJoined) {
            // Không cho phép người tạo hủy giữ chỗ
            if (meetup.getCreator().getUserId().equals(currentUserId)) {
                throw new BusinessException(ErrorCode.CANNOT_CANCEL_IF_CREATOR);
            }
            meetupParticipantRepository.deleteByMeetupIdAndUserId(meetupId, currentUserId);
            isJoined = false;

            if ("FULL".equalsIgnoreCase(meetup.getStatus())) {
                meetup.setStatus("OPEN");
                foodieMeetupRepository.save(meetup);
            }
        } else {
            int currentCount = meetupParticipantRepository.countByMeetupId(meetupId);
            if (currentCount >= meetup.getTargetMembers()) {
                throw new BusinessException(ErrorCode.MEETUP_FULL);
            }

            MeetupParticipant participant = MeetupParticipant.builder()
                    .meetupId(meetupId)
                    .userId(currentUserId)
                    .meetup(meetup)
                    .user(user)
                    .joinedAt(Instant.now())
                    .build();
            meetupParticipantRepository.save(participant);
            isJoined = true;

            currentCount++;
            if (currentCount >= meetup.getTargetMembers()) {
                meetup.setStatus("FULL");
                foodieMeetupRepository.save(meetup);
            }

            // Cộng +5 điểm thưởng tham gia kèo
            studentProfileService.awardPoints(currentUserId, 5, "MEETUP_JOINED", "Tham gia kèo đi ăn chung", meetupId);
        }

        int finalCount = meetupParticipantRepository.countByMeetupId(meetupId);
        return MeetupJoinToggleResponse.builder()
                .isJoined(isJoined)
                .currentParticipants(finalCount)
                .targetMembers(meetup.getTargetMembers())
                .status(meetup.getStatus())
                .build();
    }

    // ==========================================
    // HELPER MAPPERS
    // ==========================================
    private FoodBuddyResponse toFoodBuddyResponse(FoodBuddyRequest r, String currentUserId) {
        List<FoodBuddyInterest> rows = foodBuddyInterestRepository.findByRequestIdOrderByCreatedAtAsc(r.getRequestId());
        List<String> interestedIds = !rows.isEmpty()
                ? rows.stream().map(FoodBuddyInterest::getUserId).toList()
                : parseJsonList(r.getInterestedUserIds());
        boolean isInterested = currentUserId != null && interestedIds.contains(currentUserId);
        String myInterestStatus = null;
        if (currentUserId != null) {
            myInterestStatus = rows.stream()
                    .filter(row -> currentUserId.equals(row.getUserId()))
                    .map(FoodBuddyInterest::getStatus)
                    .findFirst()
                    .orElse(isInterested ? "PENDING" : null);
        }
        int pendingCount = (int) rows.stream().filter(row -> "PENDING".equalsIgnoreCase(row.getStatus())).count();
        int acceptedCount = (int) rows.stream().filter(row -> "ACCEPTED".equalsIgnoreCase(row.getStatus())).count();

        boolean isHost = currentUserId != null && r.getUser() != null && currentUserId.equals(r.getUser().getUserId());
        boolean canAccessGroupChat = (isHost && acceptedCount > 0) || "ACCEPTED".equalsIgnoreCase(myInterestStatus);
        String tempConvId = canAccessGroupChat ? generateBuddyConversationId(r.getRequestId()) : null;

        String uniId = r.getUniversity() != null ? r.getUniversity().getId() : null;
        String uniName = r.getUniversity() != null ? r.getUniversity().getName() : null;
        String uniShort = r.getUniversity() != null ? r.getUniversity().getShortName() : null;

        String placeId = r.getRestaurant() != null ? r.getRestaurant().getPlaceId() : null;
        String userName = r.getUser() != null ? r.getUser().getFullName() : "Ẩn danh";
        String userAvatar = r.getUser() != null ? r.getUser().getAvatarUrl() : null;

        return FoodBuddyResponse.builder()
                .requestId(r.getRequestId())
                .userId(r.getUser() != null ? r.getUser().getUserId() : null)
                .userName(userName)
                .userAvatar(userAvatar)
                .universityId(uniId)
                .universityName(uniName)
                .universityShortName(uniShort)
                .mealType(r.getMealType())
                .message(r.getMessage())
                .location(r.getLocation())
                .placeId(placeId)
                .status(r.getStatus())
                .interestedCount(interestedIds.size())
                .isInterested(isInterested)
                .myInterestStatus(myInterestStatus)
                .pendingCount(pendingCount)
                .acceptedCount(acceptedCount)
                .tempConversationId(tempConvId)
                .canAccessGroupChat(canAccessGroupChat)
                .interestedUserIds(interestedIds)
                .createdAt(r.getCreatedAt())
                .build();
    }

    private FoodieSquadResponse toFoodieSquadResponse(FoodieSquad s, String currentUserId) {
        boolean isJoined = false;
        if (currentUserId != null && !currentUserId.isBlank()) {
            isJoined = foodieSquadMemberRepository.existsBySquadIdAndUserId(s.getSquadId(), currentUserId);
        }

        String uniId = s.getUniversity() != null ? s.getUniversity().getId() : null;
        String uniShort = s.getUniversity() != null ? s.getUniversity().getShortName() : null;
        String creatorName = s.getCreator() != null ? s.getCreator().getFullName() : "Ẩn danh";

        return FoodieSquadResponse.builder()
                .squadId(s.getSquadId())
                .name(s.getName())
                .emoji(s.getEmoji())
                .description(s.getDescription())
                .category(s.getCategory())
                .location(s.getLocation())
                .universityId(uniId)
                .universityShortName(uniShort)
                .memberCount(s.getMemberCount())
                .maxMembers(s.getMaxMembers())
                .isJoined(isJoined)
                .creatorId(s.getCreator() != null ? s.getCreator().getUserId() : null)
                .creatorName(creatorName)
                .createdAt(s.getCreatedAt())
                .build();
    }

    private SquadMemberResponse toSquadMemberResponse(FoodieSquadMember m) {
        String fullName = m.getUser() != null ? m.getUser().getFullName() : "Ẩn danh";
        String avatarUrl = m.getUser() != null ? m.getUser().getAvatarUrl() : null;
        String uniName = m.getUser() != null && m.getUser().getUniversity() != null ? m.getUser().getUniversity().getName() : null;

        return SquadMemberResponse.builder()
                .userId(m.getUserId())
                .fullName(fullName)
                .avatarUrl(avatarUrl)
                .universityName(uniName)
                .role(m.getRole())
                .joinedAt(m.getJoinedAt())
                .build();
    }

    private FoodieMeetupResponse toFoodieMeetupResponse(FoodieMeetup m, String currentUserId) {
        List<MeetupParticipant> participants = meetupParticipantRepository.findByMeetupId(m.getMeetupId());
        boolean isJoined = false;
        if (currentUserId != null && !currentUserId.isBlank()) {
            isJoined = participants.stream().anyMatch(p -> p.getUserId().equals(currentUserId));
        }

        List<SquadMemberResponse> participantResponses = participants.stream()
                .map(p -> SquadMemberResponse.builder()
                        .userId(p.getUserId())
                        .fullName(p.getUser() != null ? p.getUser().getFullName() : "Ẩn danh")
                        .avatarUrl(p.getUser() != null ? p.getUser().getAvatarUrl() : null)
                        .universityName(p.getUser() != null && p.getUser().getUniversity() != null ? p.getUser().getUniversity().getName() : null)
                        .role("MEMBER")
                        .joinedAt(p.getJoinedAt())
                        .build())
                .collect(Collectors.toList());

        String placeName = m.getRestaurant() != null ? m.getRestaurant().getName() : null;
        String placeAddress = m.getRestaurant() != null ? m.getRestaurant().getAddress() : null;
        String placeId = m.getRestaurant() != null ? m.getRestaurant().getPlaceId() : null;

        return FoodieMeetupResponse.builder()
                .meetupId(m.getMeetupId())
                .squadId(m.getSquad().getSquadId())
                .squadName(m.getSquad().getName())
                .title(m.getTitle())
                .creatorId(m.getCreator() != null ? m.getCreator().getUserId() : null)
                .creatorName(m.getCreator() != null ? m.getCreator().getFullName() : "Ẩn danh")
                .creatorAvatar(m.getCreator() != null ? m.getCreator().getAvatarUrl() : null)
                .placeId(placeId)
                .placeName(placeName)
                .placeAddress(placeAddress)
                .dateTime(m.getDateTime())
                .targetMembers(m.getTargetMembers())
                .currentParticipants(participants.size())
                .isJoined(isJoined)
                .status(m.getStatus())
                .participants(participantResponses)
                .createdAt(m.getCreatedAt())
                .build();
    }

    private String serializeList(List<String> list) {
        if (list == null || list.isEmpty()) return "[]";
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<String> parseJsonList(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private String normalizeMealType(String raw) {
        if (raw == null || raw.isBlank()) return "LUNCH";
        return switch (raw.trim().toUpperCase(Locale.ROOT)) {
            case "DINNER" -> "DINNER";
            case "SNACK", "COMBO" -> "SNACK";
            case "COFFEE", "TEA" -> "COFFEE";
            default -> "LUNCH";
        };
    }

    private String generateBuddyConversationId(String requestId) {
        return UUID.nameUUIDFromBytes(("buddy:" + requestId).getBytes(StandardCharsets.UTF_8)).toString();
    }

    private String buildBuddyChatTitle(FoodBuddyRequest r) {
        String meal = switch (normalizeMealType(r.getMealType())) {
            case "DINNER" -> "Ăn tối";
            case "SNACK" -> "Ăn vặt";
            case "COFFEE" -> "Cafe / Trà sữa";
            default -> "Ăn trưa";
        };
        return "Kèo " + meal + " • " + shortText(safeLocation(r), 32);
    }

    private String safeLocation(FoodBuddyRequest r) {
        if (r.getLocation() != null && !r.getLocation().isBlank()) return r.getLocation().trim();
        if (r.getUniversity() != null && r.getUniversity().getShortName() != null) return "Quanh " + r.getUniversity().getShortName();
        return "Địa điểm hẹn ăn";
    }

    private String shortText(String text, int maxLen) {
        if (text == null) return "";
        String t = text.trim();
        return t.length() <= maxLen ? t : t.substring(0, maxLen - 1) + "…";
    }

    private void verifyTempChatAccess(FoodBuddyRequest request, String currentUserId) {
        if (currentUserId == null || currentUserId.isBlank()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_NOT_CONVERSATION_MEMBER);
        }
        boolean isHost = request.getUser() != null && currentUserId.equals(request.getUser().getUserId());
        if (isHost) return;

        boolean isAccepted = foodBuddyInterestRepository.findByRequestIdAndUserId(request.getRequestId(), currentUserId)
                .map(i -> "ACCEPTED".equalsIgnoreCase(i.getStatus()))
                .orElse(false);
        if (!isAccepted) {
            throw new BusinessException(ErrorCode.FORBIDDEN_NOT_CONVERSATION_MEMBER, "Bạn cần được chủ kèo duyệt mới có thể vào nhóm chat tạm thời.");
        }
    }

    private String ensureBuddyTempConversation(FoodBuddyRequest request, String newlyAcceptedUserId, String newlyAcceptedName) {
        String convId = generateBuddyConversationId(request.getRequestId());
        boolean createdNow = false;
        if (!conversationRepository.existsById(convId)) {
            conversationRepository.save(Conversation.builder()
                    .conversationId(convId)
                    .type("GROUP")
                    .title(buildBuddyChatTitle(request))
                    .refId(request.getRequestId())
                    .build());
            createdNow = true;
        }

        if (request.getUser() != null) {
            ensureConvMember(convId, request.getUser().getUserId(), "ADMIN");
        }
        if (newlyAcceptedUserId != null && !newlyAcceptedUserId.isBlank()) {
            boolean wasMember = conversationMemberRepository.existsByConversationIdAndUserId(convId, newlyAcceptedUserId);
            ensureConvMember(convId, newlyAcceptedUserId, "MEMBER");

            String hostId = request.getUser() != null ? request.getUser().getUserId() : newlyAcceptedUserId;
            if (createdNow) {
                ChatMessage welcome = chatMessageRepository.save(ChatMessage.builder()
                        .messageId(UUID.randomUUID().toString())
                        .conversationId(convId)
                        .senderId(hostId)
                        .receiverId(null)
                        .content("🍜 Nhóm chat tạm thời cho kèo tại " + safeLocation(request) + " đã mở! Chào mừng " + newlyAcceptedName + " tham gia, mọi người cùng chốt giờ và địa điểm ăn nhé!")
                        .type("TEXT")
                        .read(true)
                        .createdAt(Instant.now())
                        .build());
                conversationRepository.findById(convId).ifPresent(c -> {
                    c.setLastMessageId(welcome.getMessageId());
                    c.setLastMessageAt(welcome.getCreatedAt());
                    conversationRepository.save(c);
                });
            } else if (!wasMember) {
                ChatMessage joined = chatMessageRepository.save(ChatMessage.builder()
                        .messageId(UUID.randomUUID().toString())
                        .conversationId(convId)
                        .senderId(hostId)
                        .receiverId(null)
                        .content("🎉 " + newlyAcceptedName + " đã được duyệt tham gia nhóm đi ăn cùng!")
                        .type("TEXT")
                        .read(true)
                        .createdAt(Instant.now())
                        .build());
                conversationRepository.findById(convId).ifPresent(c -> {
                    c.setLastMessageId(joined.getMessageId());
                    c.setLastMessageAt(joined.getCreatedAt());
                    conversationRepository.save(c);
                });
            }
        }
        return convId;
    }

    private void ensureConvMember(String convId, String userId, String role) {
        if (!conversationMemberRepository.existsByConversationIdAndUserId(convId, userId)) {
            conversationMemberRepository.save(ConversationMember.builder()
                    .conversationId(convId)
                    .userId(userId)
                    .role(role)
                    .joinedAt(Instant.now())
                    .build());
        }
    }

    private ChatMessageResponse toChatMessageResponse(ChatMessage m) {
        User sender = userRepository.findById(m.getSenderId()).orElse(null);
        return ChatMessageResponse.builder()
                .messageId(m.getMessageId())
                .conversationId(m.getConversationId())
                .senderId(m.getSenderId())
                .senderName(sender != null && sender.getFullName() != null ? sender.getFullName() : "Sinh viên")
                .senderAvatar(sender != null ? sender.getAvatarUrl() : null)
                .receiverId(m.getReceiverId())
                .content(m.getContent())
                .type(m.getType())
                .isRead(m.isRead())
                .createdAt(m.getCreatedAt())
                .build();
    }

    private void sendNotificationSafe(String receiverId, String senderId, String title, String content, String refType, String refId) {
        if (receiverId == null || receiverId.isBlank() || receiverId.equals(senderId)) return;
        try {
            NotificationCreateRequest req = new NotificationCreateRequest();
            req.setUserId(receiverId);
            req.setSenderId(senderId);
            req.setTitle(title);
            req.setContent(content);
            req.setType(refType);
            req.setRefId(refId);
            req.setRefType(refType);
            notificationService.createNotification(req);
        } catch (Exception e) {
            log.warn("Could not send food-buddy notification: {}", e.getMessage());
        }
    }
}
