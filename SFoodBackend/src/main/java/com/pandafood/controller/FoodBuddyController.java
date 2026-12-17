package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.chat.ChatMessageResponse;
import com.pandafood.dto.chat.SendMessageRequest;
import com.pandafood.dto.community.ActionToggleResponse;
import com.pandafood.dto.social.*;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.FoodBuddyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/social")
@RequiredArgsConstructor
@Tag(name = "Social Dining & Food Buddy (Tìm bạn ăn cùng, Hội nhóm sành ăn & Kèo đi ăn chung)")
public class FoodBuddyController {

    private final FoodBuddyService foodBuddyService;

    // ==========================================
    // 1. GET FOOD BUDDY FEED (UC-31)
    // ==========================================
    @GetMapping("/food-buddy")
    @Operation(summary = "Lấy danh sách tin tìm bạn đi ăn (Lọc trường ĐH, loại bữa ăn, phân trang)")
    public ResponseEntity<ApiResponse<PageResponse<FoodBuddyResponse>>> getFoodBuddyFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String universityId,
            @RequestParam(required = false) String mealType,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        PageResponse<FoodBuddyResponse> response = foodBuddyService.getFoodBuddyFeed(universityId, mealType, pageable, currentUserId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 2. GET FOOD BUDDY DETAIL (UC-31)
    // ==========================================
    @GetMapping("/food-buddy/{requestId}")
    @Operation(summary = "Xem chi tiết tin tìm bạn đi ăn")
    public ResponseEntity<ApiResponse<FoodBuddyResponse>> getFoodBuddyDetail(
            @PathVariable String requestId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        FoodBuddyResponse response = foodBuddyService.getFoodBuddyDetail(requestId, currentUserId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 3. CREATE FOOD BUDDY REQUEST (UC-31)
    // ==========================================
    @PostMapping("/food-buddy")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Đăng tin tìm bạn đi ăn mới quanh trường học")
    public ResponseEntity<ApiResponse<FoodBuddyResponse>> createFoodBuddyRequest(
            @Valid @RequestBody FoodBuddyCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        FoodBuddyResponse response = foodBuddyService.createFoodBuddyRequest(request, userDetails.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Đăng tin tìm bạn ăn thành công.", response));
    }

    // ==========================================
    // 4. TOGGLE INTEREST (UC-32)
    // ==========================================
    @PostMapping("/food-buddy/{requestId}/interest")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Bày tỏ quan tâm / Hủy quan tâm muốn đi ăn cùng (Toggle Interest)")
    public ResponseEntity<ApiResponse<ActionToggleResponse>> toggleInterest(
            @PathVariable String requestId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ActionToggleResponse response = foodBuddyService.toggleInterest(requestId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/food-buddy/{requestId}/interests")
    @Operation(summary = "Lấy danh sách sinh viên đã bấm quan tâm kèo tìm bạn đi ăn")
    public ResponseEntity<ApiResponse<List<java.util.Map<String, Object>>>> getInterests(@PathVariable String requestId) {
        return ResponseEntity.ok(ApiResponse.ok(foodBuddyService.getInterests(requestId)));
    }

    @PatchMapping("/food-buddy/{requestId}/interests/{userId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Chủ tin phản hồi trạng thái quan tâm (ACCEPTED / DECLINED) và tự động mở phòng chat tạm thời")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> respondToInterest(
            @PathVariable String requestId,
            @PathVariable String userId,
            @RequestParam(defaultValue = "ACCEPTED") String status,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(ApiResponse.ok(foodBuddyService.respondToInterest(requestId, userId, status, userDetails.getUserId())));
    }

    @GetMapping("/food-buddy/{requestId}/chat/info")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    @Operation(summary = "Lấy thông tin phòng chat nhóm tạm thời & danh sách thành viên đã duyệt của kèo đi ăn")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getTempChatInfo(
            @PathVariable String requestId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(ApiResponse.ok(foodBuddyService.getTempChatInfo(requestId, userDetails.getUserId())));
    }

    @GetMapping("/food-buddy/{requestId}/chat/messages")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    @Operation(summary = "Lấy tin nhắn trong phòng chat nhóm tạm thời của kèo đi ăn")
    public ResponseEntity<ApiResponse<PageResponse<ChatMessageResponse>>> getTempChatMessages(
            @PathVariable String requestId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.ok(foodBuddyService.getTempChatMessages(requestId, pageable, userDetails.getUserId())));
    }

    @PostMapping("/food-buddy/{requestId}/chat/messages")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    @Operation(summary = "Gửi tin nhắn vào phòng chat nhóm tạm thời của kèo đi ăn")
    public ResponseEntity<ApiResponse<ChatMessageResponse>> sendTempChatMessage(
            @PathVariable String requestId,
            @Valid @RequestBody SendMessageRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ChatMessageResponse response = foodBuddyService.sendTempChatMessage(requestId, request, userDetails.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Đã gửi tin nhắn vào nhóm đi ăn.", response));
    }

    // ==========================================
    // 5. UPDATE STATUS (UC-33)
    // ==========================================
    @PutMapping("/food-buddy/{requestId}/status")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Cập nhật trạng thái tin tìm bạn ăn (MATCHED hoặc CANCELLED)")
    public ResponseEntity<ApiResponse<FoodBuddyResponse>> updateFoodBuddyStatus(
            @PathVariable String requestId,
            @Valid @RequestBody UpdateStatusRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        FoodBuddyResponse response = foodBuddyService.updateFoodBuddyStatus(requestId, request.getStatus(), userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok("Cập nhật trạng thái thành công.", response));
    }

    // ==========================================
    // 6. DELETE FOOD BUDDY REQUEST (UC-33)
    // ==========================================
    @DeleteMapping("/food-buddy/{requestId}")
    @Operation(summary = "Hủy bỏ / Xóa tin tìm bạn đi ăn")
    public ResponseEntity<ApiResponse<Void>> deleteFoodBuddyRequest(
            @PathVariable String requestId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        boolean isAdmin = userDetails != null && userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        foodBuddyService.deleteFoodBuddyRequest(requestId, userDetails != null ? userDetails.getUserId() : null, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok("Xóa tin tìm bạn ăn thành công.", null));
    }

    // ==========================================
    // 7. GET FOODIE SQUADS (UC-34)
    // ==========================================
    @GetMapping("/squads")
    @Operation(summary = "Lấy danh sách các hội nhóm ẩm thực sinh viên (Lọc trường ĐH, từ khóa)")
    public ResponseEntity<ApiResponse<List<FoodieSquadResponse>>> getSquads(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String universityId,
            @RequestParam(required = false) String keyword,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "memberCount"));
        List<FoodieSquadResponse> response = foodBuddyService.getSquads(universityId, keyword, pageable, currentUserId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 8. GET SQUAD DETAIL (UC-34)
    // ==========================================
    @GetMapping("/squads/{squadId}")
    @Operation(summary = "Xem thông tin chi tiết hội nhóm sành ăn")
    public ResponseEntity<ApiResponse<FoodieSquadDetailResponse>> getSquadDetail(
            @PathVariable String squadId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        FoodieSquadDetailResponse response = foodBuddyService.getSquadDetail(squadId, currentUserId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 9. CREATE SQUAD (UC-34)
    // ==========================================
    @PostMapping("/squads")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Tạo hội nhóm sành ăn sinh viên mới (Trở thành LEADER)")
    public ResponseEntity<ApiResponse<FoodieSquadResponse>> createSquad(
            @Valid @RequestBody SquadCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        FoodieSquadResponse response = foodBuddyService.createSquad(request, userDetails.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Tạo hội nhóm thành công.", response));
    }

    // ==========================================
    // 10. TOGGLE JOIN SQUAD (UC-35)
    // ==========================================
    @PostMapping("/squads/{squadId}/join")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Tham gia hoặc Rời khỏi hội nhóm sành ăn (Toggle Join)")
    public ResponseEntity<ApiResponse<ActionToggleResponse>> toggleJoinSquad(
            @PathVariable String squadId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ActionToggleResponse response = foodBuddyService.toggleJoinSquad(squadId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 11. GET SQUAD MEMBERS
    // ==========================================
    @GetMapping("/squads/{squadId}/members")
    @Operation(summary = "Lấy danh sách thành viên trong nhóm kèm vai trò LEADER/MEMBER")
    public ResponseEntity<ApiResponse<List<SquadMemberResponse>>> getSquadMembers(
            @PathVariable String squadId
    ) {
        List<SquadMemberResponse> response = foodBuddyService.getSquadMembers(squadId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 12. GET SQUAD MEETUPS (UC-36)
    // ==========================================
    @GetMapping("/squads/{squadId}/meetups")
    @Operation(summary = "Lấy danh sách kèo đi ăn chung trong hội nhóm")
    public ResponseEntity<ApiResponse<List<FoodieMeetupResponse>>> getSquadMeetups(
            @PathVariable String squadId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        List<FoodieMeetupResponse> response = foodBuddyService.getSquadMeetups(squadId, currentUserId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 13. CREATE MEETUP (UC-36)
    // ==========================================
    @PostMapping("/squads/{squadId}/meetups")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Khởi tạo kèo đi ăn chung mới (+10 điểm thưởng)")
    public ResponseEntity<ApiResponse<FoodieMeetupResponse>> createMeetup(
            @PathVariable String squadId,
            @Valid @RequestBody MeetupCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        FoodieMeetupResponse response = foodBuddyService.createMeetup(squadId, request, userDetails.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Tạo kèo đi ăn thành công.", response));
    }

    // ==========================================
    // 14. TOGGLE JOIN MEETUP (UC-37)
    // ==========================================
    @PostMapping("/meetups/{meetupId}/join")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Đăng ký tham gia / Hủy tham gia kèo đi ăn (Toggle RSVP)")
    public ResponseEntity<ApiResponse<MeetupJoinToggleResponse>> toggleJoinMeetup(
            @PathVariable String meetupId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        MeetupJoinToggleResponse response = foodBuddyService.toggleJoinMeetup(meetupId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}
