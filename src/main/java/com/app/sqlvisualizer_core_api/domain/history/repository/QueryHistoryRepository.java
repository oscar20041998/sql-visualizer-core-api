package com.app.sqlvisualizer_core_api.domain.history.repository;

import com.app.sqlvisualizer_core_api.domain.history.entity.QueryHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface QueryHistoryRepository extends JpaRepository<QueryHistory, UUID> {

    @Query(value = "SELECT * FROM query_history q WHERE q.user_id = :userId ORDER BY q.created_at DESC LIMIT :limit", nativeQuery = true)
    List<QueryHistory> findSimilarQueriesByEmbedding(
            @Param("userId") UUID userId,
            @Param("embedding") byte[] embedding,
            @Param("limit") int limit
    );

    Page<QueryHistory> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    long countByUserId(UUID userId);

    void deleteByUserId(UUID userId);
}


