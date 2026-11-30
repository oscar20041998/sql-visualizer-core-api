package com.app.sqlvisualizer_core_api.domain.history.service.impl;

import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryPageResponse;
import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryRequest;
import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryResponse;
import com.app.sqlvisualizer_core_api.domain.history.dto.UpdateEmbeddingRequest;
import com.app.sqlvisualizer_core_api.domain.history.entity.QueryHistory;
import com.app.sqlvisualizer_core_api.domain.history.repository.QueryHistoryRepository;
import com.app.sqlvisualizer_core_api.domain.history.repository.QueryHistorySummary;
import com.app.sqlvisualizer_core_api.domain.history.service.QueryHistoryEmbeddingClient;
import com.app.sqlvisualizer_core_api.domain.history.service.QueryHistoryService;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QueryHistoryServiceImpl implements QueryHistoryService {

    private final QueryHistoryRepository repository;
    private final QueryHistoryEmbeddingClient embeddingClient;

    public QueryHistoryResponse saveHistory(User user, QueryHistoryRequest request) {
        double[] embeddingArray = embeddingClient.embed(request.getSql());

        QueryHistory history = QueryHistory.builder()
                .user(user)
                .sqlContent(request.getSql())
                .dialect(request.getDialect())
                .tableCount(request.getTableCount())
                .joinCount(request.getJoinCount())
                .complexityLevel(request.getComplexityLevel())
                .embedding(embeddingArray)
                .embeddingModel(QueryHistoryEmbeddingClient.MODEL_ID)
                .build();
        
        QueryHistory saved = repository.save(history);
        return mapToResponse(saved);
    }

    public QueryHistoryPageResponse searchHistory(User user, String query, int page, int size) {
        if (size > 100) {
            size = 100;
        }
        if (page < 1) {
            page = 1;
        }

        Pageable pageable = PageRequest.of(page - 1, size);
        
        Page<QueryHistorySummary> results;
        if (query == null || query.isEmpty()) {
            results = repository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable);
        } else {
            List<QueryHistorySummary> similarQueries = repository.findSimilarQueriesByEmbedding(user.getId(), PageRequest.of(0, size));
            results = new org.springframework.data.domain.PageImpl<>(similarQueries, pageable, similarQueries.size());
        }

        return QueryHistoryPageResponse.builder()
                .items(results.getContent().stream().map(this::mapToResponse).collect(Collectors.toList()))
                .page(page)
                .size(size)
                .totalItems(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();
    }

    public QueryHistoryResponse updateEmbedding(User user, UUID id, UpdateEmbeddingRequest request) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Query history not found");
        }
        if (!repository.existsByIdAndUserId(id, user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        String vector = request.getEmbedding().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",", "[", "]"));
        repository.updateEmbedding(id, vector, request.getEmbeddingModel());

        return mapToResponse(repository.findSummaryById(id)
                .orElseThrow(() -> new RuntimeException("Query history not found")));
    }

    public void deleteHistory(User user, UUID id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Query history not found");
        }
        if (repository.deleteByUserIdAndId(user.getId(), id) == 0) {
            throw new RuntimeException("Unauthorized");
        }
    }

    public void clearAllHistory(User user) {
        repository.deleteByUserId(user.getId());
    }

    private QueryHistoryResponse mapToResponse(QueryHistorySummary history) {
        return QueryHistoryResponse.builder()
                .id(history.getId())
                .sql(history.getSqlContent())
                .dialect(history.getDialect())
                .tableCount(history.getTableCount())
                .joinCount(history.getJoinCount())
                .complexityLevel(history.getComplexityLevel())
                .createdAt(history.getCreatedAt())
                .embeddingModel(history.getEmbeddingModel())
                .build();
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
                .embeddingModel(history.getEmbeddingModel())
                .build();
    }
}
