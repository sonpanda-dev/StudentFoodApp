package com.pandafood.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.BusinessException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.community.*;
import com.pandafood.dto.review.CommentResponse;
import com.pandafood.entity.*;
import com.pandafood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommunityService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final UniversityRepository universityRepository;
    private final CommentRepository commentRepository;
    private final InteractionRepository interactionRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final StudentProfileService studentProfileService;
    private final ObjectMapper objectMapper;

    // ==========================================
    // 1. GET COMMUNITY FEED (UC-25)
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<PostResponse> getCommunityFeed(String universityId, String placeId, String sortBy, Pageable pageable, String currentUserId) {
        Page<Post> postPage;

        if ("TRENDING".equalsIgnoreCase(sortBy)) {
            if (universityId != null && !universityId.isBlank()) {
                postPage = postRepository.findTrendingPostsByUniversity(universityId, pageable);
            } else {
                postPage = postRepository.findTrendingPosts(pageable);
            }
        } else {
            // LATEST default
            if (placeId != null && !placeId.isBlank()) {
                postPage = postRepository.findByIsActiveTrueAndRestaurantPlaceId(placeId, pageable);
            } else if (universityId != null && !universityId.isBlank()) {
                postPage = postRepository.findByIsActiveTrueAndUniversityId(universityId, pageable);
            } else {
                postPage = postRepository.findByIsActiveTrueAndUniversityIsNull(pageable);
            }
        }

        List<PostResponse> content = postPage.getContent().stream()
                .map(p -> toPostResponse(p, currentUserId))
                .collect(Collectors.toList());

        return PageResponse.<PostResponse>builder()
                .content(content)
                .pageNumber(postPage.getNumber())
                .pageSize(postPage.getSize())
                .totalElements(postPage.getTotalElements())
                .totalPages(postPage.getTotalPages())
                .isLast(postPage.isLast())
                .build();
    }

    // ==========================================
    // 2. GET POST DETAIL (UC-25)
    // ==========================================
    @Transactional(readOnly = true)
    public PostResponse getPostDetail(String postId, String currentUserId) {
        Post post = postRepository.findByPostIdAndIsActiveTrue(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));

        return toPostResponse(post, currentUserId);
    }

    // ==========================================
    // 3. CREATE POST (UC-26)
    // ==========================================
    @Transactional
    public PostResponse createPost(PostCreateRequest request, String currentUserId) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Restaurant restaurant = null;
        if (request.getPlaceId() != null && !request.getPlaceId().isBlank()) {
            restaurant = restaurantRepository.findById(request.getPlaceId()).orElse(null);
        }

        University university = null;
        if (request.getUniversityId() != null && !request.getUniversityId().isBlank()) {
            university = universityRepository.findById(request.getUniversityId()).orElse(null);
        }

        List<String> mediaList = new ArrayList<>();
        if (request.getImages() != null) {
            for (String u : request.getImages()) {
                if (u != null && !u.isBlank() && !mediaList.contains(u)) {
                    mediaList.add(u);
                }
            }
        }
        if (request.getVideoUrl() != null && !request.getVideoUrl().isBlank() && !mediaList.contains(request.getVideoUrl())) {
            mediaList.add(request.getVideoUrl());
        }
        String safeContent = request.getContent() != null ? request.getContent().trim() : "";
        if (safeContent.isEmpty() && mediaList.isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Vui lòng nhập nội dung hoặc đính kèm ảnh/video.");
        }
        String mediaJson = serializeList(mediaList);
        String postId = UUID.randomUUID().toString();

        Post post = Post.builder()
                .postId(postId)
                .user(user)
                .restaurant(restaurant)
                .university(university)
                .title(request.getTitle())
                .content(safeContent)
                .mediaUrls(mediaJson)
                .likeCount(0)
                .commentCount(0)
                .shareCount(0)
                .saveCount(0)
                .isActive(true)
                .build();

        Post savedPost = postRepository.save(post);

        // Cộng điểm thưởng Gamification cho sinh viên (+10 điểm)
        studentProfileService.awardPoints(currentUserId, 10, "POST_CREATED", "Đăng bài viết cộng đồng", postId);
        log.info("Rewarded 10 points to student {} for creating post {}", currentUserId, postId);

        return toPostResponse(savedPost, currentUserId);
    }

    // ==========================================
    // 4. UPDATE POST (UC-26)
    // ==========================================
    @Transactional
    public PostResponse updatePost(String postId, PostUpdateRequest request, String currentUserId) {
        Post post = postRepository.findByPostIdAndIsActiveTrue(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));

        if (!post.getUser().getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_NOT_AUTHOR);
        }

        if (request.getTitle() != null) {
            post.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            post.setContent(request.getContent());
        }
        if (request.getImages() != null) {
            post.setMediaUrls(serializeList(request.getImages()));
        }

        if (request.getPlaceId() != null) {
            if (request.getPlaceId().isBlank()) {
                post.setRestaurant(null);
            } else {
                Restaurant restaurant = restaurantRepository.findById(request.getPlaceId()).orElse(null);
                post.setRestaurant(restaurant);
            }
        }

        if (request.getUniversityId() != null) {
            if (request.getUniversityId().isBlank()) {
                post.setUniversity(null);
            } else {
                University university = universityRepository.findById(request.getUniversityId()).orElse(null);
                post.setUniversity(university);
            }
        }

        Post updated = postRepository.save(post);
        return toPostResponse(updated, currentUserId);
    }

    // ==========================================
    // 5. DELETE POST (UC-26)
    // ==========================================
    @Transactional
    public void deletePost(String postId, String currentUserId, boolean isAdmin) {
        Post post = postRepository.findByPostIdAndIsActiveTrue(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));

        if (!isAdmin && !post.getUser().getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_NOT_AUTHOR);
        }

        post.setIsActive(false);
        postRepository.save(post);
        log.info("Soft-deleted post {} by user {} (admin: {})", postId, currentUserId, isAdmin);
    }

    // ==========================================
    // 6. GET VIDEO REELS FEED (UC-27)
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<PostResponse> getVideoReelsFeed(String universityId, Pageable pageable, String currentUserId) {
        Page<Post> videoPage;

        if (universityId != null && !universityId.isBlank()) {
            videoPage = postRepository.findByIsActiveTrueAndVideoUrlIsNotNullAndUniversityId(universityId, pageable);
        } else {
            videoPage = postRepository.findByIsActiveTrueAndVideoUrlIsNotNull(pageable);
        }

        List<PostResponse> content = videoPage.getContent().stream()
                .map(p -> toPostResponse(p, currentUserId))
                .collect(Collectors.toList());

        return PageResponse.<PostResponse>builder()
                .content(content)
                .pageNumber(videoPage.getNumber())
                .pageSize(videoPage.getSize())
                .totalElements(videoPage.getTotalElements())
                .totalPages(videoPage.getTotalPages())
                .isLast(videoPage.isLast())
                .build();
    }

    // ==========================================
    // 7. CREATE VIDEO POST (UC-28)
    // ==========================================
    @Transactional
    public PostResponse createVideoPost(VideoCreateRequest request, String currentUserId) {
        if (request.getVideoUrl() == null || request.getVideoUrl().isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_MEDIA_URL);
        }

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Restaurant restaurant = null;
        if (request.getPlaceId() != null && !request.getPlaceId().isBlank()) {
            restaurant = restaurantRepository.findById(request.getPlaceId()).orElse(null);
        }

        University university = null;
        if (request.getUniversityId() != null && !request.getUniversityId().isBlank()) {
            university = universityRepository.findById(request.getUniversityId()).orElse(null);
        }

        String postId = UUID.randomUUID().toString();
        List<String> images = new ArrayList<>();
        if (request.getThumbnailUrl() != null && !request.getThumbnailUrl().isBlank()) {
            images.add(request.getThumbnailUrl());
        }

        Post post = Post.builder()
                .postId(postId)
                .user(user)
                .restaurant(restaurant)
                .university(university)
                .title(request.getTitle())
                .content(request.getContent() != null ? request.getContent() : "")
                .videoUrl(request.getVideoUrl())
                .thumbnailUrl(request.getThumbnailUrl())
                .mediaUrls(serializeList(images))
                .likeCount(0)
                .commentCount(0)
                .shareCount(0)
                .saveCount(0)
                .isActive(true)
                .build();

        Post saved = postRepository.save(post);

        // Cộng +15 điểm thưởng tích lũy cho video review ngắn
        studentProfileService.awardPoints(currentUserId, 15, "VIDEO_POST_CREATED", "Đăng video review ẩm thực", postId);
        log.info("Rewarded 15 points to student {} for video post {}", currentUserId, postId);

        return toPostResponse(saved, currentUserId);
    }

    // ==========================================
    // 8. TOGGLE LIKE POST
    // ==========================================
    @Transactional
    public ActionToggleResponse toggleLikePost(String postId, String currentUserId) {
        Post post = postRepository.findByPostIdAndIsActiveTrue(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Optional<Interaction> existing = interactionRepository.findByUserUserIdAndRefIdAndRefTypeAndInteractionType(
                currentUserId, postId, "POST", "LIKE"
        );

        boolean isLiked;
        if (existing.isPresent()) {
            interactionRepository.delete(existing.get());
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
            isLiked = false;
        } else {
            Interaction interaction = Interaction.builder()
                    .interactionId(UUID.randomUUID().toString())
                    .user(user)
                    .refId(postId)
                    .refType("POST")
                    .interactionType("LIKE")
                    .createdAt(Instant.now())
                    .build();
            interactionRepository.save(interaction);
            post.setLikeCount(post.getLikeCount() + 1);
            isLiked = true;
        }

        postRepository.save(post);

        return ActionToggleResponse.builder()
                .isLiked(isLiked)
                .likeCount(post.getLikeCount())
                .build();
    }

    // ==========================================
    // 9. TOGGLE SAVE POST
    // ==========================================
    @Transactional
    public ActionToggleResponse toggleSavePost(String postId, String currentUserId) {
        Post post = postRepository.findByPostIdAndIsActiveTrue(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Optional<Interaction> existing = interactionRepository.findByUserUserIdAndRefIdAndRefTypeAndInteractionType(
                currentUserId, postId, "POST", "SAVE"
        );

        boolean isSaved;
        if (existing.isPresent()) {
            interactionRepository.delete(existing.get());
            post.setSaveCount(Math.max(0, post.getSaveCount() - 1));
            isSaved = false;
        } else {
            Interaction interaction = Interaction.builder()
                    .interactionId(UUID.randomUUID().toString())
                    .user(user)
                    .refId(postId)
                    .refType("POST")
                    .interactionType("SAVE")
                    .createdAt(Instant.now())
                    .build();
            interactionRepository.save(interaction);
            post.setSaveCount(post.getSaveCount() + 1);
            isSaved = true;
        }

        postRepository.save(post);

        return ActionToggleResponse.builder()
                .isSaved(isSaved)
                .saveCount(post.getSaveCount())
                .build();
    }

    // ==========================================
    // 10. SHARE POST (UC-30)
    // ==========================================
    @Transactional
    public ShareResponse sharePost(String postId) {
        Post post = postRepository.findByPostIdAndIsActiveTrue(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));

        post.setShareCount(post.getShareCount() + 1);
        postRepository.save(post);

        return ShareResponse.builder()
                .shareUrl("pandafood://community/posts/" + postId)
                .shareCount(post.getShareCount())
                .build();
    }

    // ==========================================
    // 11. GET POST COMMENTS (UC-29)
    // ==========================================
    @Transactional(readOnly = true)
    public List<CommentResponse> getPostComments(String postId) {
        postRepository.findByPostIdAndIsActiveTrue(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));

        List<Comment> rootComments = commentRepository
                .findByTargetIdAndTargetTypeAndParentCommentIsNullAndDeletedFalseOrderByCreatedAtAsc(postId, "POST");

        return rootComments.stream()
                .map(this::buildCommentHierarchy)
                .collect(Collectors.toList());
    }

    // ==========================================
    // 12. CREATE POST COMMENT (UC-29)
    // ==========================================
    @Transactional
    public CommentResponse createPostComment(String postId, PostCommentCreateRequest request, String currentUserId) {
        Post post = postRepository.findByPostIdAndIsActiveTrue(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));

        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.COMMENT_CONTENT_EMPTY);
        }

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Comment parentComment = null;
        int depth = 0;
        User replyToUser = null;

        if (request.getParentCommentId() != null && !request.getParentCommentId().isBlank()) {
            parentComment = commentRepository.findById(request.getParentCommentId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));

            depth = Math.min(2, parentComment.getDepth() + 1);
        }

        if (request.getReplyToUserId() != null && !request.getReplyToUserId().isBlank()) {
            replyToUser = userRepository.findById(request.getReplyToUserId()).orElse(null);
        } else if (parentComment != null) {
            replyToUser = parentComment.getUser();
        }

        Comment comment = Comment.builder()
                .commentId(UUID.randomUUID().toString())
                .targetId(postId)
                .targetType("POST")
                .user(user)
                .parentComment(parentComment)
                .replyToUser(replyToUser)
                .content(request.getContent().trim())
                .depth(depth)
                .likeCount(0)
                .deleted(false)
                .build();

        Comment saved = commentRepository.save(comment);

        post.setCommentCount(post.getCommentCount() + 1);
        postRepository.save(post);

        return buildCommentHierarchy(saved);
    }

    // ==========================================
    // 13. GET USER POSTS (PROFILE)
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<PostResponse> getUserPosts(String userId, Pageable pageable, String currentUserId) {
        if (!userRepository.existsById(userId)) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        Page<Post> postPage = postRepository.findByUserUserIdAndIsActiveTrue(userId, pageable);

        List<PostResponse> content = postPage.getContent().stream()
                .map(p -> toPostResponse(p, currentUserId))
                .collect(Collectors.toList());

        return PageResponse.<PostResponse>builder()
                .content(content)
                .pageNumber(postPage.getNumber())
                .pageSize(postPage.getSize())
                .totalElements(postPage.getTotalElements())
                .totalPages(postPage.getTotalPages())
                .isLast(postPage.isLast())
                .build();
    }

    // ==========================================
    // 14. GET SAVED POSTS
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<PostResponse> getSavedPosts(String currentUserId, Pageable pageable) {
        Page<Interaction> saveInteractions = interactionRepository
                .findByUserUserIdAndRefTypeAndInteractionTypeOrderByCreatedAtDesc(
                        currentUserId, "POST", "SAVE", pageable
                );

        List<String> postIds = saveInteractions.getContent().stream()
                .map(Interaction::getRefId)
                .collect(Collectors.toList());

        if (postIds.isEmpty()) {
            return PageResponse.<PostResponse>builder()
                    .content(Collections.emptyList())
                    .pageNumber(pageable.getPageNumber())
                    .pageSize(pageable.getPageSize())
                    .totalElements(0L)
                    .totalPages(0)
                    .isLast(true)
                    .build();
        }

        List<Post> posts = postRepository.findAllById(postIds).stream()
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .collect(Collectors.toList());

        // Duy trì đúng thứ tự lưu
        Map<String, Post> postMap = posts.stream()
                .collect(Collectors.toMap(Post::getPostId, p -> p));

        List<PostResponse> content = new ArrayList<>();
        for (String id : postIds) {
            Post p = postMap.get(id);
            if (p != null) {
                PostResponse resp = toPostResponse(p, currentUserId);
                resp.setIsSaved(true);
                content.add(resp);
            }
        }

        return PageResponse.<PostResponse>builder()
                .content(content)
                .pageNumber(saveInteractions.getNumber())
                .pageSize(saveInteractions.getSize())
                .totalElements(saveInteractions.getTotalElements())
                .totalPages(saveInteractions.getTotalPages())
                .isLast(saveInteractions.isLast())
                .build();
    }

    // ==========================================
    // HELPER MAPPERS
    // ==========================================
    private PostResponse toPostResponse(Post p, String currentUserId) {
        boolean isLiked = false;
        boolean isSaved = false;

        if (currentUserId != null && !currentUserId.isBlank()) {
            isLiked = interactionRepository.existsByUserUserIdAndRefIdAndRefTypeAndInteractionType(
                    currentUserId, p.getPostId(), "POST", "LIKE"
            );
            isSaved = interactionRepository.existsByUserUserIdAndRefIdAndRefTypeAndInteractionType(
                    currentUserId, p.getPostId(), "POST", "SAVE"
            );
        }

        String authorName = p.getUser() != null ? p.getUser().getFullName() : "Ẩn danh";
        String authorAvatar = p.getUser() != null ? p.getUser().getAvatarUrl() : null;

        String locationName = null;
        String placeId = null;
        if (p.getRestaurant() != null) {
            placeId = p.getRestaurant().getPlaceId();
            locationName = p.getRestaurant().getName();
        }

        String universityId = null;
        String universityName = null;
        String universityShortName = null;
        if (p.getUniversity() != null) {
            universityId = p.getUniversity().getId();
            universityName = p.getUniversity().getName();
            universityShortName = p.getUniversity().getShortName();
        }

        List<String> images = parseJsonList(p.getMediaUrls());
        String resolvedVideoUrl = p.getVideoUrl();
        if (resolvedVideoUrl == null || resolvedVideoUrl.isBlank()) {
            resolvedVideoUrl = images.stream()
                    .filter(this::isVideoUrl)
                    .findFirst()
                    .orElse(null);
        }

        return PostResponse.builder()
                .postId(p.getPostId())
                .userId(p.getUser() != null ? p.getUser().getUserId() : null)
                .authorName(authorName)
                .authorAvatar(authorAvatar)
                .userBadge("Thành viên PandaFood")
                .title(p.getTitle())
                .content(p.getContent())
                .images(images)
                .videoUrl(resolvedVideoUrl)
                .thumbnailUrl(p.getThumbnailUrl())
                .placeId(placeId)
                .locationName(locationName)
                .universityId(universityId)
                .universityName(universityName)
                .universityShortName(universityShortName)
                .likeCount(p.getLikeCount() != null ? p.getLikeCount() : 0)
                .commentCount(p.getCommentCount() != null ? p.getCommentCount() : 0)
                .shareCount(p.getShareCount() != null ? p.getShareCount() : 0)
                .saveCount(p.getSaveCount() != null ? p.getSaveCount() : 0)
                .isLiked(isLiked)
                .isSaved(isSaved)
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }

    private CommentResponse buildCommentHierarchy(Comment c) {
        List<Comment> childEntities = commentRepository
                .findByParentCommentCommentIdAndDeletedFalseOrderByCreatedAtAsc(c.getCommentId());

        List<CommentResponse> replies = childEntities.stream()
                .map(this::buildCommentHierarchy)
                .collect(Collectors.toList());

        CommentResponse.AuthorSummary author = CommentResponse.AuthorSummary.builder()
                .userId(c.getUser() != null ? c.getUser().getUserId() : null)
                .fullName(c.getUser() != null ? c.getUser().getFullName() : "Ẩn danh")
                .avatarUrl(c.getUser() != null ? c.getUser().getAvatarUrl() : null)
                .build();

        return CommentResponse.builder()
                .commentId(c.getCommentId())
                .targetId(c.getTargetId())
                .author(author)
                .content(c.getContent())
                .depth(c.getDepth())
                .replyToUserId(c.getReplyToUser() != null ? c.getReplyToUser().getUserId() : null)
                .replyToUserName(c.getReplyToUser() != null ? c.getReplyToUser().getFullName() : null)
                .likeCount(c.getLikeCount())
                .createdAt(c.getCreatedAt())
                .replies(replies)
                .build();
    }

    private String serializeList(List<String> list) {
        if (list == null || list.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return null;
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

    private boolean isVideoUrl(String url) {
        if (url == null || url.isBlank()) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        int q = lower.indexOf('?');
        String clean = q >= 0 ? lower.substring(0, q) : lower;
        return clean.endsWith(".mp4")
                || clean.endsWith(".mov")
                || clean.endsWith(".mkv")
                || clean.endsWith(".webm")
                || clean.endsWith(".3gp")
                || clean.contains("/videos/")
                || clean.contains("/video/upload/");
    }
}
