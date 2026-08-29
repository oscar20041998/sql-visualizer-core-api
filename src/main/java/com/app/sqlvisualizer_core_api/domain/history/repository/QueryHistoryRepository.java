package com.app.sqlvisualizer_core_api.domain.history.repository;

import com.app.sqlvisualizer_core_api.domain.history.entity.QueryHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface QueryHistoryRepository extends JpaRepository<QueryHistory, UUID> {

    @Query(value = "SELECT * FROM query_history q WHERE q.user_id = :userId ORDER BY q.embedding <=> CAST(:embedding AS vector) LIMIT :limit", nativeQuery = true)
    List<QueryHistory> findSimilarQueries(
            @Param("userId") UUID userId,
            @Param("embedding") float[] embedding,
            @Param("limit") int limit
    );

    List<QueryHistory> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
