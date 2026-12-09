package com.app.sqlvisualizer_core_api.domain.documentchat.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "document_chat_turns")
@Getter @Setter @NoArgsConstructor
public class DocumentChatTurn {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private DocumentChatConversation conversation;
    @Column(name = "turn_number", nullable = false)
    private long turnNumber;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String question;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String answer;
    @Column(name = "sources_json", nullable = false, columnDefinition = "TEXT")
    private String sourcesJson;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
