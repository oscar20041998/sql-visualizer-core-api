package com.app.sqlvisualizer_core_api.domain.history.repository;

import java.time.Instant;
import java.util.UUID;

public interface QueryHistorySummary {
    UUID getId();
    String getSqlContent();
    String getDialect();
    Integer getTableCount();
    Integer getJoinCount();
    String getComplexityLevel();
    String getEmbeddingModel();
    Instant getCreatedAt();
}
