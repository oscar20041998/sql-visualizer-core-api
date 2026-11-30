package com.app.sqlvisualizer_core_api.domain.history.service;

import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryRequest;
import com.app.sqlvisualizer_core_api.domain.history.entity.QueryHistory;
import com.app.sqlvisualizer_core_api.domain.history.repository.QueryHistoryRepository;
import com.app.sqlvisualizer_core_api.domain.history.service.impl.QueryHistoryServiceImpl;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QueryHistoryServiceTest {

    @Mock
    private QueryHistoryRepository repository;

    @Mock
    private QueryHistoryEmbeddingClient embeddingClient;

    @InjectMocks
    private QueryHistoryServiceImpl service;

    @Test
    void savesHistoryUsingAiPortalEmbeddingClientAndModelId() {
        User user = User.builder().id(UUID.randomUUID()).build();
        QueryHistoryRequest request = new QueryHistoryRequest();
        request.setSql("SELECT 1");
        request.setDialect("postgresql");
        request.setTableCount(0);
        request.setJoinCount(0);
        request.setComplexityLevel("LOW");
        double[] embedding = {0.1, 0.2};

        when(embeddingClient.embed(request.getSql())).thenReturn(embedding);
        when(repository.save(any(QueryHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.saveHistory(user, request);

        ArgumentCaptor<QueryHistory> historyCaptor = ArgumentCaptor.forClass(QueryHistory.class);
        verify(repository).save(historyCaptor.capture());
        QueryHistory saved = historyCaptor.getValue();
        assertEquals(user, saved.getUser());
        assertArrayEquals(embedding, saved.getEmbedding());
        assertEquals(QueryHistoryEmbeddingClient.MODEL_ID, saved.getEmbeddingModel());
        verify(embeddingClient).embed(request.getSql());
    }
}
