package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.chat.*;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.ChatService;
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
import java.util.Map;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Tag(name = "Chat & Messaging (Nhắn tin trực tiếp 1-1 & Chat nhóm sành ăn)")
public class ChatController {

    private final ChatService chatService;

    // ==========================================
    // 1. GET CONVERSATIONS (UC-40)
    // ==========================================
    @GetMapping("/conversations")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Lấy danh sách các cuộc trò chuyện gần nhất (Hộp thư Inbox)")
    public ResponseEntity<ApiResponse<List<ChatPreviewResponse>>> getConversations(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        List<ChatPreviewResponse> response = chatService.getConversations(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 2. CREATE OR GET 1-1 CONVERSATION (UC-38)
    // ==========================================
    @PostMapping("/conversations")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Khởi tạo hoặc truy xuất cuộc trò chuyện 1-1 giữa 2 người dùng")
    public ResponseEntity<ApiResponse<ChatPreviewResponse>> createOrGetConversation(
            @Valid @RequestBody CreateConversationRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ChatPreviewResponse response = chatService.createOrGetConversation(request.getRecipientId(), userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok("Khởi tạo cuộc trò chuyện thành công.", response));
    }

    // ==========================================
    // 3. GET CONVERSATION DETAIL
    // ==========================================
    @GetMapping("/conversations/{conversationId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Xem chi tiết cuộc trò chuyện kèm đối tác chat")
    public ResponseEntity<ApiResponse<ChatPreviewResponse>> getConversationDetail(
            @PathVariable String conversationId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ChatPreviewResponse response = chatService.getConversationDetail(conversationId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 4. GET MESSAGES (UC-40)
    // ==========================================
    @GetMapping("/conversations/{conversationId}/messages")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Lấy lịch sử tin nhắn trong cuộc trò chuyện (Có phân trang)")
    public ResponseEntity<ApiResponse<PageResponse<ChatMessageResponse>>> getMessages(
            @PathVariable String conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        PageResponse<ChatMessageResponse> response = chatService.getMessages(conversationId, pageable, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 5. SEND MESSAGE (UC-38)
    // ==========================================
    @PostMapping("/conversations/{conversationId}/messages")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Gửi tin nhắn mới trong cuộc trò chuyện 1-1")
    public ResponseEntity<ApiResponse<ChatMessageResponse>> sendMessage(
            @PathVariable String conversationId,
            @Valid @RequestBody SendMessageRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ChatMessageResponse response = chatService.sendMessage(conversationId, request, userDetails.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Gửi tin nhắn thành công.", response));
    }

    // ==========================================
    // 6. MARK AS READ (UC-40)
    // ==========================================
    @PutMapping("/conversations/{conversationId}/read")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Đánh dấu tất cả tin nhắn trong phòng là đã xem (Read Receipt)")
    public ResponseEntity<ApiResponse<ReadReceiptResponse>> markAsRead(
            @PathVariable String conversationId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ReadReceiptResponse response = chatService.markAsRead(conversationId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 7. DELETE CONVERSATION
    // ==========================================
    @DeleteMapping("/conversations/{conversationId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Xóa hoặc ẩn cuộc trò chuyện khỏi hộp thư cá nhân")
    public ResponseEntity<ApiResponse<Void>> deleteConversation(
            @PathVariable String conversationId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        chatService.deleteConversation(conversationId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok("Xóa cuộc trò chuyện thành công.", null));
    }

    @GetMapping("/conversations/{conversationId}/members")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Lấy danh sách thành viên phòng chat")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getConversationMembers(
            @PathVariable String conversationId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(ApiResponse.ok(chatService.getConversationMembers(conversationId, userDetails.getUserId())));
    }

    @PostMapping("/conversations/{conversationId}/members")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Thêm thành viên vào phòng chat")
    public ResponseEntity<ApiResponse<Map<String, Object>>> addConversationMember(
            @PathVariable String conversationId,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                chatService.addConversationMember(conversationId, body.get("userId"), userDetails.getUserId())
        ));
    }

    // ==========================================
    // 8. GET SQUAD MESSAGES (UC-39)
    // ==========================================
    @GetMapping("/squads/{squadId}/messages")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Lấy lịch sử tin nhắn trong nhóm sành ăn sinh viên (Squad)")
    public ResponseEntity<ApiResponse<PageResponse<ChatMessageResponse>>> getSquadMessages(
            @PathVariable String squadId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        PageResponse<ChatMessageResponse> response = chatService.getSquadMessages(squadId, pageable, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 9. SEND SQUAD MESSAGE (UC-39)
    // ==========================================
    @PostMapping("/squads/{squadId}/messages")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Gửi tin nhắn mới trong nhóm sành ăn sinh viên (Squad)")
    public ResponseEntity<ApiResponse<ChatMessageResponse>> sendSquadMessage(
            @PathVariable String squadId,
            @Valid @RequestBody SendMessageRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ChatMessageResponse response = chatService.sendSquadMessage(squadId, request, userDetails.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Gửi tin nhắn nhóm thành công.", response));
    }
}
