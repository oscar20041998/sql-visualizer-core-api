package com.app.sqlvisualizer_core_api.domain.history.service;

import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryPageResponse;
import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryRequest;
import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryResponse;
import com.app.sqlvisualizer_core_api.domain.history.dto.UpdateEmbeddingRequest;
import com.app.sqlvisualizer_core_api.domain.history.entity.QueryHistory;
import com.app.sqlvisualizer_core_api.domain.history.repository.QueryHistoryRepository;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

        byte[] embedding = convertDoublesToBytes(embeddingList);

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

    public QueryHistoryPageResponse searchHistory(User user, String query, int page, int size) {
        if (size > 100) {
            size = 100;
        }
        if (page < 1) {
            page = 1;
        }

        Pageable pageable = PageRequest.of(page - 1, size);
        
        Page<QueryHistory> results;
        if (query == null || query.isEmpty()) {
            results = repository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable);
        } else {
            List<Double> embeddingList = embeddingModel.embed(query);
            byte[] queryEmbedding = convertDoublesToBytes(embeddingList);

            List<QueryHistory> similarQueries = repository.findSimilarQueriesByEmbedding(user.getId(), queryEmbedding, size);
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
        QueryHistory history = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Query history not found"));
        
        if (!history.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        byte[] embedding = convertDoublesToBytes(request.getEmbedding());
        history.setEmbedding(embedding);
        history.setEmbeddingModel(request.getEmbeddingModel());
        
        QueryHistory updated = repository.save(history);
        return mapToResponse(updated);
    }

    public void deleteHistory(User user, UUID id) {
        QueryHistory history = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Query history not found"));
        
        if (!history.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        repository.delete(history);
    }

    public void clearAllHistory(User user) {
        repository.deleteByUserId(user.getId());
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

    private byte[] convertDoublesToBytes(List<Double> doubles) {
        byte[] bytes = new byte[doubles.size() * 8];
        for (int i = 0; i < doubles.size(); i++) {
            long bits = Double.doubleToLongBits(doubles.get(i));
            for (int j = 0; j < 8; j++) {
                bytes[i * 8 + j] = (byte) ((bits >> (j * 8)) & 0xFF);
            }
        }
        return bytes;
    }

    private List<Double> convertBytesToDoubles(byte[] bytes) {
        List<Double> doubles = new java.util.ArrayList<>();
        for (int i = 0; i < bytes.length; i += 8) {
            long bits = 0;
            for (int j = 0; j < 8; j++) {
                bits |= ((long) (bytes[i + j] & 0xFF)) << (j * 8);
            }
            doubles.add(Double.longBitsToDouble(bits));
        }
        return doubles;
    }
}
