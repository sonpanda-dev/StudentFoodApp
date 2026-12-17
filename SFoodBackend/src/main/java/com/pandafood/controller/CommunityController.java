package com.pandafood.controller;

import com.pandafood.common.ApiResponse;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.community.*;
import com.pandafood.dto.review.CommentResponse;
import com.pandafood.security.CustomUserDetails;
import com.pandafood.service.CommunityService;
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
@RequestMapping("/api/v1/community")
@RequiredArgsConstructor
@Tag(name = "Community & Social Video (Bảng tin sinh viên, Video ngắn Reels, Bình luận, Tương tác)")
public class CommunityController {

    private final CommunityService communityService;

    // ==========================================
    // 1. GET COMMUNITY FEED (UC-25)
    // ==========================================
    @GetMapping("/posts")
    @Operation(summary = "Lấy bảng tin cộng đồng (Phân trang, lọc trường ĐH, quán ăn, sắp xếp LATEST/TRENDING)")
    public ResponseEntity<ApiResponse<PageResponse<PostResponse>>> getCommunityFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String universityId,
            @RequestParam(required = false) String placeId,
            @RequestParam(defaultValue = "LATEST") String sortBy,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        PageResponse<PostResponse> response = communityService.getCommunityFeed(universityId, placeId, sortBy, pageable, currentUserId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 2. GET POST DETAIL (UC-25)
    // ==========================================
    @GetMapping("/posts/{postId}")
    @Operation(summary = "Xem thông tin chi tiết bài viết cộng đồng")
    public ResponseEntity<ApiResponse<PostResponse>> getPostDetail(
            @PathVariable String postId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        PostResponse response = communityService.getPostDetail(postId, currentUserId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 3. CREATE POST (UC-26)
    // ==========================================
    @PostMapping("/posts")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Đăng bài viết cộng đồng mới kèm hình ảnh & thẻ quán ăn (Cộng +10 điểm thưởng)")
    public ResponseEntity<ApiResponse<PostResponse>> createPost(
            @Valid @RequestBody PostCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        PostResponse response = communityService.createPost(request, userDetails.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Đăng bài viết cộng đồng thành công.", response));
    }

    // ==========================================
    // 4. UPDATE POST (UC-26)
    // ==========================================
    @PutMapping("/posts/{postId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Chỉnh sửa bài viết cộng đồng của chính mình")
    public ResponseEntity<ApiResponse<PostResponse>> updatePost(
            @PathVariable String postId,
            @Valid @RequestBody PostUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        PostResponse response = communityService.updatePost(postId, request, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok("Cập nhật bài viết thành công.", response));
    }

    // ==========================================
    // 5. DELETE POST (UC-26)
    // ==========================================
    @DeleteMapping("/posts/{postId}")
    @Operation(summary = "Xóa bài viết cộng đồng (Tác giả hoặc Quản trị viên)")
    public ResponseEntity<ApiResponse<Void>> deletePost(
            @PathVariable String postId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        boolean isAdmin = userDetails != null && userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        communityService.deletePost(postId, userDetails != null ? userDetails.getUserId() : null, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok("Xóa bài viết thành công.", null));
    }

    // ==========================================
    // 6. GET VIDEO REELS FEED (UC-27)
    // ==========================================
    @GetMapping("/videos")
    @Operation(summary = "Lấy bảng tin video ngắn ẩm thực dạng Reels cuộn dọc toàn màn hình")
    public ResponseEntity<ApiResponse<PageResponse<PostResponse>>> getVideoReelsFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String universityId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        PageResponse<PostResponse> response = communityService.getVideoReelsFeed(universityId, pageable, currentUserId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 7. CREATE VIDEO POST (UC-28)
    // ==========================================
    @PostMapping("/videos")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Đăng tải video ngắn ẩm thực review món ăn (<60s) (Cộng +15 điểm thưởng)")
    public ResponseEntity<ApiResponse<PostResponse>> createVideoPost(
            @Valid @RequestBody VideoCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        PostResponse response = communityService.createVideoPost(request, userDetails.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Đăng tải video ngắn thành công.", response));
    }

    // ==========================================
    // 8. TOGGLE LIKE POST
    // ==========================================
    @PostMapping("/posts/{postId}/like")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Thích hoặc Bỏ thích bài viết / video cộng đồng")
    public ResponseEntity<ApiResponse<ActionToggleResponse>> toggleLikePost(
            @PathVariable String postId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ActionToggleResponse response = communityService.toggleLikePost(postId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 9. TOGGLE SAVE POST
    // ==========================================
    @PostMapping("/posts/{postId}/save")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Lưu hoặc Bỏ lưu bài viết vào bộ sưu tập cá nhân")
    public ResponseEntity<ApiResponse<ActionToggleResponse>> toggleSavePost(
            @PathVariable String postId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ActionToggleResponse response = communityService.toggleSavePost(postId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 10. SHARE POST (UC-30)
    // ==========================================
    @PostMapping("/posts/{postId}/share")
    @Operation(summary = "Chia sẻ bài viết & lấy deep link chia sẻ (Tăng shareCount)")
    public ResponseEntity<ApiResponse<ShareResponse>> sharePost(
            @PathVariable String postId
    ) {
        ShareResponse response = communityService.sharePost(postId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 11. GET POST COMMENTS (UC-29)
    // ==========================================
    @GetMapping("/posts/{postId}/comments")
    @Operation(summary = "Lấy danh sách bình luận phân tầng trên bài viết (Cấu trúc cây 3 cấp)")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getPostComments(
            @PathVariable String postId
    ) {
        List<CommentResponse> response = communityService.getPostComments(postId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 12. CREATE POST COMMENT (UC-29)
    // ==========================================
    @PostMapping("/posts/{postId}/comments")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Gửi bình luận mới hoặc phản hồi bình luận trên bài viết (depth <= 2)")
    public ResponseEntity<ApiResponse<CommentResponse>> createPostComment(
            @PathVariable String postId,
            @Valid @RequestBody PostCommentCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        CommentResponse response = communityService.createPostComment(postId, request, userDetails.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Gửi bình luận thành công.", response));
    }

    // ==========================================
    // 13. GET USER POSTS (PROFILE)
    // ==========================================
    @GetMapping("/users/{userId}/posts")
    @Operation(summary = "Lấy danh sách bài viết theo tác giả (Trang cá nhân sinh viên)")
    public ResponseEntity<ApiResponse<PageResponse<PostResponse>>> getUserPosts(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserId = userDetails != null ? userDetails.getUserId() : null;
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        PageResponse<PostResponse> response = communityService.getUserPosts(userId, pageable, currentUserId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ==========================================
    // 14. GET SAVED POSTS
    // ==========================================
    @GetMapping("/posts/saved")
    @PreAuthorize("hasAnyRole('STUDENT', 'OWNER', 'ADMIN')")
    @Operation(summary = "Lấy danh sách bài viết sinh viên đã lưu vào mục yêu thích")
    public ResponseEntity<ApiResponse<PageResponse<PostResponse>>> getSavedPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        Pageable pageable = PageRequest.of(page, size);
        PageResponse<PostResponse> response = communityService.getSavedPosts(userDetails.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}
