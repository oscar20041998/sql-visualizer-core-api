package com.app.sqlvisualizer_core_api.domain.documentchat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class DocumentChatDtos {
    private DocumentChatDtos() {}
    public record Question(@NotBlank @Size(max = 4000) String question) {}
    public record Source(String chunkId, String file) {}
    public record Turn(long turnNumber, String question, String answer, List<Source> sources, Instant createdAt) {}
    public record Conversation(UUID id, Instant createdAt, Instant updatedAt, List<Turn> turns) {}
    public record Summary(UUID id, Instant createdAt, Instant updatedAt) {}
    public record ConversationPage(List<Summary> items, int page, int size, long totalItems, int totalPages) {}
}
