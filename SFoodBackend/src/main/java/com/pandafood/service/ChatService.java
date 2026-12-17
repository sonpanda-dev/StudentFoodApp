package com.pandafood.service;

import com.pandafood.common.BusinessException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.chat.*;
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
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final ConversationRepository conversationRepository;
    private final ConversationMemberRepository conversationMemberRepository;
    private final UserRepository userRepository;
    private final FoodieSquadRepository foodieSquadRepository;
    private final FoodieSquadMemberRepository foodieSquadMemberRepository;
    private final SimpMessagingTemplate messagingTemplate;

    // ==========================================
    // 1. GET INBOX CONVERSATIONS (UC-40)
    // ==========================================
    @Transactional(readOnly = true)
    public List<ChatPreviewResponse> getConversations(String currentUserId) {
        LinkedHashSet<String> convIds = new LinkedHashSet<>();
        for (ConversationMember cm : conversationMemberRepository.findByUserId(currentUserId)) {
            convIds.add(cm.getConversationId());
        }
        convIds.addAll(chatMessageRepository.findDistinctConversationIdsByUserId(currentUserId));

        List<ChatPreviewResponse> previews = new ArrayList<>();
        for (String convId : convIds) {
            ChatPreviewResponse preview = buildConversationPreviewAuto(convId, currentUserId);
            if (preview != null) {
                previews.add(preview);
            }
        }

        previews.sort((a, b) -> {
            long t1 = a.getLastMessageTimestamp() != null ? a.getLastMessageTimestamp() : 0L;
            long t2 = b.getLastMessageTimestamp() != null ? b.getLastMessageTimestamp() : 0L;
            return Long.compare(t2, t1);
        });

        return previews;
    }

    // ==========================================
    // 2. CREATE OR GET 1-1 CONVERSATION (UC-38)
    // ==========================================
    @Transactional
    public ChatPreviewResponse createOrGetConversation(String recipientId, String currentUserId) {
        if (recipientId == null || recipientId.isBlank() || recipientId.equals(currentUserId)) {
            throw new BusinessException(ErrorCode.CANNOT_CHAT_WITH_SELF);
        }

        if (!userRepository.existsById(recipientId)) {
            throw new BusinessException(ErrorCode.RECIPIENT_NOT_FOUND);
        }

        String convId = generateConversationId(currentUserId, recipientId);
        ensureDirectConversation(convId, currentUserId, recipientId);

        ChatPreviewResponse preview = buildDirectPreview(convId, currentUserId, recipientId);
        if (preview == null) {
            User partner = userRepository.findById(recipientId).orElse(null);
            String partnerName = partner != null ? partner.getFullName() : "Người dùng";
            String partnerAvatar = partner != null ? partner.getAvatarUrl() : null;
            String partnerUni = (partner != null && partner.getUniversity() != null) ? partner.getUniversity().getShortName() : null;

            preview = ChatPreviewResponse.builder()
                    .conversationId(convId)
                    .partnerId(recipientId)
                    .partnerName(partnerName)
                    .partnerAvatar(partnerAvatar)
                    .partnerUniversity(partnerUni)
                    .lastMessage("Bắt đầu cuộc trò chuyện mới")
                    .lastMessageTimestamp(System.currentTimeMillis())
                    .unreadCount(0)
                    .build();
        }
        return preview;
    }

    // ==========================================
    // 3. GET CONVERSATION DETAIL
    // ==========================================
    @Transactional(readOnly = true)
    public ChatPreviewResponse getConversationDetail(String conversationId, String currentUserId) {
        if (!isConversationMember(conversationId, currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_NOT_CONVERSATION_MEMBER);
        }
        ChatPreviewResponse preview = buildConversationPreviewAuto(conversationId, currentUserId);
        if (preview != null) {
            return preview;
        }
        throw new BusinessException(ErrorCode.CONVERSATION_NOT_FOUND);
    }

    // ==========================================
    // 4. GET MESSAGES (UC-40)
    // ==========================================
    @Transactional(readOnly = true)
    public PageResponse<ChatMessageResponse> getMessages(String conversationId, Pageable pageable, String currentUserId) {
        if (!isConversationMember(conversationId, currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_NOT_CONVERSATION_MEMBER);
        }

        Page<ChatMessage> page = chatMessageRepository.findByConversationIdOrderByCreatedAtDesc(conversationId, pageable);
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

    // ==========================================
    // 5. SEND MESSAGE (UC-38)
    // ==========================================
    @Transactional
    public ChatMessageResponse sendMessage(String conversationId, SendMessageRequest request, String currentUserId) {
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.MESSAGE_CONTENT_EMPTY);
        }

        String receiverId = request.getReceiverId();
        if ((receiverId == null || receiverId.isBlank()) && conversationId.startsWith("conv_")) {
            receiverId = extractPartnerId(conversationId, currentUserId);
        }
        if ((receiverId == null || receiverId.isBlank())) {
            List<ConversationMember> members = conversationMemberRepository.findByConversationId(conversationId);
            for (ConversationMember cm : members) {
                if (!cm.getUserId().equals(currentUserId)) {
                    receiverId = cm.getUserId();
                    break;
                }
            }
        }

        String effectiveConvId = conversationId;
        if (conversationId.startsWith("conv_") && conversationId.length() > 36 && receiverId != null) {
            effectiveConvId = generateConversationId(currentUserId, receiverId);
        }

        if (receiverId != null && !receiverId.isBlank()) {
            ensureDirectConversation(effectiveConvId, currentUserId, receiverId);
        } else if (!conversationRepository.existsById(effectiveConvId)) {
            conversationRepository.save(Conversation.builder()
                    .conversationId(effectiveConvId.length() > 36 ? effectiveConvId.substring(0, 36) : effectiveConvId)
                    .type("DIRECT")
                    .build());
            ensureMember(effectiveConvId, currentUserId, "MEMBER");
        }

        String messageId = UUID.randomUUID().toString();
        ChatMessage msg = ChatMessage.builder()
                .messageId(messageId)
                .conversationId(effectiveConvId)
                .senderId(currentUserId)
                .receiverId(receiverId)
                .content(request.getContent().trim())
                .type(request.getType() != null ? request.getType().toUpperCase() : "TEXT")
                .read(false)
                .createdAt(Instant.now())
                .build();

        ChatMessage saved = chatMessageRepository.save(msg);
        conversationRepository.findById(effectiveConvId).ifPresent(conv -> {
            conv.setLastMessageId(saved.getMessageId());
            conv.setLastMessageAt(saved.getCreatedAt());
            conversationRepository.save(conv);
        });
        touchMemberRead(effectiveConvId, currentUserId);
        log.info("Sent message {} in conversation {} from {}", messageId, effectiveConvId, currentUserId);

        ChatMessageResponse response = toChatMessageResponse(saved);
        try {
            if (messagingTemplate != null) {
                messagingTemplate.convertAndSend("/topic/conversations." + conversationId, response);
                if (!conversationId.equals(effectiveConvId)) {
                    messagingTemplate.convertAndSend("/topic/conversations." + effectiveConvId, response);
                }
                if (receiverId != null) {
                    messagingTemplate.convertAndSendToUser(receiverId, "/queue/messages", response);
                }
            }
        } catch (Exception ex) {
            log.warn("WebSocket dispatch failed: {}", ex.getMessage());
        }
        return response;
    }

    // ==========================================
    // 6. MARK AS READ (UC-40)
    // ==========================================
    @Transactional
    public ReadReceiptResponse markAsRead(String conversationId, String currentUserId) {
        int updated = chatMessageRepository.markConversationAsRead(conversationId, currentUserId);
        touchMemberRead(conversationId, currentUserId);

        ReadReceiptResponse receipt = ReadReceiptResponse.builder()
                .conversationId(conversationId)
                .readByUserId(currentUserId)
                .readAt(Instant.now())
                .updatedCount(updated)
                .build();
        try {
            if (messagingTemplate != null) {
                messagingTemplate.convertAndSend("/topic/conversations." + conversationId + ".read", receipt);
            }
        } catch (Exception ex) {
            log.warn("WebSocket read receipt dispatch failed: {}", ex.getMessage());
        }
        return receipt;
    }

    // ==========================================
    // 7. DELETE CONVERSATION
    // ==========================================
    @Transactional
    public void deleteConversation(String conversationId, String currentUserId) {
        if (!isConversationMember(conversationId, currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_NOT_CONVERSATION_MEMBER);
        }
        List<ChatMessage> messages = chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
        chatMessageRepository.deleteAll(messages);
        conversationMemberRepository.deleteByConversationId(conversationId);
        if (conversationRepository.existsById(conversationId)) {
            conversationRepository.deleteById(conversationId);
        }
        log.info("Deleted conversation {} by user {}", conversationId, currentUserId);
    }

    // ==========================================
    // 8. CONVERSATION MEMBERS (conversation_members)
    // ==========================================
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getConversationMembers(String conversationId, String currentUserId) {
        if (!isConversationMember(conversationId, currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_NOT_CONVERSATION_MEMBER);
        }
        return conversationMemberRepository.findByConversationId(conversationId).stream().map(cm -> {
            User u = cm.getUser() != null ? cm.getUser() : userRepository.findById(cm.getUserId()).orElse(null);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("conversationId", cm.getConversationId());
            m.put("userId", cm.getUserId());
            m.put("fullName", u != null ? u.getFullName() : "Người dùng");
            m.put("avatarUrl", u != null ? u.getAvatarUrl() : null);
            m.put("role", cm.getRole());
            m.put("lastReadAt", cm.getLastReadAt());
            m.put("joinedAt", cm.getJoinedAt());
            return m;
        }).toList();
    }

    @Transactional
    public Map<String, Object> addConversationMember(String conversationId, String targetUserId, String currentUserId) {
        if (!isConversationMember(conversationId, currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN_NOT_CONVERSATION_MEMBER);
        }
        if (!userRepository.existsById(targetUserId)) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        ensureMember(conversationId, targetUserId, "MEMBER");
        return Map.of("conversationId", conversationId, "userId", targetUserId, "added", true);
    }

    // ==========================================
    // 9. GET SQUAD MESSAGES (UC-39)
    // ==========================================
    @Transactional
    public PageResponse<ChatMessageResponse> getSquadMessages(String squadId, Pageable pageable, String currentUserId) {
        FoodieSquad squad = foodieSquadRepository.findById(squadId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SQUAD_NOT_FOUND));

        if (!foodieSquadMemberRepository.existsBySquadIdAndUserId(squadId, currentUserId)) {
            throw new BusinessException(ErrorCode.NOT_IN_SQUAD);
        }

        String convId = ensureSquadConversation(squad, currentUserId);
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

    // ==========================================
    // 10. SEND SQUAD MESSAGE (UC-39)
    // ==========================================
    @Transactional
    public ChatMessageResponse sendSquadMessage(String squadId, SendMessageRequest request, String currentUserId) {
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.MESSAGE_CONTENT_EMPTY);
        }

        FoodieSquad squad = foodieSquadRepository.findById(squadId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SQUAD_NOT_FOUND));

        if (!foodieSquadMemberRepository.existsBySquadIdAndUserId(squadId, currentUserId)) {
            throw new BusinessException(ErrorCode.NOT_IN_SQUAD);
        }

        String convId = ensureSquadConversation(squad, currentUserId);
        String messageId = UUID.randomUUID().toString();
        ChatMessage msg = ChatMessage.builder()
                .messageId(messageId)
                .conversationId(convId)
                .senderId(currentUserId)
                .receiverId(null)
                .content(request.getContent().trim())
                .type(request.getType() != null ? request.getType().toUpperCase() : "TEXT")
                .read(true)
                .createdAt(Instant.now())
                .build();

        ChatMessage saved = chatMessageRepository.save(msg);
        touchMemberRead(convId, currentUserId);

        ChatMessageResponse response = toChatMessageResponse(saved);
        try {
            if (messagingTemplate != null) {
                messagingTemplate.convertAndSend("/topic/squads." + squadId, response);
            }
        } catch (Exception ex) {
            log.warn("WebSocket squad dispatch failed: {}", ex.getMessage());
        }
        return response;
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================
    private String generateConversationId(String u1, String u2) {
        String first = (u1.compareTo(u2) < 0) ? u1 : u2;
        String second = (u1.compareTo(u2) < 0) ? u2 : u1;
        return UUID.nameUUIDFromBytes(("direct:" + first + ":" + second).getBytes(StandardCharsets.UTF_8)).toString();
    }

    private String generateSquadConversationId(String squadId) {
        return UUID.nameUUIDFromBytes(("squad:" + squadId).getBytes(StandardCharsets.UTF_8)).toString();
    }

    private void ensureDirectConversation(String convId, String userA, String userB) {
        if (!conversationRepository.existsById(convId)) {
            conversationRepository.save(Conversation.builder()
                    .conversationId(convId)
                    .type("DIRECT")
                    .build());
        }
        ensureMember(convId, userA, "MEMBER");
        ensureMember(convId, userB, "MEMBER");
    }

    private String ensureSquadConversation(FoodieSquad squad, String currentUserId) {
        Optional<Conversation> existing = conversationRepository.findByRefId(squad.getSquadId());
        String convId = existing.map(Conversation::getConversationId)
                .orElseGet(() -> generateSquadConversationId(squad.getSquadId()));

        if (existing.isEmpty() && !conversationRepository.existsById(convId)) {
            conversationRepository.save(Conversation.builder()
                    .conversationId(convId)
                    .type("GROUP")
                    .title(squad.getName())
                    .refId(squad.getSquadId())
                    .build());
        }
        String role = (squad.getCreator() != null && currentUserId.equals(squad.getCreator().getUserId()))
                ? "ADMIN" : "MEMBER";
        ensureMember(convId, currentUserId, role);
        return convId;
    }

    private void ensureMember(String convId, String userId, String role) {
        if (convId == null || userId == null || userId.isBlank()) return;
        if (!conversationMemberRepository.existsByConversationIdAndUserId(convId, userId)) {
            conversationMemberRepository.save(ConversationMember.builder()
                    .conversationId(convId)
                    .userId(userId)
                    .role(role)
                    .joinedAt(Instant.now())
                    .build());
        }
    }

    private void touchMemberRead(String convId, String userId) {
        conversationMemberRepository.findByConversationIdAndUserId(convId, userId).ifPresent(cm -> {
            cm.setLastReadAt(Instant.now());
            conversationMemberRepository.save(cm);
        });
    }

    private boolean isConversationMember(String conversationId, String currentUserId) {
        if (conversationMemberRepository.existsByConversationIdAndUserId(conversationId, currentUserId)) {
            return true;
        }
        if (conversationId.startsWith("conv_")) {
            return extractPartnerId(conversationId, currentUserId) != null;
        }
        return false;
    }

    private String extractPartnerId(String convId, String currentUserId) {
        if (!convId.startsWith("conv_")) return null;
        String[] parts = convId.substring(5).split("_");
        if (parts.length != 2) return null;
        if (parts[0].equals(currentUserId)) return parts[1];
        if (parts[1].equals(currentUserId)) return parts[0];
        return null;
    }

    private ChatPreviewResponse buildConversationPreviewAuto(String convId, String currentUserId) {
        Conversation conv = conversationRepository.findById(convId).orElse(null);
        if (conv != null && "GROUP".equalsIgnoreCase(conv.getType())) {
            // Không trộn phòng chat nhóm tạm thời của kèo FoodBuddy vào hộp thư chat 1-1
            if (conv.getTitle() != null && conv.getTitle().startsWith("Kèo ")) {
                return null;
            }
            Optional<ChatMessage> latest = chatMessageRepository.findFirstByConversationIdOrderByCreatedAtDesc(convId);
            String lastMessage = latest.map(ChatMessage::getContent).orElse("Nhóm trò chuyện mới");
            Long lastTimestamp = latest.map(m -> m.getCreatedAt().toEpochMilli())
                    .orElse(conv.getUpdatedAt() != null ? conv.getUpdatedAt().toEpochMilli() : System.currentTimeMillis());

            return ChatPreviewResponse.builder()
                    .conversationId(convId)
                    .partnerId(conv.getRefId())
                    .partnerName(conv.getTitle() != null ? conv.getTitle() : "Hội nhóm ẩm thực")
                    .lastMessage(lastMessage)
                    .lastMessageTimestamp(lastTimestamp)
                    .unreadCount(0)
                    .build();
        }

        String partnerId = null;
        for (ConversationMember cm : conversationMemberRepository.findByConversationId(convId)) {
            if (!cm.getUserId().equals(currentUserId)) {
                partnerId = cm.getUserId();
                break;
            }
        }
        if (partnerId == null && convId.startsWith("conv_")) {
            partnerId = extractPartnerId(convId, currentUserId);
        }
        if (partnerId == null) return null;
        return buildDirectPreview(convId, currentUserId, partnerId);
    }

    private ChatPreviewResponse buildDirectPreview(String convId, String currentUserId, String partnerId) {
        User partner = userRepository.findById(partnerId).orElse(null);
        if (partner == null) return null;

        String partnerName = partner.getFullName() != null ? partner.getFullName() : partner.getUsername();
        String partnerAvatar = partner.getAvatarUrl();
        String partnerUni = partner.getUniversity() != null ? partner.getUniversity().getShortName() : "Sinh viên";

        Optional<ChatMessage> latest = chatMessageRepository.findFirstByConversationIdOrderByCreatedAtDesc(convId);
        String lastMessage = latest.map(ChatMessage::getContent).orElse("Bắt đầu cuộc trò chuyện mới");
        Long lastTimestamp = latest.map(m -> m.getCreatedAt().toEpochMilli()).orElse(System.currentTimeMillis());
        int unreadCount = (int) chatMessageRepository.countByConversationIdAndReceiverIdAndReadFalse(convId, currentUserId);

        return ChatPreviewResponse.builder()
                .conversationId(convId)
                .partnerId(partnerId)
                .partnerName(partnerName)
                .partnerAvatar(partnerAvatar)
                .partnerUniversity(partnerUni)
                .lastMessage(lastMessage)
                .lastMessageTimestamp(lastTimestamp)
                .unreadCount(unreadCount)
                .build();
    }

    private ChatMessageResponse toChatMessageResponse(ChatMessage m) {
        User sender = userRepository.findById(m.getSenderId()).orElse(null);
        String senderName = sender != null ? sender.getFullName() : "Người dùng";
        String senderAvatar = sender != null ? sender.getAvatarUrl() : null;

        return ChatMessageResponse.builder()
                .messageId(m.getMessageId())
                .conversationId(m.getConversationId())
                .senderId(m.getSenderId())
                .senderName(senderName)
                .senderAvatar(senderAvatar)
                .receiverId(m.getReceiverId())
                .content(m.getContent())
                .type(m.getType())
                .isRead(m.isRead())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
