package com.app.sqlvisualizer_core_api.domain.history.service;

import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryRequest;
import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryResponse;
import com.app.sqlvisualizer_core_api.domain.history.entity.QueryHistory;
import com.app.sqlvisualizer_core_api.domain.history.repository.QueryHistoryRepository;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QueryHistoryService {

    private final QueryHistoryRepository repository;
    private final EmbeddingModel embeddingModel;

    public QueryHistoryResponse saveHistory(User user, QueryHistoryRequest request) {
        List<Double> embeddingList = embeddingModel.embed(request.getSql());

        float[] embedding = new float[embeddingList.size()];
        for (int i = 0; i < embeddingList.size(); i++) {
            embedding[i] = embeddingList.get(i).floatValue();
        }

        QueryHistory history = QueryHistory.builder()
                .user(user)
                .sqlContent(request.getSql())
                .dialect(request.getDialect())
                .tableCount(request.getTableCount())
                .joinCount(request.getJoinCount())
                .complexityLevel(request.getComplexityLevel())
                .embedding(embedding)
                .build();
        
        QueryHistory saved = repository.save(history);
        return mapToResponse(saved);
    }

    public List<QueryHistoryResponse> searchHistory(User user, String query, int limit) {
        List<QueryHistory> results;
        if (query == null || query.isEmpty()) {
            results = repository.findByUserIdOrderByCreatedAtDesc(user.getId());
        } else {
            List<Double> embeddingList = embeddingModel.embed(query);

            float[] queryEmbedding = new float[embeddingList.size()];
            for (int i = 0; i < embeddingList.size(); i++) {
                queryEmbedding[i] = embeddingList.get(i).floatValue();
            }

            results = repository.findSimilarQueries(user.getId(), queryEmbedding, limit);
        }
        return results.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private QueryHistoryResponse mapToResponse(QueryHistory history) {
        return QueryHistoryResponse.builder()
                .id(history.getId())
                .sql(history.getSqlContent())
                .dialect(history.getDialect())
                .tableCount(history.getTableCount())
                .joinCount(history.getJoinCount())
                .complexityLevel(history.getComplexityLevel())
                .createdAt(history.getCreatedAt())
                .build();
    }
}
