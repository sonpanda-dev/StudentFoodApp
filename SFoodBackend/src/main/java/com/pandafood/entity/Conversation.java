package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "conversations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Conversation extends BaseEntity {

    @Id
    @Column(name = "conversation_id", length = 36)
    private String conversationId;

    @Column(nullable = false, columnDefinition = "ENUM('DIRECT', 'GROUP')")
    @Builder.Default
    private String type = "DIRECT"; // DIRECT, GROUP

    @Column(length = 255)
    private String title;

    @Column(name = "ref_id", length = 36)
    private String refId;

    @Column(name = "last_message_id", length = 36)
    private String lastMessageId;

    @Column(name = "last_message_at")
    private Instant lastMessageAt;
}
