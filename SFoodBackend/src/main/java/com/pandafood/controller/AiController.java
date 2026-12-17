package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.dto.ai.AiChatRequest;
import com.pandafood.dto.ai.AiChatResponse;
import com.pandafood.dto.ai.AiPlaceRecommendation;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@Tag(name = "Panda AI Assistant (Trợ lý ảo tư vấn quán ăn thông minh Gemini)")
public class AiController {

    private final AiService aiService;

    // ==========================================
    // 10. ASK PANDA AI (UC-41)
    // ==========================================
    @PostMapping("/chat")
    @Operation(summary = "Gửi câu hỏi tư vấn ẩm thực tới Trợ lý ảo Panda AI (Tích hợp Google Gemini)")
    public ResponseEntity<ApiResponse<AiChatResponse>> askPandaAi(
            @Valid @RequestBody AiChatRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        AiChatResponse response = aiService.askPandaAi(request, currentUserId);
        return ResponseEntity.ok(ApiResponse.ok("Panda AI tư vấn thành công.", response));
    }

    // ==========================================
    // 11. GET QUICK PROMPTS (UC-41)
    // ==========================================
    @GetMapping("/prompts")
    @Operation(summary = "Lấy danh sách các câu hỏi gợi ý nhanh theo ngữ cảnh sinh viên")
    public ResponseEntity<ApiResponse<List<String>>> getQuickPrompts() {
        List<String> response = aiService.getQuickPrompts();
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 12. GET TOP RECOMMENDATIONS
    // ==========================================
    @GetMapping("/recommendations/top")
    @Operation(summary = "Lấy danh sách các quán ăn được AI đề xuất nhiều nhất tuần")
    public ResponseEntity<ApiResponse<List<AiPlaceRecommendation>>> getTopRecommendations(
            @RequestParam(required = false) String universityId
    ) {
        List<AiPlaceRecommendation> response = aiService.getTopRecommendations(universityId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/chat/history")
    @Operation(summary = "Lấy lịch sử trò chuyện Panda AI của người dùng hiện tại")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getChatHistory(
            @RequestParam(required = false) String sessionId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        return ResponseEntity.ok(ApiResponse.ok(aiService.getChatHistory(currentUserId, sessionId)));
    }

    // ==========================================
    // 13. CLEAR CHAT HISTORY
    // ==========================================
    @DeleteMapping("/chat/history")
    @Operation(summary = "Đặt lại phiên trò chuyện AI và đưa về trạng thái ban đầu")
    public ResponseEntity<ApiResponse<Void>> clearChatHistory(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        aiService.clearChatHistory(currentUserId);
        return ResponseEntity.ok(ApiResponse.ok("Đã đặt lại phiên trò chuyện AI.", null));
    }
}
