package com.app.sqlvisualizer_core_api.domain.history.service;

import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryPageResponse;
import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryRequest;
import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryResponse;
import com.app.sqlvisualizer_core_api.domain.history.dto.UpdateEmbeddingRequest;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;

import java.util.UUID;

public interface QueryHistoryService {

    QueryHistoryResponse saveHistory(User user, QueryHistoryRequest request);

    QueryHistoryPageResponse searchHistory(User user, String query, int page, int size);

    QueryHistoryResponse updateEmbedding(User user, UUID id, UpdateEmbeddingRequest request);

    void deleteHistory(User user, UUID id);

    void clearAllHistory(User user);
}
