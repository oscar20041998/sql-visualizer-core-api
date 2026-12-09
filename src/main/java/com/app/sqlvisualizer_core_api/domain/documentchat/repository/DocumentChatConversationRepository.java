package com.app.sqlvisualizer_core_api.domain.documentchat.repository;

import com.app.sqlvisualizer_core_api.domain.documentchat.entity.DocumentChatConversation;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;

public interface DocumentChatConversationRepository extends JpaRepository<DocumentChatConversation, UUID> {
    Page<DocumentChatConversation> findByUserIdOrderByUpdatedAtDescIdDesc(UUID userId, Pageable pageable);
    Optional<DocumentChatConversation> findByIdAndUserId(UUID id, UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from DocumentChatConversation c where c.id = :id and c.user.id = :userId")
    Optional<DocumentChatConversation> lockOwned(@Param("id") UUID id, @Param("userId") UUID userId);
}
