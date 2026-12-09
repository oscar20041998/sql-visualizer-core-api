package com.app.sqlvisualizer_core_api.domain.documentchat.repository;

import com.app.sqlvisualizer_core_api.domain.documentchat.entity.DocumentChatTurn;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface DocumentChatTurnRepository extends JpaRepository<DocumentChatTurn, UUID> {
    List<DocumentChatTurn> findByConversationIdOrderByTurnNumberAsc(UUID conversationId);
    List<DocumentChatTurn> findByConversationIdOrderByTurnNumberDesc(UUID conversationId, Pageable pageable);
}
