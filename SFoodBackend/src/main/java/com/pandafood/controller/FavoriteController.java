package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.entity.Favorite;
import com.pandafood.entity.User;
import com.pandafood.repository.FavoriteRepository;
import com.pandafood.repository.UserRepository;
import com.pandafood.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/v1/favorites")
@RequiredArgsConstructor
@Tag(name = "Favorites (Lưu & Yêu thích đa loại: Quán, Món, Bài viết, Review, Video)")
public class FavoriteController {

    private static final Set<String> VALID_TYPES = Set.of("PLACE", "ITEM_FOOD", "POST", "REVIEW", "VIDEO");

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;

    @PostMapping("/toggle")
    @Transactional
    @Operation(summary = "Bật/tắt yêu thích theo targetId và targetType")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleFavorite(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        String targetId = body.get("targetId");
        String targetType = body.getOrDefault("targetType", "PLACE").toUpperCase();
        if (targetId == null || targetId.isBlank() || !VALID_TYPES.contains(targetType)) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "targetId hoặc targetType không hợp lệ.");
        }

        String userId = userDetails.getUserId();
        Optional<Favorite> existing = favoriteRepository.findByUserUserIdAndTargetIdAndTargetType(userId, targetId, targetType);
        boolean isFavorited;
        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            isFavorited = false;
        } else {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
            favoriteRepository.save(Favorite.builder()
                    .favoriteId(UUID.randomUUID().toString())
                    .user(user)
                    .targetId(targetId)
                    .targetType(targetType)
                    .createdAt(Instant.now())
                    .build());
            isFavorited = true;
        }

        return ResponseEntity.ok(ApiResponse.success(
                isFavorited ? "Đã thêm vào danh sách yêu thích." : "Đã bỏ khỏi danh sách yêu thích.",
                Map.of("targetId", targetId, "targetType", targetType, "isFavorited", isFavorited)
        ));
    }

    @GetMapping
    @Transactional(readOnly = true)
    @Operation(summary = "Lấy danh sách mục đã lưu / yêu thích của người dùng")
    public ResponseEntity<ApiResponse<PageResponse<Map<String, Object>>>> getMyFavorites(
            @RequestParam(defaultValue = "PLACE") String targetType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        String upperType = targetType.toUpperCase();
        Page<Favorite> favPage = favoriteRepository.findByUserUserIdAndTargetTypeOrderByCreatedAtDesc(
                userDetails.getUserId(), upperType, PageRequest.of(Math.max(0, page), Math.min(50, Math.max(1, size)))
        );
        List<Map<String, Object>> content = favPage.getContent().stream().map(f -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("favoriteId", f.getFavoriteId());
            m.put("userId", userDetails.getUserId());
            m.put("targetId", f.getTargetId());
            m.put("targetType", f.getTargetType());
            m.put("createdAt", f.getCreatedAt());
            return m;
        }).toList();

        return ResponseEntity.ok(ApiResponse.success(PageResponse.<Map<String, Object>>builder()
                .content(content)
                .pageNumber(favPage.getNumber())
                .pageSize(favPage.getSize())
                .totalElements(favPage.getTotalElements())
                .totalPages(favPage.getTotalPages())
                .isLast(favPage.isLast())
                .build()));
    }

    @GetMapping("/check")
    @Transactional(readOnly = true)
    @Operation(summary = "Kiểm tra mục đã được lưu chưa")
    public ResponseEntity<ApiResponse<Boolean>> checkFavorite(
            @RequestParam String targetId,
            @RequestParam(defaultValue = "PLACE") String targetType,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            return ResponseEntity.ok(ApiResponse.success(false));
        }
        return ResponseEntity.ok(ApiResponse.success(
                favoriteRepository.existsByUserUserIdAndTargetIdAndTargetType(
                        userDetails.getUserId(), targetId, targetType.toUpperCase()
                )
        ));
    }
}
