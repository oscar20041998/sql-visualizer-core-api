package com.app.sqlvisualizer_core_api.domain.documentchat.service;

import com.app.sqlvisualizer_core_api.domain.ai.service.AiService;
import com.app.sqlvisualizer_core_api.domain.documentchat.entity.DocumentChatConversation;
import com.app.sqlvisualizer_core_api.domain.documentchat.entity.DocumentChatTurn;
import com.app.sqlvisualizer_core_api.domain.documentchat.repository.DocumentChatConversationRepository;
import com.app.sqlvisualizer_core_api.domain.documentchat.repository.DocumentChatTurnRepository;
import com.app.sqlvisualizer_core_api.domain.documentchat.repository.DocumentChunkRepository;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentChatServiceTest {
    @Mock DocumentChatConversationRepository conversations;
    @Mock DocumentChatTurnRepository turns;
    @Mock DocumentChunkRepository chunks;
    @Mock DocumentEmbeddingClient embedding;
    @Mock AiService ai;
    DocumentChatService service;
    User user;
    DocumentChatConversation conversation;

    @BeforeEach
    void setUp() {
        service = new DocumentChatService(conversations, turns, chunks, embedding, ai, new ObjectMapper(), "model", 0.6);
        user = User.builder().id(UUID.randomUUID()).build();
        conversation = new DocumentChatConversation();
        conversation.setId(UUID.randomUUID());
        conversation.setUser(user);
        conversation.setCreatedAt(Instant.now());
        conversation.setUpdatedAt(conversation.getCreatedAt());
    }

    @Test
    void savesGroundedAnswerAndSources() {
        DocumentChunkRepository.Match match = mock(DocumentChunkRepository.Match.class);
        when(match.getId()).thenReturn("chunk-1");
        when(match.getSourceFile()).thenReturn("manual.md");
        when(match.getContent()).thenReturn("Document content");
        when(conversations.save(any())).thenReturn(conversation);
        when(embedding.embed("question")).thenReturn("[1]");
        when(chunks.findRelevant(eq("[1]"), eq(0.6), any(Pageable.class))).thenReturn(List.of(match));
        when(ai.generate(anyString(), anyString(), anyList(), isNull(), anyDouble(), anyInt(), anyBoolean()))
                .thenReturn("Answer [S1]");
        var result = service.create(user, "question");
        assertEquals("Answer [S1]", result.turns().get(0).answer());
        assertEquals("manual.md", result.turns().get(0).sources().get(0).file());
        verify(turns).save(any(DocumentChatTurn.class));
    }

    @Test
    void continuesUsingPreviousTurnAndNumber() {
        DocumentChatTurn prior = new DocumentChatTurn();
        prior.setTurnNumber(7);
        prior.setQuestion("original");
        prior.setAnswer("previous");
        when(conversations.lockOwned(conversation.getId(), user.getId())).thenReturn(Optional.of(conversation));
        when(turns.findByConversationIdOrderByTurnNumberDesc(eq(conversation.getId()), any(Pageable.class)))
                .thenReturn(new ArrayList<>(List.of(prior)));
        when(embedding.embed("original\nfollow up")).thenReturn("[1]");
        when(chunks.findRelevant(eq("[1]"), eq(0.6), any(Pageable.class))).thenReturn(List.of());
        var result = service.send(user, conversation.getId(), "follow up");
        assertEquals(8, result.turns().get(0).turnNumber());
        assertTrue(result.turns().get(0).sources().isEmpty());
        verifyNoInteractions(ai);
    }

    @Test
    void preventsAccessToOtherUsersConversation() {
        when(conversations.lockOwned(conversation.getId(), user.getId())).thenReturn(Optional.empty());
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> service.send(user, conversation.getId(), "question")).getStatusCode().value());
        verifyNoInteractions(embedding, chunks, ai, turns);
    }

    @Test
    void doesNotSaveWhenGenerationFails() {
        DocumentChunkRepository.Match match = mock(DocumentChunkRepository.Match.class);
        when(match.getContent()).thenReturn("Document");
        when(conversations.save(any())).thenReturn(conversation);
        when(embedding.embed("question")).thenReturn("[1]");
        when(chunks.findRelevant(eq("[1]"), eq(0.6), any(Pageable.class))).thenReturn(List.of(match));
        when(ai.generate(anyString(), anyString(), anyList(), isNull(), anyDouble(), anyInt(), anyBoolean()))
                .thenThrow(new IllegalStateException("unavailable"));
        assertThrows(ResponseStatusException.class, () -> service.create(user, "question"));
        verify(turns, never()).save(any());
    }

    @Test
    void rejectsUncitedGeneratedAnswer() {
        DocumentChunkRepository.Match match = mock(DocumentChunkRepository.Match.class);
        when(match.getContent()).thenReturn("Document");
        when(conversations.save(any())).thenReturn(conversation);
        when(embedding.embed("question")).thenReturn("[1]");
        when(chunks.findRelevant(eq("[1]"), eq(0.6), any(Pageable.class))).thenReturn(List.of(match));
        when(ai.generate(anyString(), anyString(), anyList(), isNull(), anyDouble(), anyInt(), anyBoolean()))
                .thenReturn("Unsupported answer");
        var result = service.create(user, "question");
        assertNotEquals("Unsupported answer", result.turns().get(0).answer());
        assertTrue(result.turns().get(0).sources().isEmpty());
    }
}
